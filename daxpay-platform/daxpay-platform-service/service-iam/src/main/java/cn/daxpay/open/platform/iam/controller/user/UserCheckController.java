package cn.daxpay.open.platform.iam.controller.user;

import cn.daxpay.open.platform.capability.auth.exception.NotLoginException;
import cn.daxpay.open.platform.capability.auth.exception.RouterCheckException;
import cn.daxpay.open.platform.capability.auth.util.SecurityUtil;
import cn.daxpay.open.platform.core.annotation.IgnoreAuth;
import cn.daxpay.open.platform.core.entity.UserDetail;
import cn.daxpay.open.platform.core.enums.client.ClientEnum;
import cn.daxpay.open.platform.core.rest.Res;
import cn.daxpay.open.platform.core.rest.result.Result;
import cn.daxpay.open.platform.iam.service.user.UserQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

/// # 用户校验控制器
///
/// 提供用户管理表单的账号唯一性校验接口; 仅要求登录态([IgnoreAuth] login = true), 不校验权限码,
/// 身份域限制在方法内完成(防跨域枚举账号)。
@Validated
@IgnoreAuth(login = true)
@Tag(name = "用户校验")
@RestController
@RequestMapping("/user/check")
@RequiredArgsConstructor
public class UserCheckController {

    private final UserQueryService userQueryService;

    @Operation(summary = "按终端校验账号是否被使用（终端维度唯一性）")
    @GetMapping("/exists-account-by-client")
    public Result<Boolean> existsAccountByClient(
        @NotBlank(message = "{validation.field.account.notBlank}") @Parameter(description = "账号") String account,
        @NotBlank(message = "{validation.field.clientCode.notBlank}") @Parameter(description = "身份域编码") String clientCode) {
        // 仅允许校验自身身份域; 运营端(admin 域)可跨域校验, 供运营建号时判重
        String ownClientCode = SecurityUtil.getCurrentUser()
                .map(UserDetail::getClientCode)
                .orElseThrow(NotLoginException::new);
        if (!Objects.equals(ownClientCode, clientCode)
                && !Objects.equals(ClientEnum.ADMIN.getCode(), ownClientCode)) {
            throw new RouterCheckException("error.iam.user.clientScopeForbidden");
        }
        return Res.ok(userQueryService.existsAccountByClientCode(clientCode, account));
    }
}
