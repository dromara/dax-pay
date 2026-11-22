package cn.daxpay.open.payment.admin.param.notify;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.experimental.Accessors;

/// 撤回消息批次参数
@Data
@Accessors(chain = true)
@Schema(title = "撤回消息批次参数")
public class NotifyMessageRevokeParam {

    @NotBlank(message = "{validation.field.messageBizNo.notBlank}")
    @Schema(description = "消息批次号(一次发送共享, 如 manual:xxx)")
    private String bizNo;
}
