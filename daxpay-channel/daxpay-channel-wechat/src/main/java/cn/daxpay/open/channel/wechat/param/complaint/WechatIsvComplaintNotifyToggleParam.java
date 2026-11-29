package cn.daxpay.open.channel.wechat.param.complaint;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 服务商投诉回调开关参数
///
/// 服务商投诉通知地址为服务商级(一个服务商一个地址, 收全部子商户推送), 故无商户入参。
@Data
@Accessors(chain = true)
@Schema(title = "服务商投诉回调开关参数")
public class WechatIsvComplaintNotifyToggleParam {

    @Schema(description = "是否启用")
    @NotNull(message = "{validation.field.enabled.notNull}")
    private Boolean enabled;
}
