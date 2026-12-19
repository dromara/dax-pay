package cn.daxpay.open.channel.wechat.service.isv;

import cn.daxpay.open.channel.wechat.client.WechatChannelClient;
import cn.daxpay.open.channel.wechat.dao.isv.WechatIsvChannelMerchantManager;
import cn.daxpay.open.channel.wechat.entity.isv.WechatIsvChannelMerchant;
import cn.daxpay.open.channel.wechat.param.isv.WechatIsvChannelMerchantCreateParam;
import cn.daxpay.open.channel.wechat.result.isv.WechatIsvChannelMerchantResult;
import cn.daxpay.open.payment.merchant.dao.channel.ChannelMerchantManager;
import cn.daxpay.open.payment.masterdata.dao.product.PayProductConfigManager;
import cn.daxpay.open.payment.merchant.entity.channel.ChannelMerchant;
import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.enums.channel.ChannelMerchantSourceEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.daxpay.open.platform.core.util.ChannelMchNoGenerateUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/// # 微信服务商通道商户管理
///
/// 微信特约商户关联到服务商本身(服务商密钥全局唯一), 不挂靠具体服务商应用。
/// 一个商户下同一特约商户号(subMchId)只允许绑定一次。
///
/// 通道商户删除时的扩展数据清理由独立的策略类
/// [cn.daxpay.open.channel.wechat.cleanup.isv.WechatIsvChannelMerchantCleanupStrategy] 承担。
@Slf4j
@Service
@RequiredArgsConstructor
public class WechatIsvChannelMerchantService {

    private final ChannelMerchantManager channelMerchantManager;
    private final PayProductConfigManager payProductConfigManager;
    private final WechatIsvChannelMerchantManager wechatIsvChannelMerchantManager;

    private final WechatChannelClient channelClient;
    private final WechatIsvConfigAssembler configAssembler;

    /// 查询微信特约商户最大分账比例（万分比）
    public Integer queryMaxRatio(String channelMchNo) {
        var binding = this.findByChannelMchNo(channelMchNo);
        if (!ProductEnum.WECHAT_ISV.getCode().equals(binding.getProduct())) {
            // 微信服务商：不允许跨产品查询
            throw new BizInfoException(CommonCode.FAIL_CODE, "error.payment.channel.channelMerchantNotExist");
        }
        // 只需服务商证书和已绑定的特约商户号，无需支付应用
        var credential = configAssembler.buildCallbackConfig(binding.getMchNo(), channelMchNo);
        var result = channelClient.queryMaxRatio(credential);
        if (result == null || result.getCode() != 0 || result.getData() == null
                || result.getData() < 0 || result.getData() > 10000) {
            // 微信服务商：查询最大分账比例失败
            throw new BizInfoException(CommonCode.FAIL_CODE, "error.channel.wechat.maxRatioQueryFailed");
        }
        return result.getData();
    }

    /// 创建微信服务商通道商户
    @Transactional(rollbackFor = Exception.class)
    public String create(WechatIsvChannelMerchantCreateParam param) {
        // 校验同一商户下特约商户号不重复
        if (wechatIsvChannelMerchantManager.existsByMchNoAndSubMchId(
                param.getMchNo(), param.getSubMchId())) {
            // 微信: 该服务商应用下已存在此特约商户号
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "error.channel.wechat.subMerchantDuplicate");
        }
        // 生成通道商户号: 通道前缀 + 雪花ID(无分隔符, 仅供排障辨识)
        String channelMchNo = ChannelMchNoGenerateUtil.generate("WECHAT");
        // 写通用通道商户主表
        ChannelMerchant channelMerchant = new ChannelMerchant();
        channelMerchant.setMchNo(param.getMchNo());
        channelMerchant.setChannelMchNo(channelMchNo);
        channelMerchant.setChannelMerchantName(param.getChannelMerchantName());
        channelMerchant.setProduct(param.getProduct());
        channelMerchant.setSource(ChannelMerchantSourceEnum.MANUAL.getCode());
        channelMerchant.setEnable(true);
        // 沙箱标记从支付产品生效环境同步写入, 禁止商户/表单设置
        boolean sandbox = payProductConfigManager.isSandboxActive(param.getProduct());
        channelMerchant.setSandbox(sandbox);
        channelMerchantManager.save(channelMerchant);
        // 写服务商绑定表
        var entity = new WechatIsvChannelMerchant();
        entity.setMchNo(param.getMchNo());
        entity.setChannelMchNo(channelMchNo);
        entity.setProduct(param.getProduct());
        entity.setSubMchId(param.getSubMchId());
        wechatIsvChannelMerchantManager.save(entity);
        return channelMerchant.getId().toString();
    }

    /// 根据通道商户号查询服务商通道商户配置
    public WechatIsvChannelMerchantResult findByChannelMchNo(String channelMchNo) {
        return wechatIsvChannelMerchantManager.lambdaQuery()
                .eq(WechatIsvChannelMerchant::getChannelMchNo, channelMchNo)
                .oneOpt()
                .map(WechatIsvChannelMerchant::toResult)
                // 微信: 通道商户配置不存在
                .orElseThrow(() -> new DataNotExistException("error.payment.channel.channelMerchantNotExist"));
    }
}
