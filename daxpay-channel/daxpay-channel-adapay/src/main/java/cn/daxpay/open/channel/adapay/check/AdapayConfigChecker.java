package cn.daxpay.open.channel.adapay.check;

import cn.daxpay.open.channel.adapay.dao.direct.AdapayDirectKeyConfigManager;
import cn.daxpay.open.channel.adapay.entity.direct.AdapayDirectKeyConfig;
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

/// # Adapay 通道商户配置完整性检查器(ada_pay)
///
/// 检查项: `adapay_direct_key_config`(按通道商户号一行, 单环境)的
/// Adapay 应用 ID(adapayAppId) / API Key(apiKey) / 商户私钥(privateKey);
/// 平台公钥(publicKey)为空时通道侧回退全局默认公钥, 可空不参与判定。
/// 查询走 Manager 批量(lambdaQuery in), **绕开**
/// [cn.daxpay.open.channel.adapay.service.direct.AdapayDirectKeyConfigService#findByChannelMchNo]
/// 的懒建(写库落空行)副作用。
@Component
@RequiredArgsConstructor
public class AdapayConfigChecker implements ChannelMerchantConfigChecker {

    private final AdapayDirectKeyConfigManager adapayDirectKeyConfigManager;

    @Override
    public Set<String> getProducts() {
        return Set.of(ProductEnum.ADA_PAY.getCode());
    }

    @Override
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchantRef> merchants) {
        // 密钥配置一次批量查询(一通道商户一行)
        Map<String, AdapayDirectKeyConfig> keyMap = adapayDirectKeyConfigManager
                .listByChannelMchNos(merchants.stream().map(ChannelMerchantRef::getChannelMchNo).toList()).stream()
                .collect(Collectors.toMap(AdapayDirectKeyConfig::getChannelMchNo, Function.identity(), (a, b) -> a));

        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        for (ChannelMerchantRef ref : merchants) {
            List<ChannelConfigFieldEnum> missing = new ArrayList<>();
            AdapayDirectKeyConfig key = keyMap.get(ref.getChannelMchNo());
            // Adapay 应用 ID
            if (Objects.isNull(key) || StrUtil.isBlank(key.getAdapayAppId())) {
                missing.add(ChannelConfigFieldEnum.APP_ID);
            }
            // API Key(请求头 Authorization)
            if (Objects.isNull(key) || StrUtil.isBlank(key.getApiKey())) {
                missing.add(ChannelConfigFieldEnum.API_KEY);
            }
            // 商户私钥
            if (Objects.isNull(key) || StrUtil.isBlank(key.getPrivateKey())) {
                missing.add(ChannelConfigFieldEnum.PRIVATE_KEY);
            }
            resultMap.put(ref.getId(), missing.isEmpty()
                    ? ChannelMerchantConfigCheckResult.configured()
                    : ChannelMerchantConfigCheckResult.unconfigured(missing));
        }
        return resultMap;
    }
}
