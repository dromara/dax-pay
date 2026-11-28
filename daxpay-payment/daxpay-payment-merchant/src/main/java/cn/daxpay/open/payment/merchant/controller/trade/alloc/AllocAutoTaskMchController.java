package cn.daxpay.open.payment.merchant.controller.trade.alloc;

import cn.daxpay.open.payment.common.context.PaymentContext;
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

/// # 自动分账任务(商户端)
///
/// 面向商户的任务台账与人工重新执行: 分页、重新执行。
/// 商户号一律取登录上下文并显式传给服务层(参数不参与, 防越权), 授权沿用分账订单菜单码。
@PermCode(menuCode = PermCodes.Trade.Alloc.MENU)
@Validated
@Tag(name = "自动分账任务(商户端)")
@RestController
@RequestMapping("/mch/alloc-auto-task")
@RequiredArgsConstructor
public class AllocAutoTaskMchController {

    private final AllocAutoTaskService allocAutoTaskService;
    private final PaymentContext paymentContext;

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "自动分账任务分页(当前商户)")
    @GetMapping("/page")
    public Result<PageResult<AllocAutoTaskResult>> page(PageParam pageParam, AllocAutoTaskQuery query) {
        return Res.ok(allocAutoTaskService.pageForMerchant(pageParam, paymentContext.getMchNo(), query));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "重新执行自动分账任务(仅跳过/失败可重试)")
    @PostMapping("/retry")
    public Result<Void> retry(@Valid @RequestBody AllocAutoTaskIdParam param) {
        allocAutoTaskService.retry(param.getId(), paymentContext.getMchNo());
        return Res.ok();
    }
}
