package cn.daxpay.open.plugin.ai.service;

import cn.daxpay.open.platform.system.entity.config.platform.ai.PlatformAiConfig;
import cn.daxpay.open.platform.system.service.config.ai.PlatformAiConfigService;
import cn.daxpay.open.plugin.ai.entity.AiChatMessage;
import cn.daxpay.open.plugin.ai.entity.AiChatSession;
import cn.daxpay.open.plugin.ai.enums.AiChatMessageRoleEnum;
import cn.daxpay.open.plugin.ai.tool.AiToolCallCollector;
import cn.daxpay.open.plugin.ai.tool.AiToolCallRecorder;
import cn.daxpay.open.plugin.ai.tool.AiToolEvent;
import cn.daxpay.open.plugin.ai.tool.AiToolGroup;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

/// # AI 对话服务
///
/// 编排模型调用、工具调用与会话持久化:
/// - 每轮对话先落用户消息, 模型成功返回后落助手消息(失败时保留用户消息, 便于继续追问)
/// - 多轮上下文取最近 N 条历史消息, 见 [AiChatSessionService#loadHistory]
/// - 工具为全平台只读查询, 由实现 [AiToolGroup] 的工具组自动聚合注册(新增工具组零改动)
/// - 工具执行摘要经 toolCollector 收集, 随对话审计落库(见 [AiAuditService#record])
/// - 开启"展示思考过程"时, 从响应元数据提取 reasoning_content 并随回答返回/落库
@Slf4j
@Service
@RequiredArgsConstructor
public class AiChatService {

    /// 伪流式切片长度(按 Unicode 码点计数)
    private static final int STREAM_CHUNK_SIZE = 4;

    /// 伪流式切片间隔(毫秒)
    private static final long STREAM_CHUNK_DELAY_MILLIS = 15;

    /// 思考过程在响应元数据中的键(Spring AI OpenAiChatModel 统一写入该键)
    private static final String REASONING_CONTENT_KEY = "reasoningContent";

    /// 系统提示词
    ///
    /// 不手写工具清单: Spring AI 会把 tools schema 自动下发给模型, 手写清单会随工具增减漂移。
    private static final String SYSTEM_PROMPT = """
            你是 DaxPay 支付平台的运营助理, 服务对象是平台运营人员。
            ## 能力
            你可以调用下列支付平台查询工具, 工具能力以工具说明为准(涵盖交易/退款/分账/转账/商户资料/审计日志查询与交易统计, 全部只读)。
            ## 规则
            1. 涉及具体数据时必须先调用工具, 禁止编造; 工具返回"未找到"时如实告知用户
            2. 回答简洁, 使用 Markdown 格式, 金额单位转换为元并保留两位小数
            3. 用户问题与支付业务无关时, 礼貌说明你只能协助支付平台相关问题
            4. 工具调用失败时说明原因, 不要假装成功
            5. 结合上下文理解用户追问(如"那笔退款呢"), 必要时明确复述你理解的对象
            6. 分页类工具只返回前 10 条: 回答时必须明示总数, 超过 10 条时说明"仅展示前 10 条"
            ## 诊断剧本(多工具串联排查)
            - 排查失败交易: 先用交易号调 queryPayTrade 查交易; 若失败/异常, 再用返回的商户号调 queryUnipayApiLog(成功=false)找当期失败请求, 综合给出结论
            - 排查"商户说没收到通知": 先用交易号查交易确认支付状态, 再按平台订单号或业务单号调 queryNoticeByBizNo 查通知任务与投递记录, 综合给出结论
            - 评估通道表现: 用 providerSuccess 查成功率排行 + providerDist 查交易分布, 对成功率异常偏低的通道给出关注提示
            ## 页面跳转动作
            回答中涉及以下对象且工具已确认存在时, 在对应信息块之后追加动作标记(独占一行, 只含标记本身):
            - 支付交易: [action:trade:交易号]
            - 支付订单: [action:order:订单号]
            - 退款单: [action:refund:退款号]
            - 商户: [action:merchant:商户号]
            - 应用: [action:app:应用ID]
            规则: 未查到数据不加标记; 一次回答最多 3 个; 不要编造标记格式
            """;

    private final AiModelFactory aiModelFactory;
    private final List<AiToolGroup> toolGroups;
    private final AiChatSessionService aiChatSessionService;
    private final PlatformAiConfigService platformAiConfigService;

    /// 同步对话(含工具调用与多轮上下文)
    ///
    /// @param session      会话(新会话已在 [AiChatSessionService#resolve] 落库)
    /// @param message      用户消息
    /// @param userId       当前用户 id, 通过 [Map] 形式的 ToolContext 传给工具(不经过模型)
    /// @param toolCollector 工具执行收集器(由调用方创建并传入, 审计与执行事件用; 可空)
    /// @return 回答正文与思考过程
    public AiReply chat(AiChatSession session, String message, Long userId, AiToolCallCollector toolCollector) {
        // 历史必须在落本次用户消息之前读取, 否则本次消息会重复进入上下文
        List<Message> history = aiChatSessionService.loadHistory(session.getId());
        aiChatSessionService.appendMessage(session, AiChatMessageRoleEnum.USER.getCode(), message, null, userId);
        AiReply reply = call(history, message, userId, toolCollector);
        aiChatSessionService.appendMessage(session, AiChatMessageRoleEnum.ASSISTANT.getCode(),
                reply.content(), reply.reasoning(), userId);
        return reply;
    }

    /// 重新生成当前会话的最后一条回答
    ///
    /// 删除末尾助手消息后, 以最后一条用户消息重跑模型(历史窗口不变, 不重复落用户消息).
    public AiReply regenerate(AiChatSession session, Long userId, AiToolCallCollector toolCollector) {
        aiChatSessionService.deleteTrailingAssistant(session.getId());
        AiChatMessage lastUser = aiChatSessionService.findLastUserMessage(session.getId(), userId);
        // 删除末尾助手消息后, 历史窗口的最后一条即为待重跑的用户消息
        List<Message> history = aiChatSessionService.loadHistory(session.getId());
        AiReply reply = call(history, null, userId, toolCollector);
        aiChatSessionService.appendMessage(session, AiChatMessageRoleEnum.ASSISTANT.getCode(),
                reply.content(), reply.reasoning(), userId);
        log.debug("AI 重新生成完成: sessionId={}, userMessageId={}", session.getId(), lastUser.getId());
        return reply;
    }

    /// 流式对话(返回文本增量与工具执行事件)
    ///
    /// 2026-11-19: Spring AI 2.0.2 的 [OpenAiChatModel$ChunkMerger] 要求每个流式 tool_call 分片
    /// 都自带非空 id 与 function.name, 而 OpenAI 兼容端点(如智谱 GLM)按 OpenAI 协议只在首片下发
    /// id/name、后续分片仅带 arguments 增量, 合并时抛 "Tool call id is missing"(GitHub issue #4794),
    /// 导致"流式 + 工具调用"组合不可用.
    /// 因此此处降级为"同步执行 + 切片下行": 对前端仍是同一套 SSE 事件流, 工具调用稳定;
    /// 待 Spring AI 修复该问题后, 将本方法恢复为 `.stream().content()` 即可(其余代码不变).
    ///
    /// 2026-11-20: 在伪流式之上叠加工具执行事件流(见 [#toolAwareStream]), 前端经 SSE `event:tool`
    /// 实时展示工具执行过程; 模型调用移到 boundedElastic 线程, 不再阻塞订阅线程.
    public Flux<AiStreamChunk> chatStream(AiChatSession session, String message, Long userId,
                                          AiToolCallCollector toolCollector) {
        return toolAwareStream(toolCollector, () -> chat(session, message, userId, toolCollector));
    }

    /// 重新生成的流式形态(同 [#chatStream] 的伪流式与工具事件说明)
    public Flux<AiStreamChunk> regenerateStream(AiChatSession session, Long userId,
                                                AiToolCallCollector toolCollector) {
        return toolAwareStream(toolCollector, () -> regenerate(session, userId, toolCollector));
    }

    /// 工具事件流与正文流的合并形态
    ///
    /// 时序天然正确: 工具事件只在模型调用执行期间发出(经 collector 监听器转 sink),
    /// 正文分片在调用完成后才产生, merge 输出先工具事件后正文;
    /// unicast + onBackpressureBuffer 保证订阅前的发射先缓冲不丢失.
    private Flux<AiStreamChunk> toolAwareStream(AiToolCallCollector toolCollector, Supplier<AiReply> chatCall) {
        return Flux.defer(() -> {
            AiToolCallCollector collector = Objects.isNull(toolCollector)
                    ? new AiToolCallCollector() : toolCollector;
            Sinks.Many<AiStreamChunk> toolSink = Sinks.many().unicast().onBackpressureBuffer();
            // 工具执行事件(start/end)转 tool 类型分片发 sink
            collector.setEventListener(event -> toolSink.tryEmitNext(AiStreamChunk.ofToolEvent(event)));
            // 模型调用(含工具执行与消息落库)移到 boundedElastic, 不阻塞订阅线程
            Mono<AiReply> chatMono = Mono.fromCallable(chatCall::get)
                    .subscribeOn(Schedulers.boundedElastic())
                    // 模型调用终止(成功/失败)后关闭工具事件流, 使 merge 整体完结
                    .doFinally(signal -> toolSink.tryEmitComplete());
            return toolSink.asFlux()
                    .mergeWith(chatMono.flatMapMany(reply -> Flux.fromIterable(splitForStream(reply))
                            .delayElements(Duration.ofMillis(STREAM_CHUNK_DELAY_MILLIS))));
        });
    }

    /// 调用模型(历史消息 + 本轮用户消息), 同时按配置提取思考过程
    ///
    /// @param history       历史消息(可为空)
    /// @param message       本轮用户消息(重新生成时传 null, 用户消息已在历史窗口末尾)
    /// @param toolCollector 工具执行收集器(可空, 空时降级为本地收集不外发事件)
    private AiReply call(List<Message> history, String message, Long userId, AiToolCallCollector toolCollector) {
        ChatClient chatClient = aiModelFactory.getChatClient();
        // collector 传入工具线程记录执行摘要与执行事件; 空值兜底为本地实例, 保证 Map.of 无 null value
        AiToolCallCollector collector = Objects.isNull(toolCollector)
                ? new AiToolCallCollector() : toolCollector;
        var spec = chatClient.prompt()
                .system(SYSTEM_PROMPT)
                // 工具方法声明了 ToolContext 参数, 必须显式传入, 否则工具执行时报 "ToolContext is required"
                .toolContext(Map.of("userId", userId, AiToolCallRecorder.COLLECTOR_KEY, collector))
                // 工具组聚合注册: 所有实现 AiToolGroup 的 @Component 自动进入工具列表
                .tools(toolGroups.toArray());
        if (!history.isEmpty()) {
            spec.messages(history);
        }
        if (StrUtil.isNotBlank(message)) {
            spec.user(message);
        }
        ChatResponse response = spec.call().chatResponse();
        if (response == null || response.getResult() == null) {
            return new AiReply("", null);
        }
        Generation generation = response.getResult();
        AssistantMessage output = generation.getOutput();
        String content = StrUtil.nullToEmpty(output.getText());
        String reasoning = this.extractReasoning(output);
        return new AiReply(content, reasoning);
    }

    /// 提取思考过程(仅在配置开启展示时; 未开启不接收也不落库)
    ///
    /// Spring AI 2.0.2 的 OpenAiChatModel 会把兼容端点返回的 reasoning_content
    /// 写入 AssistantMessage 元数据的 reasoningContent 键; OpenAI o 系列不返回原始思考文本.
    private String extractReasoning(AssistantMessage output) {
        PlatformAiConfig config = platformAiConfigService.getAiConfig();
        if (!Boolean.TRUE.equals(config.getShowReasoning())) {
            return null;
        }
        Object value = output.getMetadata().get(REASONING_CONTENT_KEY);
        if (value instanceof String text && StrUtil.isNotBlank(text)) {
            return text;
        }
        return null;
    }

    /// 按 Unicode 码点切片, 避免把代理对(emoji 等)截断成半个字符;
    /// 思考过程作为首个整体分片下发, 正文按固定长度切片
    private List<AiStreamChunk> splitForStream(AiReply reply) {
        List<AiStreamChunk> chunks = new ArrayList<>();
        if (StrUtil.isNotBlank(reply.reasoning())) {
            chunks.add(new AiStreamChunk(true, reply.reasoning()));
        }
        String content = reply.content();
        StringBuilder current = new StringBuilder();
        int count = 0;
        for (int i = 0; i < content.length(); ) {
            int codePoint = content.codePointAt(i);
            current.appendCodePoint(codePoint);
            i += Character.charCount(codePoint);
            if (++count >= STREAM_CHUNK_SIZE) {
                chunks.add(new AiStreamChunk(false, current.toString()));
                current.setLength(0);
                count = 0;
            }
        }
        if (!current.isEmpty()) {
            chunks.add(new AiStreamChunk(false, current.toString()));
        }
        return chunks;
    }

    /// 一轮对话的模型返回
    ///
    /// @param content   回答正文
    /// @param reasoning 思考过程(未开启展示或模型未返回时为空)
    public record AiReply(String content, String reasoning) {
    }

    /// 流式分片
    ///
    /// @param reasoning true-思考过程分片 / false-正文或工具事件分片
    /// @param content   分片文本(工具事件分片为 null)
    /// @param toolEvent 工具执行事件(仅工具事件分片非空; controller 转 SSE `event:tool`)
    public record AiStreamChunk(boolean reasoning, String content, AiToolEvent toolEvent) {

        /// 文本分片(思考过程/正文)兼容构造
        public AiStreamChunk(boolean reasoning, String content) {
            this(reasoning, content, null);
        }

        /// 工具执行事件分片工厂
        public static AiStreamChunk ofToolEvent(AiToolEvent event) {
            return new AiStreamChunk(false, null, event);
        }

        /// 是否工具执行事件分片
        public boolean isToolEvent() {
            return toolEvent != null;
        }
    }
}
