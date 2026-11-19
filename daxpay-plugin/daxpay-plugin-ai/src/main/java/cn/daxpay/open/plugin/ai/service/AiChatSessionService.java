package cn.daxpay.open.plugin.ai.service;

import cn.daxpay.open.platform.common.mybatisplus.util.MpUtil;
import cn.daxpay.open.platform.core.exception.BizException;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import cn.daxpay.open.plugin.ai.dao.AiChatMessageManager;
import cn.daxpay.open.plugin.ai.dao.AiChatSessionManager;
import cn.daxpay.open.plugin.ai.entity.AiChatMessage;
import cn.daxpay.open.plugin.ai.entity.AiChatSession;
import cn.daxpay.open.plugin.ai.enums.AiChatMessageRoleEnum;
import cn.daxpay.open.plugin.ai.result.AiChatMessageResult;
import cn.daxpay.open.plugin.ai.result.AiChatSessionResult;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/// # AI 会话服务
///
/// 会话与消息的持久化(数据库为唯一事实源), 以及多轮上下文的窗口读取.
///
/// ## 上下文窗口
/// 每次对话最多携带最近 [#HISTORY_MESSAGE_LIMIT] 条历史消息(约 10 轮),
/// 与 Spring AI `MessageWindowChatMemory` 的 last-N 语义一致;
/// 不使用 `MessageChatMemoryAdvisor` 的原因:
/// - 审计/重新生成需要精确控制"何时落用户消息、何时落助手消息"
/// - 伪流式下同步执行模型调用, 手工装载历史更直观可测
@Slf4j
@Service
@RequiredArgsConstructor
public class AiChatSessionService {

    /// 多轮上下文窗口: 最多携带的历史消息条数(用户+助手)
    public static final int HISTORY_MESSAGE_LIMIT = 20;

    /// 会话标题最大长度(取首条用户消息摘要)
    private static final int TITLE_MAX_LENGTH = 30;

    private final AiChatSessionManager aiChatSessionManager;
    private final AiChatMessageManager aiChatMessageManager;

    /// 分页查询当前用户的会话(最新会话在前)
    public PageResult<AiChatSessionResult> page(PageParam pageParam, Long userId) {
        return MpUtil.toPageResult(aiChatSessionManager.page(pageParam, userId));
    }

    /// 查询会话内的全部消息(按对话时序正序)
    public List<AiChatMessageResult> messages(Long sessionId, Long userId) {
        getForUser(sessionId, userId);
        return aiChatMessageManager.listBySession(sessionId).stream()
                .map(AiChatMessage::toResult)
                .toList();
    }

    /// 重命名会话
    @Transactional(rollbackFor = Exception.class)
    public void rename(Long sessionId, String title, Long userId) {
        AiChatSession session = getForUser(sessionId, userId);
        session.setTitle(StrUtil.trim(title));
        aiChatSessionManager.updateById(session);
    }

    /// 删除会话(逻辑删除会话及其全部消息)
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long sessionId, Long userId) {
        getForUser(sessionId, userId);
        aiChatSessionManager.deleteById(sessionId);
        aiChatMessageManager.deleteByField(AiChatMessage::getSessionId, sessionId);
    }

    /// 解析本次对话所属会话
    ///
    /// - 未指定 sessionId: 创建新会话, 标题取首条用户消息摘要
    /// - 已指定: 校验归属, 不存在或非本人所有统一按不存在处理(不暴露他人会话是否存在)
    public AiChatSession resolve(Long sessionId, String message, Long userId) {
        if (Objects.isNull(sessionId)) {
            AiChatSession session = new AiChatSession()
                    .setUserId(userId)
                    .setTitle(buildTitle(message))
                    .setMessageCount(0)
                    .setLastMessageTime(OffsetDateTime.now(ZoneOffset.UTC));
            aiChatSessionManager.save(session);
            return session;
        }
        return getForUser(sessionId, userId);
    }

    /// 会话归属校验
    public AiChatSession getForUser(Long sessionId, Long userId) {
        return aiChatSessionManager.findById(sessionId)
                .filter(session -> Objects.equals(session.getUserId(), userId))
                // AI 会话不存在或无权访问
                .orElseThrow(() -> new BizException("error.system.ai.sessionNotFound"));
    }

    /// 追加一条消息并同步会话统计(消息数 +1, 刷新最后消息时间)
    @Transactional(rollbackFor = Exception.class)
    public void appendMessage(AiChatSession session, String role, String content, String reasoning, Long userId) {
        AiChatMessage message = new AiChatMessage()
                .setSessionId(session.getId())
                .setUserId(userId)
                .setRole(role)
                // 模型偶发返回 null 时落空串, 保证 NOT NULL 约束与前端渲染
                .setContent(StrUtil.nullToEmpty(content))
                // 思考过程仅助手消息可能有值, 空串归一为 null 便于前端判断
                .setReasoning(StrUtil.emptyToNull(reasoning));
        aiChatMessageManager.save(message);
        touchSession(session.getId(), 1);
    }

    /// 删除会话末尾的助手消息(重新生成前调用, 保证不会残留多条回答)
    @Transactional(rollbackFor = Exception.class)
    public void deleteTrailingAssistant(Long sessionId) {
        aiChatMessageManager.firstOpt(query -> query
                        .eq(AiChatMessage::getSessionId, sessionId)
                        .orderByDesc(AiChatMessage::getId))
                .filter(message -> AiChatMessageRoleEnum.ASSISTANT.getCode().equals(message.getRole()))
                .ifPresent(message -> {
                    aiChatMessageManager.deleteById(message.getId());
                    touchSession(sessionId, -1);
                });
    }

    /// 会话最后一条用户消息(重新生成的输入来源)
    public AiChatMessage findLastUserMessage(Long sessionId, Long userId) {
        return aiChatMessageManager.firstOpt(query -> query
                        .eq(AiChatMessage::getSessionId, sessionId)
                        .eq(AiChatMessage::getUserId, userId)
                        .eq(AiChatMessage::getRole, AiChatMessageRoleEnum.USER.getCode())
                        .orderByDesc(AiChatMessage::getId))
                // AI 会话暂无可重新生成的用户消息
                .orElseThrow(() -> new BizException("error.system.ai.noMessageToRegenerate"));
    }

    /// 读取会话最近的历史消息并转换为 Spring AI 消息(按对话时序正序)
    public List<Message> loadHistory(Long sessionId) {
        List<AiChatMessage> records = aiChatMessageManager.listRecent(sessionId, HISTORY_MESSAGE_LIMIT);
        // 查询按主键倒序取最近 N 条, 送入模型前翻转为正序
        Collections.reverse(records);
        return records.stream()
                .map(message -> {
                    if (AiChatMessageRoleEnum.USER.getCode().equals(message.getRole())) {
                        return (Message) new UserMessage(message.getContent());
                    }
                    return (Message) new AssistantMessage(message.getContent());
                })
                .toList();
    }

    /// 更新会话统计: 消息数增减与最后消息时间
    private void touchSession(Long sessionId, int delta) {
        aiChatSessionManager.lambdaUpdate()
                .eq(AiChatSession::getId, sessionId)
                .set(AiChatSession::getLastMessageTime, OffsetDateTime.now(ZoneOffset.UTC))
                // delta 为代码内常量, 无注入风险; 用库内自增避免并发覆盖计数
                .setSql("message_count = GREATEST(message_count + (" + delta + "), 0)")
                .update();
    }

    /// 会话标题取首条用户消息摘要(压缩空白, 最长 30 字)
    private String buildTitle(String message) {
        String normalized = StrUtil.trim(message).replaceAll("\\s+", " ");
        return StrUtil.sub(normalized, 0, TITLE_MAX_LENGTH);
    }
}
