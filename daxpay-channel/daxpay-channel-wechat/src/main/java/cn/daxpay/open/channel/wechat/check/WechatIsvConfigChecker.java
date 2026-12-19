package cn.daxpay.open.channel.wechat.check;

import cn.daxpay.open.channel.wechat.dao.isv.WechatIsvChannelMerchantManager;
import cn.daxpay.open.channel.wechat.dao.isv.WechatIsvKeyConfigManager;
import cn.daxpay.open.channel.wechat.entity.isv.WechatIsvChannelMerchant;
import cn.daxpay.open.channel.wechat.entity.isv.WechatIsvKeyConfig;
import cn.daxpay.open.payment.common.check.channel.ChannelConfigFieldEnum;
import cn.daxpay.open.payment.common.check.channel.ChannelMerchantConfigCheckResult;
import cn.daxpay.open.payment.common.check.channel.ChannelMerchantConfigChecker;
import cn.daxpay.open.payment.common.check.channel.ChannelMerchantRef;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.payment.wx.enums.WxAppTypeEnum;
import cn.daxpay.open.payment.wx.service.platform.WxPlatformAppCapabilityService;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/// # 微信服务商通道商户配置完整性检查器(wechat_isv)
///
/// 检查项:
/// 1. 绑定: `wechat_isv_channel_merchant.subMchId`(特约商户号, 商户行级)
/// 2. 服务商密钥: `wechat_isv_key_config`(按 product, 产品级共享)的 wxMchId / apiKeyV3 /
///    privateKey / certSerialNo, 以及公钥模式(publicKey+publicKeyId)或证书模式(privateCert)至少其一
///
/// 产品级密钥缺失时该产品下所有商户报同样缺失——预期行为, 与产品级 ProductBindingChecker
/// 互补(那边面向产品配置页逐项报告, 本检查器面向通道商户行级判定)。
@Component
@RequiredArgsConstructor
public class WechatIsvConfigChecker implements ChannelMerchantConfigChecker {

    private final WechatIsvChannelMerchantManager wechatIsvChannelMerchantManager;
    private final WxPlatformAppCapabilityService platformCapabilities;
    private final WechatIsvKeyConfigManager wechatIsvKeyConfigManager;

    @Override
    public List<String> findByUpstream(String mchNo, String keyword) {
        return wechatIsvChannelMerchantManager.lambdaQuery()
                .eq(StrUtil.isNotBlank(mchNo), WechatIsvChannelMerchant::getMchNo, mchNo)
                .like(WechatIsvChannelMerchant::getSubMchId, keyword)
                .list().stream().map(WechatIsvChannelMerchant::getChannelMchNo).toList();
    }

    @Override
    public Set<String> getProducts() {
        return Set.of(ProductEnum.WECHAT_ISV.getCode());
    }

    @Override
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchantRef> merchants) {
        // 产品级服务商密钥单次查询(findByProduct 只读, 无懒建副作用)
        Optional<WechatIsvKeyConfig> productKey = wechatIsvKeyConfigManager.findByProduct(getProducts().iterator().next());
        // 微信服务商必须有产品级 sp_appid，商户的可选 sub_appid 不能替代它
        var available = platformCapabilities.listByProduct(ProductEnum.WECHAT_ISV.getCode()).stream()
                .filter(row -> StrUtil.isNotBlank(row.getWxAppId())
                        && WxAppTypeEnum.isCompatible(row.getAppType(), row.getCapability()))
                .map(row -> row.getCapability()).distinct().toList();
        // 商户行级特约商户号绑定一次批量查询
        Map<String, WechatIsvChannelMerchant> bindingMap = wechatIsvChannelMerchantManager
                .listByChannelMchNos(merchants.stream().map(ChannelMerchantRef::getChannelMchNo).toList()).stream()
                .collect(Collectors.toMap(WechatIsvChannelMerchant::getChannelMchNo, Function.identity(), (a, b) -> a));

        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        for (ChannelMerchantRef ref : merchants) {
            List<ChannelConfigFieldEnum> missing = new ArrayList<>();
            WechatIsvChannelMerchant binding = bindingMap.get(ref.getChannelMchNo());
            // 特约商户号/二级商户号
            if (Objects.isNull(binding) || StrUtil.isBlank(binding.getSubMchId())) {
                missing.add(ChannelConfigFieldEnum.SUB_MCH_NO);
            }
            // 产品级服务商密钥(缺失时该产品下所有商户同样报缺)
            WechatIsvKeyConfig key = productKey.orElse(null);
            if (Objects.isNull(key) || StrUtil.isBlank(key.getWxMchId())) {
                missing.add(ChannelConfigFieldEnum.MCH_NO);
            }
            if (Objects.isNull(key) || StrUtil.isBlank(key.getApiKeyV3())) {
                missing.add(ChannelConfigFieldEnum.API_KEY);
            }
            if (Objects.isNull(key) || StrUtil.isBlank(key.getPrivateKey())) {
                missing.add(ChannelConfigFieldEnum.PRIVATE_KEY);
            }
            if (Objects.isNull(key) || StrUtil.isBlank(key.getCertSerialNo())) {
                missing.add(ChannelConfigFieldEnum.CERT_SERIAL_NO);
            }
            boolean publicKeyMode = Objects.nonNull(key)
                    && StrUtil.isNotBlank(key.getPublicKey())
                    && StrUtil.isNotBlank(key.getPublicKeyId());
            boolean certMode = Objects.nonNull(key) && StrUtil.isNotBlank(key.getPrivateCert());
            if (!publicKeyMode && !certMode) {
                missing.add(ChannelConfigFieldEnum.PUBLIC_KEY);
            }
            resultMap.put(ref.getId(), missing.isEmpty()
                    ? ChannelMerchantConfigCheckResult.configured()
                    : ChannelMerchantConfigCheckResult.unconfigured(missing));
            resultMap.get(ref.getId()).setUsableCapabilities(available).setUpstreamMchNo(binding == null ? null : binding.getSubMchId());
        }
        return resultMap;
    }
}
