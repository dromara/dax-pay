package cn.daxpay.open.payment.merchant.controller.dashboard;

import cn.daxpay.open.platform.core.annotation.IgnoreAuth;
import cn.daxpay.open.platform.core.rest.Res;
import cn.daxpay.open.platform.core.rest.result.Result;
import cn.daxpay.open.payment.merchant.result.dashboard.MchDashboardMerchantCountResult;
import cn.daxpay.open.payment.merchant.service.dashboard.MchDashboardMerchantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/// # 功能导航计数(商户端)
///
/// 商户端 Web「功能导航」页分组卡片的数字角标取数端点, 单端点一次返回页面需要的全部计数;
/// 数据强制按当前登录商户隔离(商户号取自登录上下文, 无请求参数)。
///
/// 不挂菜单权限码: 功能导航为登录即达的页面, 任何已认证用户均可查看(与 [MchDashboardDeviceController] 同策略);
/// 卡片对应的数据明细仍由各业务管理页与权限码控制, 本端点只返回聚合计数与通道商户配置摘要。
@Tag(name = "功能导航计数(商户端)")
@IgnoreAuth(login = true)
@Validated
@RestController
@RequestMapping("/mch/dashboard/merchant")
@RequiredArgsConstructor
public class MchDashboardMerchantController {

    private final MchDashboardMerchantService mchDashboardMerchantService;

    @Operation(summary = "功能导航计数(商户资料/支付应用/收银与设备)")
    @GetMapping("/counts")
    public Result<MchDashboardMerchantCountResult> counts() {
        return Res.ok(mchDashboardMerchantService.counts());
    }
}
