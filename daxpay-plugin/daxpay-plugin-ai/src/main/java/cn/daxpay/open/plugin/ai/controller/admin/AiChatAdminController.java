package cn.daxpay.open.plugin.ai.controller.admin;

import cn.daxpay.open.platform.capability.auth.util.SecurityUtil;
import cn.daxpay.open.platform.common.i18n.util.I18nUtil;
import cn.daxpay.open.platform.common.json.util.JacksonUtil;
import cn.daxpay.open.platform.core.annotation.PermCode;
import cn.daxpay.open.platform.core.code.PermCodes;
import cn.daxpay.open.platform.core.exception.BizException;
import cn.daxpay.open.platform.core.rest.Res;
import cn.daxpay.open.platform.core.rest.result.Result;
import cn.daxpay.open.plugin.ai.entity.AiChatMessage;
import cn.daxpay.open.plugin.ai.entity.AiChatSession;
import cn.daxpay.open.plugin.ai.param.AiChatParam;
import cn.daxpay.open.plugin.ai.param.AiChatRegenerateParam;
import cn.daxpay.open.plugin.ai.result.AiChatResult;
import cn.daxpay.open.plugin.ai.service.AiAuditService;
import cn.daxpay.open.plugin.ai.service.AiAvailabilityGuard;
import cn.daxpay.open.plugin.ai.service.AiChatService;
import cn.daxpay.open.plugin.ai.service.AiChatSessionService;
import cn.daxpay.open.plugin.ai.service.AiRateLimitService;
import cn.daxpay.open.plugin.ai.tool.AiToolCallCollector;
import cn.daxpay.open.plugin.ai.tool.AiToolEvent;
import cn.hutool.core.util.StrUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/// # AI 助手（运营端）
///
/// 同步与流式(SSE)两种对话形态, 支持多轮会话、重新生成与思考过程;
/// 模型与工具调用的权限沿用当前用户会话, 会话按用户隔离.
@Slf4j
@PermCode(menuCode = PermCodes.Plugin.Ai.MENU)
@Validated
@Tag(name = "AI 助手")
@RestController
@RequestMapping("/admin/ai")
@RequiredArgsConstructor
public class AiChatAdminController {

    private final AiChatService aiChatService;
    private final AiChatSessionService aiChatSessionService;
    private final AiAuditService aiAuditService;
    private final AiRateLimitService aiRateLimitService;
    private final AiAvailabilityGuard aiAvailabilityGuard;

    /// 当前开关与配置状态(前端据此决定入口显隐)
    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "AI 助手状态")
    @GetMapping("/status")
    public Result<AiAvailabilityGuard.AiStatus> status() {
        return Res.ok(aiAvailabilityGuard.status());
    }

    /// 同步对话(基线, 工具调用链路全在请求线程上执行)
    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "AI 对话(同步)")
    @PostMapping("/chat")
    public Result<AiChatResult> chat(@RequestBody @Validated AiChatParam param) {
        // 总开关关闭或配置不完整时整域不可用(含会话查询), 见 [AiAvailabilityGuard#check]
        aiAvailabilityGuard.check();
        Long userId = SecurityUtil.getUserId();
        // 频率限制: 超限抛业务异常, 由全局异常处理器翻译
        aiRateLimitService.check(userId);
        // 会话解析(自动创建/归属校验)在请求线程执行, 失败直接返回业务错误
        AiChatSession session = aiChatSessionService.resolve(param.getSessionId(), param.getMessage(), userId);
        // 审计上下文须在请求线程采集(用户/终端/IP/UA)
        AiAuditService.AiAuditContext audit = aiAuditService.capture(param.getMessage());
        // 工具执行收集器: 工具在模型调用过程中并发写入(摘要+事件), 审计时读取; 同步路径不注入事件监听器
        AiToolCallCollector toolCollector = new AiToolCallCollector();
        try {
            AiChatService.AiReply reply = aiChatService.chat(session, param.getMessage(), userId, toolCollector);
            aiAuditService.record(audit, false, true, null, reply.content().length(), length(reply.reasoning()), toolCollector.getSummaries());
            return Res.ok(new AiChatResult()
                    .setSessionId(session.getId())
                    .setContent(reply.content())
                    .setReasoning(reply.reasoning()));
        } catch (BizException e) {
            aiAuditService.record(audit, false, false, e.resolveMessageKey(), 0, 0, toolCollector.getSummaries());
            throw e;
        } catch (Exception e) {
            log.error("AI 同步对话失败", e);
            aiAuditService.record(audit, false, false, e.getMessage(), 0, 0, toolCollector.getSummaries());
            // 通用: AI 模型调用失败, 请检查配置与网络
            throw new BizException("error.system.ai.callFailed");
        }
    }

    /// 流式对话(SSE), 每个事件为一段文本增量; 失败时下发 event:error 事件
    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "AI 对话(流式)")
    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> chatStream(@RequestBody @Validated AiChatParam param) {
        Long userId = SecurityUtil.getUserId();
        // 频率限制: 与同步端点共用同一分钟窗计数
        aiRateLimitService.check(userId);
        // 错误事件与审计回调在异步线程执行, 语言与用户上下文需在请求线程先取好
        Locale locale = LocaleContextHolder.getLocale();
        // 总开关关闭或配置不完整时以 error 事件下发, 保持流式响应形态(前端无需回退同步接口)
        try {
            aiAvailabilityGuard.check();
        } catch (BizException e) {
            return Flux.just(ServerSentEvent.builder(I18nUtil.get(e.resolveMessageKey(), locale))
                    .event("error")
                    .build());
        }
        AiChatSession session = aiChatSessionService.resolve(param.getSessionId(), param.getMessage(), userId);
        AiAuditService.AiAuditContext audit = aiAuditService.capture(param.getMessage());
        // 工具收集器与流同生命周期: 执行事件由 service 订阅时注入监听器转发, 完成回调时读取摘要审计
        AiToolCallCollector toolCollector = new AiToolCallCollector();
        return streamWithMeta(session, aiChatService.chatStream(session, param.getMessage(), userId, toolCollector), audit, locale, toolCollector);
    }

    /// 重新生成(同步), 重跑当前会话最后一条用户消息
    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "AI 重新生成(同步)")
    @PostMapping("/chat/regenerate")
    public Result<AiChatResult> regenerate(@RequestBody @Validated AiChatRegenerateParam param) {
        aiAvailabilityGuard.check();
        Long userId = SecurityUtil.getUserId();
        aiRateLimitService.check(userId);
        AiChatSession session = aiChatSessionService.getForUser(param.getSessionId(), userId);
        // 审计口径与原始提问一致: 记录被重跑的用户消息摘要
        AiChatMessage lastUser = aiChatSessionService.findLastUserMessage(session.getId(), userId);
        AiAuditService.AiAuditContext audit = aiAuditService.capture(lastUser.getContent());
        AiToolCallCollector toolCollector = new AiToolCallCollector();
        try {
            AiChatService.AiReply reply = aiChatService.regenerate(session, userId, toolCollector);
            aiAuditService.record(audit, false, true, null, reply.content().length(), length(reply.reasoning()), toolCollector.getSummaries());
            return Res.ok(new AiChatResult()
                    .setSessionId(session.getId())
                    .setContent(reply.content())
                    .setReasoning(reply.reasoning()));
        } catch (BizException e) {
            aiAuditService.record(audit, false, false, e.resolveMessageKey(), 0, 0, toolCollector.getSummaries());
            throw e;
        } catch (Exception e) {
            log.error("AI 重新生成失败", e);
            aiAuditService.record(audit, false, false, e.getMessage(), 0, 0, toolCollector.getSummaries());
            throw new BizException("error.system.ai.callFailed");
        }
    }

    /// 重新生成(流式)
    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "AI 重新生成(流式)")
    @PostMapping(value = "/chat/regenerate/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> regenerateStream(@RequestBody @Validated AiChatRegenerateParam param) {
        Long userId = SecurityUtil.getUserId();
        aiRateLimitService.check(userId);
        Locale locale = LocaleContextHolder.getLocale();
        // 与对话流式端点同口径: 可用性不满足时以 error 事件下发
        try {
            aiAvailabilityGuard.check();
        } catch (BizException e) {
            return Flux.just(ServerSentEvent.builder(I18nUtil.get(e.resolveMessageKey(), locale))
                    .event("error")
                    .build());
        }
        AiChatSession session = aiChatSessionService.getForUser(param.getSessionId(), userId);
        AiChatMessage lastUser = aiChatSessionService.findLastUserMessage(session.getId(), userId);
        AiAuditService.AiAuditContext audit = aiAuditService.capture(lastUser.getContent());
        AiToolCallCollector toolCollector = new AiToolCallCollector();
        return streamWithMeta(session, aiChatService.regenerateStream(session, userId, toolCollector), audit, locale, toolCollector);
    }

    /// 组装 SSE 输出流: 首事件下发会话 id, 工具执行过程为 event:tool, 思考过程为 event:reasoning, 其后为文本增量
    private Flux<ServerSentEvent<String>> streamWithMeta(AiChatSession session,
                                                         Flux<AiChatService.AiStreamChunk> contentStream,
                                                         AiAuditService.AiAuditContext audit, Locale locale,
                                                         AiToolCallCollector toolCollector) {
        // 完成/错误终止点可能各触发一次, 原子标记保证只记一条审计
        AtomicBoolean audited = new AtomicBoolean(false);
        AtomicInteger responseLength = new AtomicInteger(0);
        AtomicInteger reasoningLength = new AtomicInteger(0);
        return Flux.concat(
                        Flux.just(metaEvent(session.getId())),
                        contentStream.map(chunk -> {
                            // 工具执行事件单独下发(start/end 成对), 前端用于展示工具执行过程
                            if (chunk.isToolEvent()) {
                                return toolEvent(chunk.toolEvent());
                            }
                            if (chunk.reasoning()) {
                                reasoningLength.addAndGet(chunk.content().length());
                                // 思考过程单独事件, 前端用折叠面板展示
                                return ServerSentEvent.builder(chunk.content()).event("reasoning").build();
                            }
                            responseLength.addAndGet(chunk.content().length());
                            return ServerSentEvent.builder(chunk.content()).build();
                        }))
                .doOnComplete(() -> {
                    if (audited.compareAndSet(false, true)) {
                        aiAuditService.record(audit, true, true, null,
                                responseLength.get(), reasoningLength.get(), toolCollector.getSummaries());
                    }
                })
                .onErrorResume(e -> {
                    log.warn("AI 流式对话失败: {}", e.getMessage());
                    if (audited.compareAndSet(false, true)) {
                        aiAuditService.record(audit, true, false, e.getMessage(),
                                responseLength.get(), reasoningLength.get(), toolCollector.getSummaries());
                    }
                    // BizException 的 message 是 i18n key, 其余异常统一归为调用失败
                    String key = e instanceof BizException biz ? biz.resolveMessageKey() : "error.system.ai.callFailed";
                    return Flux.just(ServerSentEvent.builder(I18nUtil.get(key, locale)).event("error").build());
                });
    }

    /// SSE 工具执行事件: data 为 [AiToolEvent] JSON
    private ServerSentEvent<String> toolEvent(AiToolEvent event) {
        return ServerSentEvent.builder(JacksonUtil.toJson(event))
                .event("tool")
                .build();
    }

    /// SSE 首事件: 下发会话 id(新会话也含), 前端据此接管多轮对话与刷新会话列表
    private ServerSentEvent<String> metaEvent(Long sessionId) {
        return ServerSentEvent.builder(JacksonUtil.toJson(Map.of("sessionId", sessionId)))
                .event("meta")
                .build();
    }

    /// 文本长度(空值按 0)
    private int length(String text) {
        return StrUtil.isBlank(text) ? 0 : text.length();
    }
}
