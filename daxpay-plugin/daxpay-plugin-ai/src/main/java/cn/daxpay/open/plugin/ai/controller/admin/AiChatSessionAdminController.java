package cn.daxpay.open.plugin.ai.controller.admin;

import cn.daxpay.open.platform.capability.auth.util.SecurityUtil;
import cn.daxpay.open.platform.core.annotation.PermCode;
import cn.daxpay.open.platform.core.code.PermCodes;
import cn.daxpay.open.platform.core.rest.Res;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import cn.daxpay.open.platform.core.rest.result.Result;
import cn.daxpay.open.plugin.ai.param.AiChatSessionDeleteParam;
import cn.daxpay.open.plugin.ai.param.AiChatSessionRenameParam;
import cn.daxpay.open.plugin.ai.result.AiChatMessageResult;
import cn.daxpay.open.plugin.ai.result.AiChatSessionResult;
import cn.daxpay.open.plugin.ai.service.AiAvailabilityGuard;
import cn.daxpay.open.plugin.ai.service.AiChatSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/// # AI 会话（运营端）
///
/// 当前登录用户的会话列表、消息明细与重命名/删除, 归属校验统一在 Service 层完成.
@PermCode(menuCode = PermCodes.Plugin.Ai.MENU)
@Validated
@Tag(name = "AI 会话")
@RestController
@RequestMapping("/admin/ai/session")
@RequiredArgsConstructor
public class AiChatSessionAdminController {

    private final AiChatSessionService aiChatSessionService;
    private final AiAvailabilityGuard aiAvailabilityGuard;

    /// 当前用户会话分页
    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "AI 会话分页")
    @GetMapping("/page")
    public Result<PageResult<AiChatSessionResult>> page(PageParam pageParam) {
        // 总开关关闭时整域不可用(含历史会话), 数据保留不删
        aiAvailabilityGuard.check();
        return Res.ok(aiChatSessionService.page(pageParam, SecurityUtil.getUserId()));
    }

    /// 会话消息明细(按对话时序正序)
    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "AI 会话消息明细")
    @GetMapping("/messages")
    public Result<List<AiChatMessageResult>> messages(@RequestParam Long sessionId) {
        aiAvailabilityGuard.check();
        return Res.ok(aiChatSessionService.messages(sessionId, SecurityUtil.getUserId()));
    }

    /// 重命名会话
    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "AI 会话重命名")
    @PostMapping("/rename")
    public Result<Void> rename(@RequestBody @Validated AiChatSessionRenameParam param) {
        aiAvailabilityGuard.check();
        aiChatSessionService.rename(param.getSessionId(), param.getTitle(), SecurityUtil.getUserId());
        return Res.ok();
    }

    /// 删除会话(逻辑删除会话及其全部消息)
    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "AI 会话删除")
    @PostMapping("/delete")
    public Result<Void> delete(@RequestBody @Validated AiChatSessionDeleteParam param) {
        aiAvailabilityGuard.check();
        aiChatSessionService.delete(param.getSessionId(), SecurityUtil.getUserId());
        return Res.ok();
    }
}
