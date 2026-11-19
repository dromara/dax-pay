package cn.daxpay.open.plugin.ai.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.experimental.Accessors;

/// # AI 对话参数
///
@Data
@Accessors(chain = true)
@Schema(title = "AI 对话参数")
public class AiChatParam {

    /// 会话ID(为空时自动创建新会话)
    @Schema(description = "会话ID, 为空时自动创建新会话")
    private Long sessionId;

    /// 用户消息
    @NotBlank(message = "{validation.field.aiMessage.notBlank}")
    @Schema(description = "用户消息")
    private String message;
}
