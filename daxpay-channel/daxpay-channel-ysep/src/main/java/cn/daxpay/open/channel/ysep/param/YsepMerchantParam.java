package cn.daxpay.open.channel.ysep.param;

import jakarta.validation.constraints.NotBlank;

/// 银盛直连建档与基本信息编辑。创建时提交平台商户号，编辑时按通道商户号定位。
public record YsepMerchantParam(
        String mchNo,
        String channelMchNo,
        @NotBlank(message = "{validation.field.channelMerchantName.notBlank}")
        String channelMerchantName,
        @NotBlank(message = "{validation.field.product.notBlank}") String product,
        String sponsorMchNo,
        String payeeMchNo,
        String businessCode
) {
}
