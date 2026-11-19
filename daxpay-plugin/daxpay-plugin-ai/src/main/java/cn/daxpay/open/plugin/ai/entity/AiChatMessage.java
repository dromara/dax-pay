package cn.daxpay.open.plugin.ai.entity;

import cn.daxpay.open.platform.common.mybatisplus.base.MpBaseEntity;
import cn.daxpay.open.platform.common.mybatisplus.function.ToResult;
import cn.daxpay.open.plugin.ai.convert.AiChatMessageConvert;
import cn.daxpay.open.plugin.ai.result.AiChatMessageResult;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/// # AI 对话消息
///
/// 会话内的单条消息, 角色见 [cn.daxpay.open.plugin.ai.enums.AiChatMessageRoleEnum].
/// 消息按主键(雪花, 单调递增)排序还原对话顺序, 不依赖 create_time.
@EqualsAndHashCode(callSuper = true)
@Data
@Accessors(chain = true)
@TableName("ai_chat_message")
public class AiChatMessage extends MpBaseEntity implements ToResult<AiChatMessageResult> {

    /// 会话ID
    private Long sessionId;

    /// 用户ID(冗余, 用于归属校验与会话清理)
    private Long userId;

    /// 角色: user-用户 / assistant-AI 助手
    private String role;

    /// 消息内容
    private String content;

    /// 思考过程(仅助手消息可能有值, 由配置开关控制是否落库)
    private String reasoning;

    @Override
    public AiChatMessageResult toResult() {
        return AiChatMessageConvert.CONVERT.toResult(this);
    }
}
