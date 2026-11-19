package cn.daxpay.open.plugin.ai.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.experimental.Accessors;

/// # AI 重新生成参数
///
/// 重新生成当前会话的最后一条回答(删除末尾助手消息后重跑模型).
@Data
@Accessors(chain = true)
@Schema(title = "AI 重新生成参数")
public class AiChatRegenerateParam {

    /// 会话ID
    @NotNull(message = "{validation.field.aiSessionId.notNull}")
    @Schema(description = "会话ID")
    private Long sessionId;
}
