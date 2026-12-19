package cn.daxpay.open.channel.ysep.service.config;

import cn.daxpay.open.channel.ysep.convert.YsepKeyConfigConvert;
import cn.daxpay.open.channel.ysep.dao.YsepKeyConfigManager;
import cn.daxpay.open.channel.ysep.entity.YsepKeyConfig;
import cn.daxpay.open.channel.ysep.param.YsepKeyConfigParam;
import cn.daxpay.open.payment.merchant.dao.channel.ChannelMerchantManager;
import cn.daxpay.open.payment.merchant.entity.channel.ChannelMerchant;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

/// # 银盛通道密钥配置
///
/// 管理通道商户维度的银盛直连配置(一通道两产品共用一张表, 行内 product 表达归属),
/// 查询只读回显(不存在不落库), 建档或补录基本信息后才可合并敏感字段(空值不覆盖)。
/// 银盛不提供集测沙箱网关, 无沙箱字段, 每通道商户仅一条配置。
@Slf4j
@Service
@RequiredArgsConstructor
public class YsepKeyConfigService {

    private final YsepKeyConfigManager ysepKeyConfigManager;
    private final ChannelMerchantManager channelMerchantManager;

    /// 根据通道商户号查询密钥配置(只读回显, 不写库)
    ///
    /// 记录不存在时返回未持久化的空配置(仅身份字段) —— 避免 VIEW 权限的 GET 产生写副作用,
    /// 新记录由 [YsepMerchantService] 以 MANAGE 权限创建。
    ///
    /// 运营端写入 [cn.daxpay.open.payment.common.entity.MchBaseEntity] 必须显式 setMchNo
    /// (运营端不装载商户 PaymentContext, mchNo 从通用通道商户主表回填)。
    public YsepKeyConfig findByChannelMchNo(String channelMchNo) {
        return readIdentity(requireMerchant(channelMchNo));
    }

    ChannelMerchant requireMerchant(String channelMchNo) {
        if (StrUtil.isBlank(channelMchNo)) {
            throw new BizInfoException("error.payment.channel.channelMerchantNotExist");
        }
        return channelMerchantManager.findByChannelMchNo(channelMchNo)
                .filter(m -> ProductEnum.YSEP_PAY.getCode().equals(m.getProduct())
                        || ProductEnum.YSEQT_PAY.getCode().equals(m.getProduct()))
                .orElseThrow(() -> new DataNotExistException("error.payment.channel.channelMerchantNotExist"));
    }

    public YsepKeyConfig findOwned(String mchNo, String channelMchNo) {
        var merchant = requireMerchant(channelMchNo);
        if (StrUtil.isBlank(mchNo) || !mchNo.equals(merchant.getMchNo())) {
            throw new BizInfoException("error.payment.channel.channelMerchantNotExist");
        }
        return readIdentity(merchant);
    }

    YsepKeyConfig readIdentity(ChannelMerchant merchant) {
        var config = ysepKeyConfigManager.findByChannelMchNo(merchant.getChannelMchNo()).orElseGet(() -> {
            var empty = new YsepKeyConfig().setChannelMchNo(merchant.getChannelMchNo());
            empty.setMchNo(merchant.getMchNo());
            return empty;
        });
        // 老配置可能缺产品码，按主表补齐。已明确归属其他产品或商户的配置禁止读写。
        if (!Objects.equals(merchant.getMchNo(), config.getMchNo())
                || (StrUtil.isNotBlank(config.getProduct()) && !merchant.getProduct().equals(config.getProduct()))) {
            throw new BizInfoException("error.channel.ysep.invalidIdentity");
        }
        config.setProduct(merchant.getProduct());
        if (ProductEnum.YSEQT_PAY.getCode().equals(merchant.getProduct())) {
            config.setBusinessCode(null);
        }
        return config;
    }

    /// 支付场景查询密钥配置(必填校验, 不创建记录)
    ///
    /// 只读不写: 记录不存在或关键字段(发起方商户号/私钥证书/密码/平台公钥证书)任一为空时 fail-fast,
    /// 避免空凭证下发到子应用后子应用才发现问题。
    public YsepKeyConfig getByChannelMchNoForPay(String mchNo, String channelMchNo, ProductEnum product) {
        YsepKeyConfig config = findOwned(mchNo, channelMchNo);
        if (!product.getCode().equals(config.getProduct())) {
            throw new BizInfoException("error.channel.ysep.invalidIdentity");
        }
        if (StrUtil.hasBlank(config.getSponsorMchNo(), config.getMerchantCertPfx(),
                config.getMerchantCertPassword(), config.getYsepayPublicCert())) {
            throw new BizInfoException("error.channel.ysep.keyNotConfigured");
        }
        return config;
    }

    /// 保存密钥配置(需先完成建档)
    ///
    /// 以 channelMchNo 定位记录, 仅更新可编辑字段，旧记录缺少身份时需先补录基本信息。
    /// mchNo/channelMchNo 为不可变身份字段(实体 FieldStrategy.NEVER), 由创建路径从通道商户主表对齐。
    @Transactional(rollbackFor = Exception.class)
    public void save(YsepKeyConfigParam param) {
        var config = findByChannelMchNo(param.getChannelMchNo());
        // 允许旧客户端提交未变化的身份值，禁止用密钥接口更换上游身份或产品。
        if (changed(param.getProduct(), config.getProduct())
                || changed(param.getSponsorMchNo(), config.getSponsorMchNo())
                || changed(param.getPayeeMchNo(), config.getPayeeMchNo())
                || changed(param.getBusinessCode(), config.getBusinessCode())
                || StrUtil.hasBlank(config.getSponsorMchNo(), config.getPayeeMchNo())
                || (ProductEnum.YSEP_PAY.getCode().equals(config.getProduct()) && StrUtil.isBlank(config.getBusinessCode()))) {
            throw new BizInfoException("error.channel.ysep.invalidIdentity");
        }
        YsepKeyConfigConvert.CONVERT.copy(param, config);
        YsepCertificateValidator.validate(config);
        persist(config);
    }

    private boolean changed(String supplied, String saved) {
        return StrUtil.isNotBlank(supplied) && !Objects.equals(supplied, saved);
    }

    /// 新增时已按通道商户主表设置 mchNo；已有记录使用实体版本号防止覆盖并发更新。
    void persist(YsepKeyConfig config) {
        if (config.getId() == null) {
            ysepKeyConfigManager.save(config);
        } else if (ysepKeyConfigManager.updateById(config) != 1) {
            throw new BizInfoException("error.common.repetitiveOperation");
        }
    }
}
