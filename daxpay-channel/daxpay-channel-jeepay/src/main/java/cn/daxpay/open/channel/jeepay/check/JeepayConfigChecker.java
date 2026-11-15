package cn.daxpay.open.channel.jeepay.check;

import cn.daxpay.open.channel.jeepay.dao.JeepayKeyConfigManager;
import cn.daxpay.open.channel.jeepay.entity.JeepayKeyConfig;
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

/// # Jeepay 通道商户配置完整性检查器(jee_pay)
///
/// 检查项: `jee_pay_key_config`(按通道商户号一行, 单环境, 无沙箱)的
/// 平台网关地址(serverUrl) / Jeepay 商户号(jeepayMchNo) / 应用 ID(appId) / 应用密钥(appSecret)。
/// 查询走 Manager 批量(lambdaQuery in), 与只读回显的
/// [cn.daxpay.open.channel.jeepay.service.config.JeepayKeyConfigService#findByChannelMchNo]
/// 同口径(该方法不写库, 但为满足批量契约避免 N+1, 此处直接走 Manager)。
@Component
@RequiredArgsConstructor
public class JeepayConfigChecker implements ChannelMerchantConfigChecker {

    private final JeepayKeyConfigManager jeepayKeyConfigManager;

    @Override
    public Set<String> getProducts() {
        return Set.of(ProductEnum.JEE_PAY.getCode());
    }

    @Override
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchantRef> merchants) {
        // 密钥配置一次批量查询(一通道商户一行)
        Map<String, JeepayKeyConfig> keyMap = jeepayKeyConfigManager
                .listByChannelMchNos(merchants.stream().map(ChannelMerchantRef::getChannelMchNo).toList()).stream()
                .collect(Collectors.toMap(JeepayKeyConfig::getChannelMchNo, Function.identity(), (a, b) -> a));

        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        for (ChannelMerchantRef ref : merchants) {
            List<ChannelConfigFieldEnum> missing = new ArrayList<>();
            JeepayKeyConfig key = keyMap.get(ref.getChannelMchNo());
            // Jeepay 平台网关地址
            if (Objects.isNull(key) || StrUtil.isBlank(key.getServerUrl())) {
                missing.add(ChannelConfigFieldEnum.GATEWAY_URL);
            }
            // Jeepay 商户号
            if (Objects.isNull(key) || StrUtil.isBlank(key.getJeepayMchNo())) {
                missing.add(ChannelConfigFieldEnum.MCH_NO);
            }
            // 应用 ID
            if (Objects.isNull(key) || StrUtil.isBlank(key.getAppId())) {
                missing.add(ChannelConfigFieldEnum.APP_ID);
            }
            // 应用密钥(MD5 签名)
            if (Objects.isNull(key) || StrUtil.isBlank(key.getAppSecret())) {
                missing.add(ChannelConfigFieldEnum.APP_SECRET);
            }
            resultMap.put(ref.getId(), missing.isEmpty()
                    ? ChannelMerchantConfigCheckResult.configured()
                    : ChannelMerchantConfigCheckResult.unconfigured(missing));
        }
        return resultMap;
    }
}
