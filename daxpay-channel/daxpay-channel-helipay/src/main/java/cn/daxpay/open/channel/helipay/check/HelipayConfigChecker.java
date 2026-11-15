package cn.daxpay.open.channel.helipay.check;

import cn.daxpay.open.channel.helipay.dao.HelipayKeyConfigManager;
import cn.daxpay.open.channel.helipay.entity.HelipayKeyConfig;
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

/// # 合利宝通道商户配置完整性检查器(heli_pay)
///
/// 检查项: `helipay_key_config`(按通道商户号一行, 单环境, 无沙箱)的
/// 商户编号(customerNumber) / 扫码产品签名密钥(signKey);
/// 子商户号(subCustomerNumber)/公众号 AppId(publicAppId)等为场景附加项, 可空不参与判定。
/// 查询走 Manager 批量(lambdaQuery in), 与只读回显的
/// [cn.daxpay.open.channel.helipay.service.config.HelipayKeyConfigService#findByChannelMchNo]
/// 同口径(该方法不写库, 但为满足批量契约避免 N+1, 此处直接走 Manager)。
@Component
@RequiredArgsConstructor
public class HelipayConfigChecker implements ChannelMerchantConfigChecker {

    private final HelipayKeyConfigManager helipayKeyConfigManager;

    @Override
    public Set<String> getProducts() {
        return Set.of(ProductEnum.HELI_PAY.getCode());
    }

    @Override
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchantRef> merchants) {
        // 密钥配置一次批量查询(一通道商户一行)
        Map<String, HelipayKeyConfig> keyMap = helipayKeyConfigManager
                .listByChannelMchNos(merchants.stream().map(ChannelMerchantRef::getChannelMchNo).toList()).stream()
                .collect(Collectors.toMap(HelipayKeyConfig::getChannelMchNo, Function.identity(), (a, b) -> a));

        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        for (ChannelMerchantRef ref : merchants) {
            List<ChannelConfigFieldEnum> missing = new ArrayList<>();
            HelipayKeyConfig key = keyMap.get(ref.getChannelMchNo());
            // 合利宝商户编号
            if (Objects.isNull(key) || StrUtil.isBlank(key.getCustomerNumber())) {
                missing.add(ChannelConfigFieldEnum.PARTNER_ID);
            }
            // 扫码产品签名密钥(MD5 签名与回调验签共用)
            if (Objects.isNull(key) || StrUtil.isBlank(key.getSignKey())) {
                missing.add(ChannelConfigFieldEnum.API_KEY);
            }
            resultMap.put(ref.getId(), missing.isEmpty()
                    ? ChannelMerchantConfigCheckResult.configured()
                    : ChannelMerchantConfigCheckResult.unconfigured(missing));
        }
        return resultMap;
    }
}
