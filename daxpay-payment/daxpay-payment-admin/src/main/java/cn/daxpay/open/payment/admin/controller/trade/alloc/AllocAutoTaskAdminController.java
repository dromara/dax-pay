package cn.daxpay.open.payment.admin.controller.trade.alloc;

import cn.daxpay.open.payment.trade.alloc.auto.param.AllocAutoTaskIdParam;
import cn.daxpay.open.payment.trade.alloc.auto.param.AllocAutoTaskQuery;
import cn.daxpay.open.payment.trade.alloc.auto.result.AllocAutoTaskResult;
import cn.daxpay.open.payment.trade.alloc.auto.service.AllocAutoTaskService;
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

/// # 自动分账任务(管理)
///
/// 面向运营后台的任务台账与人工重新执行: 分页、重新执行。
/// 运营端不装载商户上下文, 可跨商户查询, 授权沿用分账订单菜单码。
@PermCode(menuCode = PermCodes.Trade.Alloc.MENU)
@Validated
@Tag(name = "自动分账任务(管理)")
@RestController
@RequestMapping("/admin/alloc-auto-task")
@RequiredArgsConstructor
public class AllocAutoTaskAdminController {

    private final AllocAutoTaskService allocAutoTaskService;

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
