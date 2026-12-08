package cn.daxpay.open.platform.iam.controller.session;

import cn.daxpay.open.platform.core.annotation.OperateLog;
import cn.daxpay.open.platform.core.annotation.PermCode;
import cn.daxpay.open.platform.core.code.PermCodes;
import cn.daxpay.open.platform.core.enums.common.OperateLogType;
import cn.daxpay.open.platform.core.rest.Res;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.Result;
import cn.daxpay.open.platform.iam.param.session.LoginSecurityQuery;
import cn.daxpay.open.platform.iam.result.session.LoginSecurityPageResult;
import cn.daxpay.open.platform.iam.service.session.LoginSecurityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/// # 用户会话管理
///
/// 在线会话与登录安全合并台账: 以用户为维度展示在线状态与锁定/失败计数, 支持强制下线与解锁。
/// 真攻击场景的正确动作是封禁而非解锁, 解锁仅用于协助被误锁的合法用户提前恢复。
@PermCode(menuCode = PermCodes.Iam.LoginSecurity.MENU)
@Validated
@Tag(name = "用户会话管理")
@RestController
@RequestMapping("/login-security")
@RequiredArgsConstructor
public class LoginSecurityController {

    private final LoginSecurityService loginSecurityService;

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "用户会话分页")
    @GetMapping("/page")
    public Result<LoginSecurityPageResult> page(PageParam pageParam, LoginSecurityQuery query) {
        return Res.ok(loginSecurityService.page(pageParam, query));
    }

    @PermCode(code = PermCodes.Action.KICKOUT)
    @OperateLog(title = "强制用户下线", businessType = OperateLogType.FORCE, saveParam = true)
    @Operation(summary = "强制用户下线")
    @PostMapping("/kickout")
    public Result<Void> kickout(String sessionId) {
        loginSecurityService.kickout(sessionId);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.KICKOUT)
    @OperateLog(title = "批量强制用户下线", businessType = OperateLogType.FORCE, saveParam = true)
    @Operation(summary = "批量强制用户下线")
    @PostMapping("/kickout-batch")
    public Result<Void> kickoutBatch(@RequestBody @NotEmpty(message = "{validation.field.sessionIds.notEmpty}") List<String> sessionIds) {
        loginSecurityService.kickoutBatch(sessionIds);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.UNLOCK)
    @OperateLog(title = "解锁用户登录锁定", businessType = OperateLogType.UPDATE, saveParam = true)
    @Operation(summary = "解锁用户登录锁定")
    @PostMapping("/unlock")
    public Result<Void> unlock(Long userId) {
        loginSecurityService.unlock(userId);
        return Res.ok();
    }
}
