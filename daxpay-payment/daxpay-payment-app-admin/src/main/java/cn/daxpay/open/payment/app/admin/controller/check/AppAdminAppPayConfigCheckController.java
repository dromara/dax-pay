package cn.daxpay.open.payment.app.admin.controller.check;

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

/// # 应用支付配置检查(运营移动端)
///
/// 对应 Web 运营端 [cn.daxpay.open.payment.admin.controller.check.AdminAppPayConfigCheckController]
/// (路径 `/admin/payment/app-config-check`), 镜像同一检查端点, 复用同一 [AppPayConfigCheckService]。
/// 按应用号返回支付路由/网关聚合支付配置/收银台支付项三块配置完整性, 供运营小程序端应用详情渲染配置进度卡;
/// 显式指定应用号(appId 必填), 不依赖商户上下文。
///
/// 不挂菜单权限码: 配置进度卡为应用详情直出内容, 登录即达;
/// 应用明细与配置修改仍由各业务管理页与权限码控制。
@Tag(name = "小程序管理端-应用支付配置检查")
@IgnoreAuth(login = true)
@Validated
@RestController
@RequestMapping("/app-admin/payment/app-config-check")
@RequiredArgsConstructor
public class AppAdminAppPayConfigCheckController {

    private final AppPayConfigCheckService appPayConfigCheckService;

    /// 按应用号检查支付配置完整性(路由/网关聚合/收银台)
    @Operation(summary = "应用支付配置检查(路由/网关聚合/收银台)")
    @GetMapping
    public Result<AppPayConfigCheckResult> check(
            @RequestParam @NotBlank(message = "{validation.field.appId.notBlank}") String appId) {
        return Res.ok(appPayConfigCheckService.check(appId));
    }
}
