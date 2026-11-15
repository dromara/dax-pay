package cn.daxpay.open.channel.leshua.check;

import cn.daxpay.open.channel.leshua.dao.isv.LeshuaIsvChannelMerchantManager;
import cn.daxpay.open.channel.leshua.dao.isv.LeshuaIsvKeyConfigManager;
import cn.daxpay.open.channel.leshua.entity.isv.LeshuaIsvChannelMerchant;
import cn.daxpay.open.channel.leshua.entity.isv.LeshuaIsvKeyConfig;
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
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/// # 乐刷服务商通道商户配置完整性检查器(leshua_pay)
///
/// 检查项:
/// 1. 绑定: `leshua_isv_channel_merchant.lsMchNo`(乐刷商户号, 商户行级)
/// 2. 服务商密钥: `leshua_isv_key_config`(按 product+沙箱, 产品级共享)的交易密钥(tradeKey)
///    与通知密钥(notifyKey)缺一即报 API_KEY(合并为一项); signType 有默认值不参与判定
///
/// 绑定走 Manager 批量(lambdaQuery in), 产品级密钥走 Manager 只读 findByProductAndSandbox,
/// 绕开 `LeshuaIsvKeyConfigService` 的懒建(写库落空行)副作用。
@Component
@RequiredArgsConstructor
public class LeshuaIsvConfigChecker implements ChannelMerchantConfigChecker {

    private final LeshuaIsvChannelMerchantManager leshuaIsvChannelMerchantManager;
    private final LeshuaIsvKeyConfigManager leshuaIsvKeyConfigManager;

    @Override
    public Set<String> getProducts() {
        return Set.of(ProductEnum.LESHUA_PAY.getCode());
    }

    @Override
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchantRef> merchants) {
        // 商户行级乐刷商户号绑定一次批量查询
        Map<String, LeshuaIsvChannelMerchant> bindingMap = leshuaIsvChannelMerchantManager
                .listByChannelMchNos(merchants.stream().map(ChannelMerchantRef::getChannelMchNo).toList()).stream()
                .collect(Collectors.toMap(LeshuaIsvChannelMerchant::getChannelMchNo, Function.identity(), (a, b) -> a));
        // 产品级服务商密钥单次查询(双环境并存, 按商户沙箱标志取对应环境)
        Optional<LeshuaIsvKeyConfig> productKey = leshuaIsvKeyConfigManager
                .findByProductAndSandbox(ProductEnum.LESHUA_PAY.getCode(), merchants.getFirst().isSandbox());

        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        for (ChannelMerchantRef ref : merchants) {
            List<ChannelConfigFieldEnum> missing = new ArrayList<>();
            LeshuaIsvChannelMerchant binding = bindingMap.get(ref.getChannelMchNo());
            // 乐刷商户号(绑定行缺失或未填同报)
            if (Objects.isNull(binding) || StrUtil.isBlank(binding.getLsMchNo())) {
                missing.add(ChannelConfigFieldEnum.MCH_NO);
            }
            // 产品级密钥: 交易密钥/通知密钥缺一即报 API_KEY(合并为一项, 行缺失按首字段报)
            LeshuaIsvKeyConfig key = productKey.orElse(null);
            if (Objects.isNull(key) || StrUtil.isBlank(key.getTradeKey()) || StrUtil.isBlank(key.getNotifyKey())) {
                missing.add(ChannelConfigFieldEnum.API_KEY);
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
