package cn.daxpay.open.payment.unipay.trade.controller;

import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.common.util.DaxRes;
import cn.daxpay.open.payment.unipay.aop.PaymentVerify;
import cn.daxpay.open.payment.unipay.param.trade.alloc.AllocSyncParam;
import cn.daxpay.open.payment.unipay.result.trade.alloc.AllocSyncResult;
import cn.daxpay.open.payment.unipay.trade.service.AllocOrderSyncService;
import cn.daxpay.open.platform.core.annotation.IgnoreAuth;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/// # 统一同步接口(分账单域)
///
/// 分账路径暂不重排, 待分账重做: 本类只保留分账单同步 `/unipay/sync/order/alloc`;
/// 支付/退款/转账同步已按对象拆分到 [UniPayController] / [UniRefundController] / [UniTransferController]。
@PaymentVerify
@IgnoreAuth
@Tag(name = "统一同步接口")
@RestController
@RequestMapping("/unipay/sync/order")
@RequiredArgsConstructor
public class UniSyncController {

    private final AllocOrderSyncService allocOrderSyncService;

    @Operation(summary = "分账订单同步接口")
    @PostMapping("/alloc")
    public DaxResult<AllocSyncResult> alloc(@RequestBody AllocSyncParam param){
        return DaxRes.ok(allocOrderSyncService.sync(param));
    }

}
