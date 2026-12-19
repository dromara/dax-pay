package cn.daxpay.open.channel.alipay.check;

import cn.daxpay.open.channel.alipay.code.AlipayCode;
import cn.daxpay.open.channel.alipay.code.AlipayDirectAppTypeCode;
import cn.daxpay.open.channel.alipay.dao.direct.AlipayDirectAppCapabilityManager;
import cn.daxpay.open.channel.alipay.dao.direct.AlipayDirectAppKeyConfigManager;
import cn.daxpay.open.channel.alipay.dao.direct.AlipayDirectAppManager;
import cn.daxpay.open.channel.alipay.dao.direct.AlipayDirectChannelMerchantManager;
import cn.daxpay.open.channel.alipay.entity.direct.AlipayDirectApp;
import cn.daxpay.open.channel.alipay.entity.direct.AlipayDirectAppCapability;
import cn.daxpay.open.channel.alipay.entity.direct.AlipayDirectAppKeyConfig;
import cn.daxpay.open.channel.alipay.entity.direct.AlipayDirectChannelMerchant;
import cn.daxpay.open.payment.common.check.channel.ChannelConfigFieldEnum;
import cn.daxpay.open.payment.common.check.channel.ChannelMerchantConfigCheckResult;
import cn.daxpay.open.payment.common.check.channel.ChannelMerchantConfigChecker;
import cn.daxpay.open.payment.common.check.channel.ChannelMerchantRef;
import cn.daxpay.open.platform.core.enums.pay.channel.PayCapabilityEnum;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/// # 支付宝直连通道商户配置完整性检查器(alipay)
///
/// 检查项:
/// 1. 绑定: `alipay_direct_channel_merchant.alipayUserId`(商户 PID, 2088 账号)
/// 2. 应用: `alipay_direct_app`(按通道商户号, 多应用)至少存在一个, 且存在密钥配置完整的应用
///    (KEY 公钥模式: alipayPublicKey+privateKey; CERT 证书模式: privateKey+appCert+alipayCert+alipayRootCert);
///    应用密钥表 `alipay_direct_app_key_config` 按应用+沙箱双环境并存, 批量查询带 sandbox 条件;
///    懒建默认行 authType=公钥模式全空, **有行不等于已配置**, 逐字段判定
/// 3. 能力: `alipay_direct_app_capability`(按通道商户号)至少一条, 空则报未绑定支付能力
///
/// 逐一检查实际绑定的签名应用；未被使用的应用不抵消也不制造缺失项。
/// 查询全部走 Manager 批量(lambdaQuery in), 只读无懒建副作用。
@Component
@RequiredArgsConstructor
public class AlipayDirectConfigChecker implements ChannelMerchantConfigChecker {

    private final AlipayDirectChannelMerchantManager alipayDirectChannelMerchantManager;
    private final AlipayDirectAppManager alipayDirectAppManager;
    private final AlipayDirectAppKeyConfigManager alipayDirectAppKeyConfigManager;
    private final AlipayDirectAppCapabilityManager alipayDirectAppCapabilityManager;

    @Override
    public List<String> findByUpstream(String mchNo, String keyword) {
        return alipayDirectChannelMerchantManager.lambdaQuery()
                .eq(StrUtil.isNotBlank(mchNo), AlipayDirectChannelMerchant::getMchNo, mchNo)
                .like(AlipayDirectChannelMerchant::getAlipayUserId, keyword)
                .list().stream().map(AlipayDirectChannelMerchant::getChannelMchNo).toList();
    }

    @Override
    public Set<String> getProducts() {
        return Set.of(ProductEnum.ALIPAY.getCode());
    }

    @Override
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchantRef> merchants) {
        List<String> channelMchNos = merchants.stream().map(ChannelMerchantRef::getChannelMchNo).toList();
        // 绑定/应用/能力各一次批量查询, 应用密钥按应用 ID + 沙箱一次批量查询
        Map<String, AlipayDirectChannelMerchant> bindingMap = alipayDirectChannelMerchantManager
                .listByChannelMchNos(channelMchNos).stream()
                .collect(Collectors.toMap(AlipayDirectChannelMerchant::getChannelMchNo, Function.identity(), (a, b) -> a));
        Map<String, List<AlipayDirectApp>> appsByChannel = alipayDirectAppManager
                .listByChannelMchNos(channelMchNos).stream()
                .collect(Collectors.groupingBy(AlipayDirectApp::getChannelMchNo));
        Map<String, List<AlipayDirectAppCapability>> capsByChannel = alipayDirectAppCapabilityManager
                .listByChannelMchNos(channelMchNos).stream()
                .collect(Collectors.groupingBy(AlipayDirectAppCapability::getChannelMchNo));
        // 双环境并存，同一页可能同时包含生产和沙箱商户，按固化环境分组批量查询
        Map<Long, AlipayDirectAppKeyConfig> keyByAppId = new HashMap<>();
        merchants.stream().collect(Collectors.groupingBy(ChannelMerchantRef::isSandbox)).forEach((sandbox, refs) -> {
            var ids = refs.stream()
                    .flatMap(ref -> appsByChannel.getOrDefault(ref.getChannelMchNo(), List.of()).stream())
                    .map(AlipayDirectApp::getId).distinct().toList();
            if (!ids.isEmpty()) {
                alipayDirectAppKeyConfigManager.listByAppIdsAndSandbox(ids, sandbox)
                        .forEach(key -> keyByAppId.put(key.getAlipayDirectAppId(), key));
            }
        });

        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        for (ChannelMerchantRef ref : merchants) {
            Set<ChannelConfigFieldEnum> missing = new LinkedHashSet<>();
            AlipayDirectChannelMerchant binding = bindingMap.get(ref.getChannelMchNo());
            // 商户 PID
            if (Objects.isNull(binding) || StrUtil.isBlank(binding.getAlipayUserId())) {
                missing.add(ChannelConfigFieldEnum.MCH_NO);
            }
            List<AlipayDirectApp> apps = appsByChannel.getOrDefault(ref.getChannelMchNo(), List.of());
            if (apps.isEmpty()) {
                // 未创建任何支付宝直连应用
                missing.add(ChannelConfigFieldEnum.APP_ID);
            }
            // 支付能力绑定：无绑定、失效引用、密钥不完整分别报告
            List<AlipayDirectAppCapability> caps = capsByChannel.getOrDefault(ref.getChannelMchNo(), List.of());
            if (caps.isEmpty()) {
                missing.add(ChannelConfigFieldEnum.NO_CAPABILITY_BOUND);
            }
            var byId = apps.stream().collect(Collectors.toMap(AlipayDirectApp::getId, Function.identity()));
            Set<String> usable = new LinkedHashSet<>();
            for (var cap : caps) {
                var app = byId.get(cap.getAlipayDirectAppId());
                if (app == null || !Objects.equals(app.getMchNo(), ref.getMchNo()) || StrUtil.isBlank(app.getAliAppId())) {
                    missing.add(ChannelConfigFieldEnum.APP_ID);
                    continue;
                }
                if (AlipayDirectAppTypeCode.resolveCompatibleAppTypes(cap.getCapability()).isEmpty()
                        || !AlipayDirectAppTypeCode.isCompatible(app.getAppType(), cap.getCapability())) {
                    // JSAPI 的签名应用类型不兼容，不能凭商户名下另一个小程序判定可用
                    missing.add(PayCapabilityEnum.ALIPAY_JSAPI.getCode().equals(cap.getCapability())
                            ? ChannelConfigFieldEnum.MINI_APP_ID : ChannelConfigFieldEnum.NO_APP_BOUND);
                    continue;
                }
                var fields = keyMissing(keyByAppId.get(app.getId()));
                if (fields.isEmpty()) {
                    usable.add(cap.getCapability());
                } else {
                    missing.addAll(fields);
                }
            }
            resultMap.put(ref.getId(), missing.isEmpty()
                    ? ChannelMerchantConfigCheckResult.configured()
                    : ChannelMerchantConfigCheckResult.unconfigured(List.copyOf(missing)));
            resultMap.get(ref.getId()).setUsableCapabilities(List.copyOf(usable))
                    .setUpstreamMchNo(binding == null ? null : binding.getAlipayUserId());
        }
        return resultMap;
    }

    /// 按认证模式判定单个应用密钥配置的缺失清单(无密钥行按默认公钥模式全缺处理)
    static List<ChannelConfigFieldEnum> keyMissing(AlipayDirectAppKeyConfig key) {
        if (Objects.isNull(key)) {
            return List.of(ChannelConfigFieldEnum.PLATFORM_PUBLIC_KEY, ChannelConfigFieldEnum.PRIVATE_KEY);
        }
        List<ChannelConfigFieldEnum> missing = new ArrayList<>();
        if (AlipayCode.AuthType.AUTH_TYPE_CERT.equals(key.getAuthType())) {
            // 证书模式: 私钥 + 应用公钥证书 + 平台公钥证书 + 平台根证书
            if (StrUtil.isBlank(key.getPrivateKey())) {
                missing.add(ChannelConfigFieldEnum.PRIVATE_KEY);
            }
            if (StrUtil.isBlank(key.getAppCert())) {
                missing.add(ChannelConfigFieldEnum.MERCHANT_CERT);
            }
            if (StrUtil.isBlank(key.getAlipayCert())) {
                missing.add(ChannelConfigFieldEnum.PLATFORM_CERT);
            }
            if (StrUtil.isBlank(key.getAlipayRootCert())) {
                missing.add(ChannelConfigFieldEnum.PLATFORM_ROOT_CERT);
            }
        } else {
            // 公钥模式(默认): 支付宝公钥 + 应用私钥
            if (StrUtil.isBlank(key.getAlipayPublicKey())) {
                missing.add(ChannelConfigFieldEnum.PLATFORM_PUBLIC_KEY);
            }
            if (StrUtil.isBlank(key.getPrivateKey())) {
                missing.add(ChannelConfigFieldEnum.PRIVATE_KEY);
            }
        }
        return missing;
    }
}
