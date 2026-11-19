package cn.daxpay.open.plugin.ai.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.experimental.Accessors;

/// # AI 会话删除参数
///
@Data
@Accessors(chain = true)
@Schema(title = "AI 会话删除参数")
public class AiChatSessionDeleteParam {

    /// 会话ID
    @NotNull(message = "{validation.field.aiSessionId.notNull}")
    @Schema(description = "会话ID")
    private Long sessionId;
}
