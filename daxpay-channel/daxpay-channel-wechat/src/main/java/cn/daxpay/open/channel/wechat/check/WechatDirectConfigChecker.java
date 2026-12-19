package cn.daxpay.open.channel.wechat.check;

import cn.daxpay.open.channel.wechat.dao.direct.WechatDirectChannelMerchantManager;
import cn.daxpay.open.channel.wechat.dao.direct.WechatDirectKeyConfigManager;
import cn.daxpay.open.channel.wechat.entity.direct.WechatDirectChannelMerchant;
import cn.daxpay.open.channel.wechat.entity.direct.WechatDirectKeyConfig;
import cn.daxpay.open.payment.auth.core.AppScopeEnum;
import cn.daxpay.open.payment.wx.dao.channel.WxChannelAppCapabilityManager;
import cn.daxpay.open.payment.wx.dao.merchant.WxMchAppManager;
import cn.daxpay.open.payment.wx.entity.channel.WxChannelAppCapability;
import cn.daxpay.open.payment.wx.entity.merchant.WxMchApp;
import cn.daxpay.open.payment.wx.enums.WxAppTypeEnum;
import cn.daxpay.open.payment.common.check.channel.ChannelConfigFieldEnum;
import cn.daxpay.open.payment.common.check.channel.ChannelMerchantConfigCheckResult;
import cn.daxpay.open.payment.common.check.channel.ChannelMerchantConfigChecker;
import cn.daxpay.open.payment.common.check.channel.ChannelMerchantRef;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/// # 微信直连通道商户配置完整性检查器(wechat_pay)
///
/// 检查项(参照 [cn.daxpay.open.channel.wechat.service.isv.WechatIsvProductBindingChecker] 分项风格):
/// 1. 绑定: `wechat_direct_channel_merchant.wxMchId`(直连商户号)
/// 2. 密钥: `wechat_direct_key_config`(按通道商户号, 单环境)的 apiKeyV3 / privateKey / certSerialNo,
///    以及公钥模式(publicKey+publicKeyId)或证书模式(privateCert)至少其一
///
/// 查询全部走 Manager 批量(lambdaQuery in), 绕开 `WechatDirectKeyConfigService.findByChannelMchNo`
/// 的懒建(写库落空行)与绑定行缺失抛异常副作用。
@Component
@RequiredArgsConstructor
public class WechatDirectConfigChecker implements ChannelMerchantConfigChecker {

    private final WxChannelAppCapabilityManager capabilityManager;
    private final WxMchAppManager appManager;
    private final WechatDirectChannelMerchantManager wechatDirectChannelMerchantManager;
    private final WechatDirectKeyConfigManager wechatDirectKeyConfigManager;

    @Override
    public List<String> findByUpstream(String mchNo, String keyword) {
        return wechatDirectChannelMerchantManager.lambdaQuery()
                .eq(StrUtil.isNotBlank(mchNo), WechatDirectChannelMerchant::getMchNo, mchNo)
                .like(WechatDirectChannelMerchant::getWxMchId, keyword)
                .list().stream().map(WechatDirectChannelMerchant::getChannelMchNo).toList();
    }

    @Override
    public Set<String> getProducts() {
        return Set.of(ProductEnum.WECHAT_PAY.getCode());
    }

    @Override
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchantRef> merchants) {
        List<String> channelMchNos = merchants.stream().map(ChannelMerchantRef::getChannelMchNo).toList();
        // 绑定与密钥各一次批量查询(channelMchNo 全局唯一, 一通道商户一行)
        Map<String, WechatDirectChannelMerchant> bindingMap = wechatDirectChannelMerchantManager
                .listByChannelMchNos(channelMchNos).stream()
                .collect(Collectors.toMap(WechatDirectChannelMerchant::getChannelMchNo, Function.identity(), (a, b) -> a));
        Map<String, WechatDirectKeyConfig> keyMap = wechatDirectKeyConfigManager
                .listByChannelMchNos(channelMchNos).stream()
                .collect(Collectors.toMap(WechatDirectKeyConfig::getChannelMchNo, Function.identity(), (a, b) -> a));

        // 只认可本商户兼容类型的显式绑定，历史平台应用不算可用
        var caps = capabilityManager.lambdaQuery()
                .in(WxChannelAppCapability::getChannelMchNo, channelMchNos)
                .eq(WxChannelAppCapability::getAppScope, AppScopeEnum.MERCHANT.getCode()).list();
        var ids = caps.stream().map(WxChannelAppCapability::getWxAppRefId).filter(Objects::nonNull).distinct().toList();
        Map<Long, WxMchApp> apps = ids.isEmpty() ? Map.of() : appManager.lambdaQuery()
                .in(WxMchApp::getId, ids).list().stream().collect(Collectors.toMap(WxMchApp::getId, Function.identity()));
        var byMerchant = caps.stream().collect(Collectors.groupingBy(WxChannelAppCapability::getChannelMchNo));
        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        for (ChannelMerchantRef ref : merchants) {
            List<ChannelConfigFieldEnum> missing = new ArrayList<>();
            WechatDirectChannelMerchant binding = bindingMap.get(ref.getChannelMchNo());
            // 直连商户号(绑定行 wxMchId)
            if (Objects.isNull(binding) || StrUtil.isBlank(binding.getWxMchId())) {
                missing.add(ChannelConfigFieldEnum.MCH_NO);
            }
            WechatDirectKeyConfig key = keyMap.get(ref.getChannelMchNo());
            // APIv3 密钥
            if (Objects.isNull(key) || StrUtil.isBlank(key.getApiKeyV3())) {
                missing.add(ChannelConfigFieldEnum.API_KEY);
            }
            // 商户私钥
            if (Objects.isNull(key) || StrUtil.isBlank(key.getPrivateKey())) {
                missing.add(ChannelConfigFieldEnum.PRIVATE_KEY);
            }
            // 证书序列号
            if (Objects.isNull(key) || StrUtil.isBlank(key.getCertSerialNo())) {
                missing.add(ChannelConfigFieldEnum.CERT_SERIAL_NO);
            }
            // 公钥模式(publicKey+publicKeyId)或证书模式(privateCert)至少其一
            boolean publicKeyMode = Objects.nonNull(key)
                    && StrUtil.isNotBlank(key.getPublicKey())
                    && StrUtil.isNotBlank(key.getPublicKeyId());
            boolean certMode = Objects.nonNull(key) && StrUtil.isNotBlank(key.getPrivateCert());
            if (!publicKeyMode && !certMode) {
                missing.add(ChannelConfigFieldEnum.PUBLIC_KEY);
            }
            resultMap.put(ref.getId(), buildResult(missing));
            var usable = byMerchant.getOrDefault(ref.getChannelMchNo(), List.of()).stream()
                    .filter(cap -> {
                        var app = apps.get(cap.getWxAppRefId());
                        return app != null && Objects.equals(app.getMchNo(), ref.getMchNo())
                                && WxAppTypeEnum.isCompatible(app.getAppType(), cap.getCapability());
                    }).map(WxChannelAppCapability::getCapability).distinct().toList();
            resultMap.get(ref.getId()).setUsableCapabilities(usable)
                    .setUpstreamMchNo(binding == null ? null : binding.getWxMchId());
        }
        return resultMap;
    }

    /// 缺失清单为空即已配置
    private ChannelMerchantConfigCheckResult buildResult(List<ChannelConfigFieldEnum> missing) {
        return missing.isEmpty()
                ? ChannelMerchantConfigCheckResult.configured()
                : ChannelMerchantConfigCheckResult.unconfigured(missing);
    }
}
