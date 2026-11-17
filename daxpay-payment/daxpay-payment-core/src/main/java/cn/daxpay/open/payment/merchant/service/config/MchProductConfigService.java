package cn.daxpay.open.payment.merchant.service.config;

import cn.daxpay.open.payment.merchant.dao.config.MchProductConfigManager;
import cn.daxpay.open.payment.merchant.dao.info.MerchantInfoManager;
import cn.daxpay.open.payment.merchant.entity.config.MchProductConfig;
import cn.daxpay.open.payment.merchant.enums.MchProductSourceEnum;
import cn.daxpay.open.payment.merchant.param.config.MchProductConfigEnableParam;
import cn.daxpay.open.payment.merchant.result.config.MchProductConfigResult;
import cn.daxpay.open.platform.common.i18n.util.I18nUtil;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.enums.pay.channel.ChannelEnum;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/// # 商户支付产品授权配置服务(运营端)
///
/// 以产品全集为骨架返回生效结果: `enable` = 平台总闸 && (显式配置 或 默认放行),
/// `source` 说明结论来源(平台默认/平台开通/平台封禁)。
/// 写入口只有两个: 启停(upsert 显式行) 与 恢复默认(删除显式行)。
@Service
@RequiredArgsConstructor
public class MchProductConfigService {

    private final MchProductConfigManager configManager;

    private final MerchantInfoManager merchantInfoManager;

    private final MchProductAuthService mchProductAuthService;

    /// 查询商户全部通道的产品授权(全通道产品全集, 含生效结果与来源)
    public List<MchProductConfigResult> findAllByMchNo(String mchNo) {
        this.assertMerchantExist(mchNo);
        // 平台产品总闸(单查)
        Map<String, Boolean> platformMap = mchProductAuthService.loadPlatformProductEnabled();
        // 商户显式配置(单查)
        Map<String, MchProductConfig> configMap = configManager.findAllByMchNo(mchNo).stream()
                .collect(Collectors.toMap(c -> c.getChannel() + ":" + c.getProduct(), c -> c, (a, b) -> a));

        List<MchProductConfigResult> results = new ArrayList<>(ProductEnum.values().length);
        for (ProductEnum product : ProductEnum.values()) {
            String key = product.getChannel() + ":" + product.getCode();
            MchProductConfig config = configMap.get(key);
            Boolean explicit = config != null ? config.isEnable() : null;
            boolean platformEnabled = platformMap.getOrDefault(product.getCode(), true);
            MchProductSourceEnum source = this.resolveSource(config);
            ChannelEnum channelEnum = ChannelEnum.findByCode(product.getChannel());
            results.add(new MchProductConfigResult()
                    .setId(config != null ? config.getId() : null)
                    .setMchNo(mchNo)
                    .setChannel(product.getChannel())
                    .setChannelName(channelEnum != null ? I18nUtil.getEnumName(channelEnum) : product.getChannel())
                    .setProduct(product.getCode())
                    .setName(I18nUtil.getEnumName(product))
                    .setConfigured(config != null)
                    .setEnable(mchProductAuthService.effective(platformEnabled, explicit))
                    .setSource(source.getCode())
                    .setSourceName(I18nUtil.getEnumName(source))
                    .setPlatformEnabled(platformEnabled));
        }
        return results;
    }

    /// 更新单个产品可用状态(upsert: 无显式配置时按商户+通道+产品初始化)
    @Transactional(rollbackFor = Exception.class)
    public void updateEnable(MchProductConfigEnableParam param) {
        this.assertMerchantExist(param.getMchNo());
        ProductEnum productEnum = ProductEnum.findByCodeOrNull(param.getProduct());
        // 产品与通道归属校验, 防止挂错通道
        if (productEnum == null || !Objects.equals(productEnum.getChannel(), param.getChannel())) {
            // 授权配置: 产品与通道不匹配
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "error.payment.merchant.productChannelMismatch", param.getProduct());
        }
        if (param.isEnable() && !mchProductAuthService.isPlatformProductEnabled(param.getProduct())) {
            // 授权配置: 平台产品已停用, 禁止开通(封禁不受限, 授权行保留, 平台恢复后按现有配置生效)
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "error.payment.merchant.productDisabled", I18nUtil.getEnumName(productEnum));
        }
        MchProductConfig config = configManager
                .findByMchNoAndChannelAndProduct(param.getMchNo(), param.getChannel(), param.getProduct())
                .orElseGet(() -> new MchProductConfig()
                        .setMchNo(param.getMchNo())
                        .setChannel(param.getChannel())
                        .setProduct(param.getProduct()));
        config.setEnable(param.isEnable());
        if (config.getId() == null) {
            configManager.save(config);
        } else {
            configManager.updateById(config);
        }
    }

    /// 恢复默认(删除显式配置, 回到默认放行)
    @Transactional(rollbackFor = Exception.class)
    public void resetInherit(String mchNo, String channel, String product) {
        this.assertMerchantExist(mchNo);
        // 无显式配置即已是默认状态, 幂等返回
        configManager.findByMchNoAndChannelAndProduct(mchNo, channel, product)
                .ifPresent(c -> configManager.deleteByMchNoAndChannelAndProduct(mchNo, channel, product));
    }

    /// 商户存在性校验
    private void assertMerchantExist(String mchNo) {
        merchantInfoManager.findByMchNo(mchNo)
                .orElseThrow(() -> new BizInfoException(CommonErrorCode.DATA_NOT_EXIST,
                        "error.payment.merchant.merchantNotExist"));
    }

    /// 结论来源: 有显式配置看配置值, 无显式配置为平台默认
    private MchProductSourceEnum resolveSource(MchProductConfig config) {
        if (config != null) {
            return config.isEnable() ? MchProductSourceEnum.PLATFORM_OPEN : MchProductSourceEnum.PLATFORM_BLOCK;
        }
        return MchProductSourceEnum.PLATFORM_DEFAULT;
    }
}
