package cn.daxpay.open.platform.iam.controller.user;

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

/// # 用户校验控制器
///
/// 提供用户管理表单的账号唯一性校验接口; 需登录态访问(仅保留实际在用的终端维度校验)。
@Validated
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
        return Res.ok(userQueryService.existsAccountByClientCode(clientCode, account));
    }
}
