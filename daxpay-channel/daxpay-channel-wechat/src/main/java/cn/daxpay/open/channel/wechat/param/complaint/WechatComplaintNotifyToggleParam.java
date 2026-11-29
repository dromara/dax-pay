package cn.daxpay.open.channel.wechat.param.complaint;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 投诉回调开关参数
///
@Data
@Accessors(chain = true)
@Schema(title = "投诉回调开关参数")
public class WechatComplaintNotifyToggleParam {

    @Schema(description = "通道商户号")
    @NotBlank(message = "{validation.field.channelMerchantNo.notBlank}")
    private String channelMchNo;

    @Schema(description = "是否启用")
    @NotNull(message = "{validation.field.enabled.notNull}")
    private Boolean enabled;
}
