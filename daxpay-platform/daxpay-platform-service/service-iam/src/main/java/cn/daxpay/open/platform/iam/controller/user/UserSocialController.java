package cn.daxpay.open.platform.iam.controller.user;

import java.util.List;

import cn.daxpay.open.platform.core.annotation.PermCode;
import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.code.PermCodes;
import cn.daxpay.open.platform.core.exception.BizException;
import cn.daxpay.open.platform.core.rest.Res;
import cn.daxpay.open.platform.core.rest.result.Result;
import cn.daxpay.open.platform.iam.dao.user.UserInfoManager;
import cn.daxpay.open.platform.iam.entity.user.UserInfo;
import cn.daxpay.open.platform.iam.result.social.SocialBindResult;
import cn.daxpay.open.platform.iam.service.social.IamUserSocialBindStore;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/// # 用户三方账号绑定管理(管理员)
///
/// 归属用户管理域, 与 [UserAdminController] 同包同 menuCode,
/// 直接注入 [IamUserSocialBindStore] 操作数据层, 与登录/绑定流程([SocialEndpoint])完全分离.
///
@PermCode(menuCode = PermCodes.Iam.User.MENU)
@Validated
@Tag(name = "用户三方账号绑定管理")
@RestController
@RequestMapping("/user/admin/social")
@RequiredArgsConstructor
public class UserSocialController {

    private final IamUserSocialBindStore socialBindStore;

    private final UserInfoManager userInfoManager;

    /// 查询指定用户的第三方账号绑定列表
    /// @param userId 目标用户ID
    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "查询指定用户的第三方账号绑定列表")
    @GetMapping("/bind-list")
    public Result<List<SocialBindResult>> bindList(@NotNull(message = "{validation.field.userId.notNull}") Long userId) {
        return Res.ok(socialBindStore.findBindsByUserId(userId));
    }

    /// 解除指定用户的第三方账号绑定
    /// @param userId 目标用户ID
    /// @param source 平台编码
    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "解除指定用户的第三方账号绑定")
    @PostMapping("/unbind")
    public Result<Void> unbind(@NotNull(message = "{validation.field.userId.notNull}") Long userId,
                               @NotBlank(message = "{validation.field.source.notBlank}") String source) {
        // 内置超管的三方登录绑定属安全凭证, 运营端不可代解绑(与邮箱/手机/2FA 同口径)
        userInfoManager.findById(userId)
                .filter(UserInfo::isAdministrator)
                .ifPresent(user -> {
                    // 权限: 内置超管不允许解绑三方账号
                    throw new BizException(CommonCode.FAIL_CODE, "error.iam.user.administratorUnbindSocialDenied");
                });
        socialBindStore.removeBind(userId, source);
        return Res.ok();
    }
}
