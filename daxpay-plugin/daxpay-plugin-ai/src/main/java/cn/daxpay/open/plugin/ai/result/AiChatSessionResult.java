package cn.daxpay.open.plugin.ai.result;

import cn.daxpay.open.platform.core.result.BaseResult;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;

/// # AI 会话结果
///
@EqualsAndHashCode(callSuper = true)
@Data
@Accessors(chain = true)
@Schema(title = "AI 会话结果")
public class AiChatSessionResult extends BaseResult {

    @Schema(description = "会话标题")
    private String title;

    @Schema(description = "消息数量")
    private Integer messageCount;

    @Schema(description = "最后消息时间")
    private OffsetDateTime lastMessageTime;
}
