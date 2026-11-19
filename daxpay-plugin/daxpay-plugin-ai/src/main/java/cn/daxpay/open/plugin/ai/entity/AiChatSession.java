package cn.daxpay.open.plugin.ai.entity;

import cn.daxpay.open.platform.common.mybatisplus.base.MpBaseEntity;
import cn.daxpay.open.platform.common.mybatisplus.function.ToResult;
import cn.daxpay.open.plugin.ai.convert.AiChatSessionConvert;
import cn.daxpay.open.plugin.ai.result.AiChatSessionResult;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;

/// # AI 对话会话
///
/// 运营端 AI 助手的会话主表, 按用户隔离;
/// 标题默认取首条用户消息摘要, 支持重命名.
@EqualsAndHashCode(callSuper = true)
@Data
@Accessors(chain = true)
@TableName("ai_chat_session")
public class AiChatSession extends MpBaseEntity implements ToResult<AiChatSessionResult> {

    /// 用户ID
    private Long userId;

    /// 会话标题
    private String title;

    /// 消息数量
    private Integer messageCount;

    /// 最后消息时间
    private OffsetDateTime lastMessageTime;

    @Override
    public AiChatSessionResult toResult() {
        return AiChatSessionConvert.CONVERT.toResult(this);
    }
}
