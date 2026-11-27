package cn.daxpay.open.payment.unipay.trade.controller;

import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.common.util.DaxRes;
import cn.daxpay.open.payment.unipay.aop.PaymentVerify;
import cn.daxpay.open.payment.unipay.param.trade.refund.RefundOrderQueryParam;
import cn.daxpay.open.payment.unipay.param.trade.refund.RefundParam;
import cn.daxpay.open.payment.unipay.param.trade.refund.RefundSyncParam;
import cn.daxpay.open.payment.unipay.result.trade.refund.RefundOrderResult;
import cn.daxpay.open.payment.unipay.result.trade.refund.RefundResult;
import cn.daxpay.open.payment.unipay.result.trade.refund.RefundSyncResult;
import cn.daxpay.open.payment.unipay.trade.service.RefundOrderQueryService;
import cn.daxpay.open.payment.unipay.trade.service.RefundOrderService;
import cn.daxpay.open.payment.unipay.trade.service.RefundOrderSyncService;
import cn.daxpay.open.platform.core.annotation.IgnoreAuth;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/// # 统一退款接口(退款单域)
///
/// 一个业务对象(退款单)一组端点: 发起/查询/同步。
/// 原 `/unipay/refund`、`/unipay/query/refund-order`、`/unipay/sync/order/refund` 统一收拢到本类, 旧路径不再保留。
@PaymentVerify
@IgnoreAuth
@Tag(name = "统一退款接口")
@RestController
@RequestMapping("/unipay/refund")
@RequiredArgsConstructor
public class UniRefundController {

    private final RefundOrderService refundOrderService;
    private final RefundOrderQueryService refundOrderQueryService;
    private final RefundOrderSyncService refundOrderSyncService;

    /// 发起退款
    @Operation(summary = "退款接口")
    @PostMapping
    public DaxResult<RefundResult> refund(@RequestBody RefundParam param) {
        return DaxRes.ok(refundOrderService.refund(param));
    }

    /// 退款单查询
    @Operation(summary = "退款订单查询接口")
    @PostMapping("/query")
    public DaxResult<RefundOrderResult> query(@RequestBody RefundOrderQueryParam param) {
        return DaxRes.ok(refundOrderQueryService.queryRefundOrder(param));
    }

    /// 退款单同步(向通道拉取最新状态并回写)
    @Operation(summary = "退款订单同步接口")
    @PostMapping("/sync")
    public DaxResult<RefundSyncResult> sync(@RequestBody RefundSyncParam param) {
        return DaxRes.ok(refundOrderSyncService.sync(param));
    }
}
