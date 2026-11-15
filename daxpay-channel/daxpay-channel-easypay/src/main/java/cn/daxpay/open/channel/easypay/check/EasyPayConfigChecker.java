package cn.daxpay.open.channel.easypay.check;

import cn.daxpay.open.channel.easypay.dao.EasyPayKeyConfigManager;
import cn.daxpay.open.channel.easypay.entity.EasyPayKeyConfig;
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

/// # 易支付通道商户配置完整性检查器(easy_pay)
///
/// 检查项: `easy_pay_key_config`(按通道商户号一行, 单环境, 无沙箱)的
/// 平台网关地址(serverUrl) / 商户 ID(partnerId) / 商户私钥(merchantPrivateKey) /
/// 平台验签公钥(platformPublicKey)。
/// 查询走 Manager 批量(lambdaQuery in), 与只读回显的
/// [cn.daxpay.open.channel.easypay.service.config.EasyPayKeyConfigService#findByChannelMchNo]
/// 同口径(该方法不写库, 但为满足批量契约避免 N+1, 此处直接走 Manager)。
@Component
@RequiredArgsConstructor
public class EasyPayConfigChecker implements ChannelMerchantConfigChecker {

    private final EasyPayKeyConfigManager easyPayKeyConfigManager;

    @Override
    public Set<String> getProducts() {
        return Set.of(ProductEnum.EASY_PAY.getCode());
    }

    @Override
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchantRef> merchants) {
        // 密钥配置一次批量查询(一通道商户一行)
        Map<String, EasyPayKeyConfig> keyMap = easyPayKeyConfigManager
                .listByChannelMchNos(merchants.stream().map(ChannelMerchantRef::getChannelMchNo).toList()).stream()
                .collect(Collectors.toMap(EasyPayKeyConfig::getChannelMchNo, Function.identity(), (a, b) -> a));

        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        for (ChannelMerchantRef ref : merchants) {
            List<ChannelConfigFieldEnum> missing = new ArrayList<>();
            EasyPayKeyConfig key = keyMap.get(ref.getChannelMchNo());
            // 易支付平台网关地址
            if (Objects.isNull(key) || StrUtil.isBlank(key.getServerUrl())) {
                missing.add(ChannelConfigFieldEnum.GATEWAY_URL);
            }
            // 易支付商户 ID(pid)
            if (Objects.isNull(key) || StrUtil.isBlank(key.getPartnerId())) {
                missing.add(ChannelConfigFieldEnum.PARTNER_ID);
            }
            // 商户私钥
            if (Objects.isNull(key) || StrUtil.isBlank(key.getMerchantPrivateKey())) {
                missing.add(ChannelConfigFieldEnum.PRIVATE_KEY);
            }
            // 易支付平台验签公钥
            if (Objects.isNull(key) || StrUtil.isBlank(key.getPlatformPublicKey())) {
                missing.add(ChannelConfigFieldEnum.PLATFORM_PUBLIC_KEY);
            }
            resultMap.put(ref.getId(), missing.isEmpty()
                    ? ChannelMerchantConfigCheckResult.configured()
                    : ChannelMerchantConfigCheckResult.unconfigured(missing));
        }
        return resultMap;
    }
}
