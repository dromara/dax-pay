package cn.daxpay.open.channel.alipay.param.isv;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/// 指定支付宝扫码产品，显式空串恢复当面付
public record AlipayIsvQrProductCodeUpdateParam(
        @NotBlank(message = "{validation.field.channelMerchantNo.notBlank}") String channelMchNo,
        @NotNull String qrProductCode) {
}
