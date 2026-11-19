package cn.daxpay.open.plugin.ai.result;

import cn.daxpay.open.platform.core.result.BaseResult;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/// # AI 消息结果
///
@EqualsAndHashCode(callSuper = true)
@Data
@Accessors(chain = true)
@Schema(title = "AI 消息结果")
public class AiChatMessageResult extends BaseResult {

    @Schema(description = "角色: user-用户 / assistant-AI 助手")
    private String role;

    @Schema(description = "消息内容")
    private String content;

    @Schema(description = "思考过程(仅助手消息可能返回)")
    private String reasoning;
}
