package cn.daxpay.open.payment.wx.param.channel;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 通道商户微信应用能力绑定单项
///
@Data
@Accessors(chain = true)
@Schema(title = "通道商户微信应用能力绑定单项")
public class WxChannelAppCapabilityParam {

    @NotBlank(message = "{validation.field.capability.notBlank}")
    @Schema(description = "支付能力编码")
    private String capability;

    @NotNull(message = "{validation.field.wxAppRefId.notNull}")
    @Schema(description = "微信商户应用主键")
    private Long wxAppRefId;
}
