package cn.daxpay.open.channel.douyin.check;

import cn.daxpay.open.channel.douyin.dao.direct.DouyinDirectChannelMerchantManager;
import cn.daxpay.open.channel.douyin.dao.direct.DouyinDirectKeyConfigManager;
import cn.daxpay.open.channel.douyin.entity.direct.DouyinDirectChannelMerchant;
import cn.daxpay.open.channel.douyin.entity.direct.DouyinDirectKeyConfig;
import cn.daxpay.open.payment.auth.core.AppScopeEnum;
import cn.daxpay.open.payment.douyin.dao.channel.DyChannelAppCapabilityManager;
import cn.daxpay.open.payment.douyin.dao.merchant.DyMchAppManager;
import cn.daxpay.open.payment.douyin.entity.channel.DyChannelAppCapability;
import cn.daxpay.open.payment.douyin.entity.merchant.DyMchApp;
import cn.daxpay.open.payment.douyin.enums.DyAppTypeEnum;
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

/// # 抖音通道商户配置完整性检查器(douyin_pay)
///
/// 检查项:
/// 1. 绑定: `douyin_direct_channel_merchant.dyMchId`(抖音商户号, 商户行级, 单环境)
/// 2. 密钥: `douyin_direct_key_config`(按通道商户号一行, 单环境)的
///    商户私钥(merchantPrivateKey) / 商家公钥证书序列号(merchantSerialNumber) / 接口加密密钥(encryptKey)
///
/// 查询全部走 Manager 批量(lambdaQuery in), **绕开**
/// [cn.daxpay.open.channel.douyin.service.direct.DouyinDirectKeyConfigService#findByChannelMchNo]
/// 的懒建(写库落空行)副作用。
@Component
@RequiredArgsConstructor
public class DouyinConfigChecker implements ChannelMerchantConfigChecker {

    private final DyChannelAppCapabilityManager capabilityManager;
    private final DyMchAppManager appManager;
    private final DouyinDirectChannelMerchantManager douyinDirectChannelMerchantManager;

    private final DouyinDirectKeyConfigManager douyinDirectKeyConfigManager;

    @Override
    public List<String> findByUpstream(String mchNo, String keyword) {
        return douyinDirectChannelMerchantManager.lambdaQuery()
                .eq(StrUtil.isNotBlank(mchNo), DouyinDirectChannelMerchant::getMchNo, mchNo)
                .like(DouyinDirectChannelMerchant::getDyMchId, keyword)
                .list().stream().map(DouyinDirectChannelMerchant::getChannelMchNo).toList();
    }

    @Override
    public Set<String> getProducts() {
        return Set.of(ProductEnum.DOUYIN_PAY.getCode());
    }

    @Override
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchantRef> merchants) {
        List<String> channelMchNos = merchants.stream().map(ChannelMerchantRef::getChannelMchNo).toList();
        // 绑定与密钥各一次批量查询(channelMchNo 全局唯一, 一通道商户一行)
        Map<String, DouyinDirectChannelMerchant> bindingMap = douyinDirectChannelMerchantManager
                .listByChannelMchNos(channelMchNos).stream()
                .collect(Collectors.toMap(DouyinDirectChannelMerchant::getChannelMchNo, Function.identity(), (a, b) -> a));
        Map<String, DouyinDirectKeyConfig> keyMap = douyinDirectKeyConfigManager
                .listByChannelMchNos(channelMchNos).stream()
                .collect(Collectors.toMap(DouyinDirectKeyConfig::getChannelMchNo, Function.identity(), (a, b) -> a));

        // 只认可本商户兼容类型的显式绑定，历史平台应用不算可用
        var caps = capabilityManager.lambdaQuery()
                .in(DyChannelAppCapability::getChannelMchNo, channelMchNos)
                .eq(DyChannelAppCapability::getAppScope, AppScopeEnum.MERCHANT.getCode()).list();
        var ids = caps.stream().map(DyChannelAppCapability::getDyAppRefId).filter(Objects::nonNull).distinct().toList();
        Map<Long, DyMchApp> apps = ids.isEmpty() ? Map.of() : appManager.lambdaQuery()
                .in(DyMchApp::getId, ids).list().stream().collect(Collectors.toMap(DyMchApp::getId, Function.identity()));
        var byMerchant = caps.stream().collect(Collectors.groupingBy(DyChannelAppCapability::getChannelMchNo));
        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        for (ChannelMerchantRef ref : merchants) {
            List<ChannelConfigFieldEnum> missing = new ArrayList<>();
            DouyinDirectChannelMerchant binding = bindingMap.get(ref.getChannelMchNo());
            // 抖音商户号
            if (Objects.isNull(binding) || StrUtil.isBlank(binding.getDyMchId())) {
                missing.add(ChannelConfigFieldEnum.MCH_NO);
            }
            DouyinDirectKeyConfig key = keyMap.get(ref.getChannelMchNo());
            // 商户私钥
            if (Objects.isNull(key) || StrUtil.isBlank(key.getMerchantPrivateKey())) {
                missing.add(ChannelConfigFieldEnum.PRIVATE_KEY);
            }
            // 商家公钥证书序列号
            if (Objects.isNull(key) || StrUtil.isBlank(key.getMerchantSerialNumber())) {
                missing.add(ChannelConfigFieldEnum.SERIAL_NUMBER);
            }
            // 接口加密密钥
            if (Objects.isNull(key) || StrUtil.isBlank(key.getEncryptKey())) {
                missing.add(ChannelConfigFieldEnum.ENCRYPT_KEY);
            }
            resultMap.put(ref.getId(), missing.isEmpty()
                    ? ChannelMerchantConfigCheckResult.configured()
                    : ChannelMerchantConfigCheckResult.unconfigured(missing));
            var usable = byMerchant.getOrDefault(ref.getChannelMchNo(), List.of()).stream()
                    .filter(cap -> {
                        var app = apps.get(cap.getDyAppRefId());
                        return app != null && Objects.equals(app.getMchNo(), ref.getMchNo())
                                && DyAppTypeEnum.isCompatible(app.getAppType(), cap.getCapability());
                    }).map(DyChannelAppCapability::getCapability).distinct().toList();
            resultMap.get(ref.getId()).setUsableCapabilities(usable)
                    .setUpstreamMchNo(binding == null ? null : binding.getDyMchId());
        }
        return resultMap;
    }
}
