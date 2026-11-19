package cn.daxpay.open.plugin.ai.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/// # AI 对话回答结果
///
/// 同步对话返回会话 id 与完整回答, 前端据此接管后续多轮对话.
@Data
@Accessors(chain = true)
@Schema(title = "AI 对话回答结果")
public class AiChatResult {

    @Schema(description = "会话ID")
    private Long sessionId;

    @Schema(description = "回答内容(Markdown)")
    private String content;

    @Schema(description = "思考过程(开启展示且模型返回时才有值)")
    private String reasoning;
}
