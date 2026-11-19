package cn.daxpay.open.plugin.ai.controller.admin;

import cn.daxpay.open.platform.capability.auth.util.SecurityUtil;
import cn.daxpay.open.platform.common.i18n.util.I18nUtil;
import cn.daxpay.open.platform.core.annotation.PermCode;
import cn.daxpay.open.platform.core.code.PermCodes;
import cn.daxpay.open.platform.core.exception.BizException;
import cn.daxpay.open.platform.core.rest.Res;
import cn.daxpay.open.platform.core.rest.result.Result;
import cn.daxpay.open.plugin.ai.param.AiChatParam;
import cn.daxpay.open.plugin.ai.service.AiAuditService;
import cn.daxpay.open.plugin.ai.service.AiChatService;
import cn.daxpay.open.plugin.ai.service.AiRateLimitService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/// # AI 助手（运营端）
///
/// 同步与流式(SSE)两种对话形态, 模型与工具调用的权限沿用当前用户会话
@Slf4j
@PermCode(menuCode = PermCodes.Plugin.Ai.MENU)
@Validated
@Tag(name = "AI 助手")
@RestController
@RequestMapping("/admin/ai")
@RequiredArgsConstructor
public class AiChatAdminController {

    private final AiChatService aiChatService;
    private final AiAuditService aiAuditService;
    private final AiRateLimitService aiRateLimitService;

    /// 同步对话(基线, 工具调用链路全在请求线程上执行)
    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "AI 对话(同步)")
    @PostMapping("/chat")
    public Result<String> chat(@RequestBody @Validated AiChatParam param) {
        Long userId = SecurityUtil.getUserId();
        // 频率限制: 超限抛业务异常, 由全局异常处理器翻译
        aiRateLimitService.check(userId);
        // 审计上下文须在请求线程采集(用户/终端/IP/UA)
        AiAuditService.AiAuditContext audit = aiAuditService.capture(param.getMessage());
        try {
            String content = aiChatService.chat(param.getMessage(), userId);
            aiAuditService.record(audit, false, true, null, content.length());
            return Res.ok(content);
        } catch (BizException e) {
            aiAuditService.record(audit, false, false, e.resolveMessageKey(), 0);
            throw e;
        } catch (Exception e) {
            log.error("AI 同步对话失败", e);
            aiAuditService.record(audit, false, false, e.getMessage(), 0);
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
        AiAuditService.AiAuditContext audit = aiAuditService.capture(param.getMessage());
        // 完成/错误终止点可能各触发一次, 原子标记保证只记一条审计
        AtomicBoolean audited = new AtomicBoolean(false);
        AtomicInteger responseLength = new AtomicInteger(0);
        return aiChatService.chatStream(param.getMessage(), userId)
                .map(token -> {
                    responseLength.addAndGet(token.length());
                    return ServerSentEvent.builder(token).build();
                })
                .doOnComplete(() -> {
                    if (audited.compareAndSet(false, true)) {
                        aiAuditService.record(audit, true, true, null, responseLength.get());
                    }
                })
                .onErrorResume(e -> {
                    log.warn("AI 流式对话失败: {}", e.getMessage());
                    if (audited.compareAndSet(false, true)) {
                        aiAuditService.record(audit, true, false, e.getMessage(), responseLength.get());
                    }
                    // BizException 的 message 是 i18n key, 其余异常统一归为调用失败
                    String key = e instanceof BizException biz ? biz.resolveMessageKey() : "error.system.ai.callFailed";
                    return Flux.just(ServerSentEvent.builder(I18nUtil.get(key, locale)).event("error").build());
                });
    }
}
