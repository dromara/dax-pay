package cn.daxpay.open.payment.unipay.trade.controller;

import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.common.util.DaxRes;
import cn.daxpay.open.payment.unipay.aop.PaymentVerify;
import cn.daxpay.open.payment.unipay.param.trade.alloc.AllocOrderQueryParam;
import cn.daxpay.open.payment.unipay.result.trade.alloc.AllocOrderResult;
import cn.daxpay.open.payment.unipay.trade.service.AllocOrderQueryService;
import cn.daxpay.open.platform.core.annotation.IgnoreAuth;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/// # 统一查询接口(分账单域)
///
/// 分账路径暂不重排, 待分账重做: 本类只保留分账单查询 `/unipay/query/alloc-order`;
/// 支付/退款/转账查询已按对象拆分到 [UniPayController] / [UniRefundController] / [UniTransferController]。
@PaymentVerify
@IgnoreAuth
@Tag(name = "统一查询接口")
@RestController
@RequestMapping("/unipay/query")
@RequiredArgsConstructor
public class UniQueryController {

    private final AllocOrderQueryService allocOrderQueryService;

    @Operation(summary = "分账订单查询接口")
    @PostMapping("/alloc-order")
    public DaxResult<AllocOrderResult> queryAllocOrder(@RequestBody AllocOrderQueryParam param){
        return DaxRes.ok(allocOrderQueryService.queryAllocOrder(param));
    }

}
