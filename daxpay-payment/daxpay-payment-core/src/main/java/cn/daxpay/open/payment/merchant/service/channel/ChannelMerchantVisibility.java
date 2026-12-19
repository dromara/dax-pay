package cn.daxpay.open.payment.merchant.service.channel;

import cn.daxpay.open.payment.common.check.channel.ChannelConfigFieldEnum;
import cn.daxpay.open.payment.merchant.result.channel.ChannelMerchantResult;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import lombok.experimental.UtilityClass;

import java.util.List;

/// 商户 Web 与移动端统一裁剪检查结果。仅在完成归属检查后用于当前响应，不影响运营端和实际配置。
@UtilityClass
public class ChannelMerchantVisibility {

    /// 保留汇总状态和已引用但不可用的能力，不把平台维护的缺项当作商户自助配置项。
    public void forMerchant(ChannelMerchantResult result) {
        if (result.getMissingFields() == null || result.getMissingFields().isEmpty()) {
            return;
        }
        var product = ProductEnum.findByCodeOrNull(result.getProduct());
        List<String> visible = switch (product) {
            case WECHAT_PAY, ALIPAY, DOUYIN_PAY -> result.getMissingFields();
            case WECHAT_ISV -> List.of(ChannelConfigFieldEnum.SUB_MCH_NO.getCode());
            case ALIPAY_ISV -> List.of(ChannelConfigFieldEnum.MCH_NO.getCode(), ChannelConfigFieldEnum.AUTH_TOKEN.getCode());
            case null, default -> List.of();
        };
        result.setMissingFields(result.getMissingFields().stream().filter(visible::contains).toList());
    }
}
