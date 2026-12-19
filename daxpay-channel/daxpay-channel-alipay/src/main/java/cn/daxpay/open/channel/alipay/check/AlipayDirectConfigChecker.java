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
import java.util.Comparator;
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
/// 多应用时任一应用密钥配置完整即视为应用块已配置; 全部不完整时取缺失项最少的应用报告其缺失清单。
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
        List<Long> appIds = appsByChannel.values().stream()
                .flatMap(List::stream)
                .map(AlipayDirectApp::getId)
                .toList();
        // 双环境并存: 同一应用 sandbox/prod 各一行, 按商户沙箱标志取对应环境
        Map<Long, AlipayDirectAppKeyConfig> keyByAppId = appIds.isEmpty() ? Map.of()
                : alipayDirectAppKeyConfigManager.listByAppIdsAndSandbox(appIds, merchants.getFirst().isSandbox()).stream()
                .collect(Collectors.toMap(AlipayDirectAppKeyConfig::getAlipayDirectAppId, Function.identity(), (a, b) -> a));

        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        for (ChannelMerchantRef ref : merchants) {
            List<ChannelConfigFieldEnum> missing = new ArrayList<>();
            AlipayDirectChannelMerchant binding = bindingMap.get(ref.getChannelMchNo());
            // 商户 PID
            if (Objects.isNull(binding) || StrUtil.isBlank(binding.getAlipayUserId())) {
                missing.add(ChannelConfigFieldEnum.MCH_NO);
            }
            List<AlipayDirectApp> apps = appsByChannel.getOrDefault(ref.getChannelMchNo(), List.of());
            if (apps.isEmpty()) {
                // 未创建任何支付宝直连应用
                missing.add(ChannelConfigFieldEnum.APP_ID);
            } else {
                // 任一应用密钥配置完整即视为应用块已配置; 全部不完整取缺失最少的应用报告
                List<List<ChannelConfigFieldEnum>> appMissings = apps.stream()
                        .map(app -> keyMissing(keyByAppId.get(app.getId())))
                        .toList();
                List<ChannelConfigFieldEnum> best = appMissings.stream()
                        .filter(List::isEmpty)
                        .findFirst()
                        .orElseGet(() -> appMissings.stream()
                                .min(Comparator.comparingInt(List::size))
                                .orElse(List.of()));
                missing.addAll(best);
            }
            // 支付能力绑定
            List<AlipayDirectAppCapability> caps = capsByChannel.getOrDefault(ref.getChannelMchNo(), List.of());
            var byId = apps.stream().collect(Collectors.toMap(AlipayDirectApp::getId, Function.identity()));
            var usable = caps.stream().filter(cap -> {
                var app = byId.get(cap.getAlipayDirectAppId());
                return app != null && Objects.equals(app.getMchNo(), ref.getMchNo())
                        && AlipayDirectAppTypeCode.isCompatible(app.getAppType(), cap.getCapability())
                        && keyMissing(keyByAppId.get(app.getId())).isEmpty();
            }).map(AlipayDirectAppCapability::getCapability).distinct().toList();
            if (usable.isEmpty()) {
                missing.add(ChannelConfigFieldEnum.NO_CAPABILITY_BOUND);
            } else if (caps.stream().anyMatch(c -> PayCapabilityEnum.ALIPAY_JSAPI.getCode().equals(c.getCapability()))
                    && apps.stream().noneMatch(app -> AlipayDirectAppTypeCode.MINI_PROGRAM.equals(app.getAppType()))) {
                // 已绑定 JSAPI 能力却无小程序类型应用: 下单时无法生成 op_app_id(唤起收银台的小程序应用ID)
                missing.add(ChannelConfigFieldEnum.MINI_APP_ID);
            }
            resultMap.put(ref.getId(), missing.isEmpty()
                    ? ChannelMerchantConfigCheckResult.configured()
                    : ChannelMerchantConfigCheckResult.unconfigured(missing));
            resultMap.get(ref.getId()).setUsableCapabilities(usable)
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
