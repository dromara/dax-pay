package cn.daxpay.open.plugin.ai.controller.admin;

import cn.daxpay.open.platform.capability.auth.util.SecurityUtil;
import cn.daxpay.open.platform.common.i18n.util.I18nUtil;
import cn.daxpay.open.platform.core.annotation.PermCode;
import cn.daxpay.open.platform.core.code.PermCodes;
import cn.daxpay.open.platform.core.exception.BizException;
import cn.daxpay.open.platform.core.rest.Res;
import cn.daxpay.open.platform.core.rest.result.Result;
import cn.daxpay.open.plugin.ai.param.AiChatParam;
import cn.daxpay.open.plugin.ai.service.AiChatService;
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

    /// 同步对话(基线, 工具调用链路全在请求线程上执行)
    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "AI 对话(同步)")
    @PostMapping("/chat")
    public Result<String> chat(@RequestBody @Validated AiChatParam param) {
        try {
            return Res.ok(aiChatService.chat(param.getMessage(), SecurityUtil.getUserId()));
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            log.error("AI 同步对话失败", e);
            // 通用: AI 模型调用失败, 请检查配置与网络
            throw new BizException("error.system.ai.callFailed");
        }
    }

    /// 流式对话(SSE), 每个事件为一段文本增量; 失败时下发 event:error 事件
    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "AI 对话(流式)")
    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> chatStream(@RequestBody @Validated AiChatParam param) {
        // 错误事件在异步线程下发, 语言需在请求线程上先取好
        Locale locale = LocaleContextHolder.getLocale();
        Long userId = SecurityUtil.getUserId();
        return aiChatService.chatStream(param.getMessage(), userId)
                .map(token -> ServerSentEvent.builder(token).build())
                .onErrorResume(e -> {
                    log.warn("AI 流式对话失败: {}", e.getMessage());
                    // BizException 的 message 是 i18n key, 其余异常统一归为调用失败
                    String key = e instanceof BizException biz ? biz.resolveMessageKey() : "error.system.ai.callFailed";
                    return Flux.just(ServerSentEvent.builder(I18nUtil.get(key, locale)).event("error").build());
                });
    }
}
