package cn.daxpay.open.payment.douyin.service.platform;

import cn.daxpay.open.payment.masterdata.dao.capability.PayProductCapabilityManager;
import cn.daxpay.open.payment.masterdata.entity.product.PayProductCapability;
import cn.daxpay.open.payment.douyin.result.DyCapabilityOption;
import cn.daxpay.open.platform.common.i18n.util.I18nUtil;
import cn.daxpay.open.platform.core.enums.pay.channel.PayCapabilityEnum;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/// # 抖音商户应用可绑定的支付能力
@Service
@RequiredArgsConstructor
public class DyPlatformAppCapabilityService {

    private final PayProductCapabilityManager payProductCapabilityManager;

    /// 按支付产品查询可绑定的能力候选（pay_md_product_capability 白名单）
    public List<DyCapabilityOption> listSupportedCapabilities(String product) {
        if (StrUtil.isBlank(product)) {
            return List.of();
        }
        return payProductCapabilityManager.listByProduct(product).stream()
                .map(PayProductCapability::getCapabilityCode)
                .filter(StrUtil::isNotBlank)
                .distinct()
                .map(code -> {
                    PayCapabilityEnum cap = PayCapabilityEnum.findByCode(code);
                    String name = Objects.nonNull(cap) ? I18nUtil.getEnumName(cap) : code;
                    return new DyCapabilityOption(code, name);
                })
                .toList();
    }
}
