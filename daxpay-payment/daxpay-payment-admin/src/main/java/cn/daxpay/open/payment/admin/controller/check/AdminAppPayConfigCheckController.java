package cn.daxpay.open.payment.admin.controller.check;

import cn.daxpay.open.payment.common.check.app.AppPayConfigCheckResult;
import cn.daxpay.open.payment.common.check.app.AppPayConfigCheckService;
import cn.daxpay.open.platform.core.annotation.IgnoreAuth;
import cn.daxpay.open.platform.core.rest.Res;
import cn.daxpay.open.platform.core.rest.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/// # 应用支付配置检查(运营端)
///
/// B1 场景: 按应用号返回支付路由/网关聚合支付配置/收银台支付项三块配置完整性,
/// 供运营端应用详情/工作台渲染配置进度卡。appId 由运营端显式指定(跨商户查看)。
/// 路径家族对齐本模块既有 `/admin/payment/*` 前缀。
/// 不挂菜单权限码: 与配置检查(运营端)一致, 任何已认证运营用户均可查看配置完成度。
@Tag(name = "应用支付配置检查(运营端)")
@IgnoreAuth(login = true)
@Validated
@RestController
@RequestMapping("/admin/payment/app-config-check")
@RequiredArgsConstructor
public class AdminAppPayConfigCheckController {

    private final AppPayConfigCheckService appPayConfigCheckService;

    /// 按应用号检查支付配置完整性(三块独立判定)
    @Operation(summary = "应用支付配置检查(路由/网关聚合/收银台)")
    @GetMapping
    public Result<AppPayConfigCheckResult> check(
            @RequestParam @NotBlank(message = "{validation.field.appId.notBlank}") String appId) {
        return Res.ok(appPayConfigCheckService.check(appId));
    }
}
