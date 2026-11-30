package cn.daxpay.open.payment.app.admin.controller.trade;

import cn.daxpay.open.payment.app.admin.service.trade.AppAdminAllocAutoTaskService;
import cn.daxpay.open.payment.trade.alloc.auto.param.AllocAutoTaskIdParam;
import cn.daxpay.open.payment.trade.alloc.auto.param.AllocAutoTaskQuery;
import cn.daxpay.open.payment.trade.alloc.auto.result.AllocAutoTaskResult;
import cn.daxpay.open.platform.core.annotation.PermCode;
import cn.daxpay.open.platform.core.code.PermCodes;
import cn.daxpay.open.platform.core.rest.Res;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import cn.daxpay.open.platform.core.rest.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/// # 自动分账任务(小程序管理端)
///
/// 小程序管理端自动分账任务镜像, 对应运营 Web 版
/// [cn.daxpay.open.payment.admin.controller.trade.alloc.AllocAutoTaskAdminController];
/// 业务编排委托 [AppAdminAllocAutoTaskService]（薄壳转发
/// [cn.daxpay.open.payment.trade.alloc.auto.service.AllocAutoTaskService]）。
/// 运营端不装载商户上下文, 商户号固定传 null(可跨商户查询), 授权沿用分账订单菜单码。
@PermCode(menuCode = PermCodes.Trade.Alloc.MENU)
@Validated
@Tag(name = "自动分账任务(小程序管理端)")
@RestController
@RequestMapping("/app-admin/alloc-auto-task")
@RequiredArgsConstructor
public class AppAdminAllocAutoTaskController {

    private final AppAdminAllocAutoTaskService allocAutoTaskService;

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "自动分账任务分页")
    @GetMapping("/page")
    public Result<PageResult<AllocAutoTaskResult>> page(PageParam pageParam, AllocAutoTaskQuery query) {
        return Res.ok(allocAutoTaskService.pageForAdmin(pageParam, query));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "重新执行自动分账任务(仅跳过/失败可重试)")
    @PostMapping("/retry")
    public Result<Void> retry(@Valid @RequestBody AllocAutoTaskIdParam param) {
        allocAutoTaskService.retry(param.getId(), null);
        return Res.ok();
    }
}
