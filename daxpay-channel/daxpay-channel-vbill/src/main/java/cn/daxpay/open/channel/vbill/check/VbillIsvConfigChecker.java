package cn.daxpay.open.channel.vbill.check;

import cn.daxpay.open.channel.vbill.dao.isv.VbillIsvChannelMerchantManager;
import cn.daxpay.open.channel.vbill.dao.isv.VbillIsvKeyConfigManager;
import cn.daxpay.open.channel.vbill.entity.isv.VbillIsvChannelMerchant;
import cn.daxpay.open.channel.vbill.entity.isv.VbillIsvKeyConfig;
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

/// # 随行付服务商通道商户配置完整性检查器(vbill_pay)
///
/// 检查项:
/// 1. 绑定: `vbill_isv_channel_merchant.vbillMchNo`(天阙商户号 mno, 商户行级)
/// 2. 服务商密钥: `vbill_isv_key_config`(按 product+沙箱, 产品级共享)的
///    机构号(orgId) / 商户私钥(privateKey) / 天阙公钥(publicKey)
///
/// 绑定走 Manager 批量(lambdaQuery in), 产品级密钥走 Manager 只读 findByProductAndSandbox,
/// 绕开 `VbillIsvKeyConfigService` 的懒建(写库落空行)副作用。
@Component
@RequiredArgsConstructor
public class VbillIsvConfigChecker implements ChannelMerchantConfigChecker {

    private final VbillIsvChannelMerchantManager vbillIsvChannelMerchantManager;
    private final VbillIsvKeyConfigManager vbillIsvKeyConfigManager;

    @Override
    public Set<String> getProducts() {
        return Set.of(ProductEnum.VBILL_PAY.getCode());
    }

    @Override
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchantRef> merchants) {
        // 商户行级天阙商户号绑定一次批量查询
        Map<String, VbillIsvChannelMerchant> bindingMap = vbillIsvChannelMerchantManager
                .listByChannelMchNos(merchants.stream().map(ChannelMerchantRef::getChannelMchNo).toList()).stream()
                .collect(Collectors.toMap(VbillIsvChannelMerchant::getChannelMchNo, Function.identity(), (a, b) -> a));
        // 产品级服务商密钥单次查询(双环境并存, 按商户沙箱标志取对应环境)
        Optional<VbillIsvKeyConfig> productKey = vbillIsvKeyConfigManager
                .findByProductAndSandbox(ProductEnum.VBILL_PAY.getCode(), merchants.getFirst().isSandbox());

        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        for (ChannelMerchantRef ref : merchants) {
            List<ChannelConfigFieldEnum> missing = new ArrayList<>();
            VbillIsvChannelMerchant binding = bindingMap.get(ref.getChannelMchNo());
            // 天阙商户号(绑定行缺失或未填同报)
            if (Objects.isNull(binding) || StrUtil.isBlank(binding.getVbillMchNo())) {
                missing.add(ChannelConfigFieldEnum.MCH_NO);
            }
            VbillIsvKeyConfig key = productKey.orElse(null);
            if (Objects.isNull(key)) {
                // 服务商密钥行缺失: 按首字段报
                missing.add(ChannelConfigFieldEnum.PARTNER_ID);
            } else {
                // 机构号
                if (StrUtil.isBlank(key.getOrgId())) {
                    missing.add(ChannelConfigFieldEnum.PARTNER_ID);
                }
                // 商户私钥
                if (StrUtil.isBlank(key.getPrivateKey())) {
                    missing.add(ChannelConfigFieldEnum.PRIVATE_KEY);
                }
                // 天阙公钥
                if (StrUtil.isBlank(key.getPublicKey())) {
                    missing.add(ChannelConfigFieldEnum.PUBLIC_KEY);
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
