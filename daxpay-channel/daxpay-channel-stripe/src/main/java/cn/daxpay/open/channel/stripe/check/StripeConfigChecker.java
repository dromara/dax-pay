package cn.daxpay.open.channel.stripe.check;

import cn.daxpay.open.channel.stripe.dao.StripeChannelMerchantManager;
import cn.daxpay.open.channel.stripe.dao.StripeKeyConfigManager;
import cn.daxpay.open.channel.stripe.entity.StripeChannelMerchant;
import cn.daxpay.open.channel.stripe.entity.StripeKeyConfig;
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

/// # Stripe 通道商户配置完整性检查器(stripe_pay)
///
/// 检查项:
/// 1. 绑定: `stripe_channel_merchant.accountId`(Stripe 账户 ID, acct_xxx, 商户行级)
/// 2. 密钥: `stripe_key_config`(按通道商户号, 单环境; 测试/生产由密钥前缀自标识,
///    无沙箱列不加 sandbox 条件)的 Secret Key(secretKey) / Publishable Key(publishableKey) /
///    Webhook 签名密钥(webhookSecret)
///
/// 查询走 Manager 批量(lambdaQuery in), 只读无懒建副作用,
/// 绕开 `StripeKeyConfigService.findByChannelMchNo` 的懒建(写库落空行)副作用。
@Component
@RequiredArgsConstructor
public class StripeConfigChecker implements ChannelMerchantConfigChecker {

    private final StripeChannelMerchantManager stripeChannelMerchantManager;
    private final StripeKeyConfigManager stripeKeyConfigManager;

    @Override
    public Set<String> getProducts() {
        return Set.of(ProductEnum.STRIPE_PAY.getCode());
    }

    @Override
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchantRef> merchants) {
        List<String> channelMchNos = merchants.stream().map(ChannelMerchantRef::getChannelMchNo).toList();
        // 绑定与密钥各一次批量查询(channelMchNo 全局唯一, 一通道商户一行)
        Map<String, StripeChannelMerchant> bindingMap = stripeChannelMerchantManager
                .listByChannelMchNos(channelMchNos).stream()
                .collect(Collectors.toMap(StripeChannelMerchant::getChannelMchNo, Function.identity(), (a, b) -> a));
        Map<String, StripeKeyConfig> keyMap = stripeKeyConfigManager
                .listByChannelMchNos(channelMchNos).stream()
                .collect(Collectors.toMap(StripeKeyConfig::getChannelMchNo, Function.identity(), (a, b) -> a));

        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        for (ChannelMerchantRef ref : merchants) {
            List<ChannelConfigFieldEnum> missing = new ArrayList<>();
            StripeChannelMerchant binding = bindingMap.get(ref.getChannelMchNo());
            // Stripe 账户 ID(绑定行缺失或未填同报)
            if (Objects.isNull(binding) || StrUtil.isBlank(binding.getAccountId())) {
                missing.add(ChannelConfigFieldEnum.MCH_NO);
            }
            StripeKeyConfig key = keyMap.get(ref.getChannelMchNo());
            if (Objects.isNull(key)) {
                // 密钥配置行缺失: 按首字段报
                missing.add(ChannelConfigFieldEnum.API_KEY);
            } else {
                // Secret Key
                if (StrUtil.isBlank(key.getSecretKey())) {
                    missing.add(ChannelConfigFieldEnum.API_KEY);
                }
                // Publishable Key
                if (StrUtil.isBlank(key.getPublishableKey())) {
                    missing.add(ChannelConfigFieldEnum.PUBLIC_KEY);
                }
                // Webhook 签名密钥
                if (StrUtil.isBlank(key.getWebhookSecret())) {
                    missing.add(ChannelConfigFieldEnum.APP_SECRET);
                }
            }
            resultMap.put(ref.getId(), buildResult(missing));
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
