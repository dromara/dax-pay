package cn.daxpay.open.plugin.ai.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.experimental.Accessors;

/// # AI 会话重命名参数
///
@Data
@Accessors(chain = true)
@Schema(title = "AI 会话重命名参数")
public class AiChatSessionRenameParam {

    /// 会话ID
    @NotNull(message = "{validation.field.aiSessionId.notNull}")
    @Schema(description = "会话ID")
    private Long sessionId;

    /// 新标题
    @NotBlank(message = "{validation.field.aiSessionTitle.notBlank}")
    @Size(max = 100, message = "{validation.field.aiSessionTitle.size}")
    @Schema(description = "新标题")
    private String title;
}
