package cn.daxpay.open.plugin.ai.dao;

import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import cn.daxpay.open.plugin.ai.entity.AiChatMessage;
import org.springframework.stereotype.Repository;

import java.util.List;

/// # AI 消息 Manager
///
@Repository
public class AiChatMessageManager extends BaseManager<AiChatMessageMapper, AiChatMessage> {

    /// 会话内全部消息(按主键正序, 即对话时序)
    public List<AiChatMessage> listBySession(Long sessionId) {
        return lambdaQuery()
                .eq(AiChatMessage::getSessionId, sessionId)
                .orderByAsc(AiChatMessage::getId)
                .list();
    }

    /// 会话内最近 N 条消息(按主键倒序返回, 调用方自行翻转)
    ///
    /// 用分页插件生成方言无关的 limit, 避免 .last("limit N") 写死方言.
    public List<AiChatMessage> listRecent(Long sessionId, int limit) {
        return listLimit(limit, query -> query
                .eq(AiChatMessage::getSessionId, sessionId)
                .orderByDesc(AiChatMessage::getId));
    }
}
