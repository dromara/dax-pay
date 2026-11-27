package cn.daxpay.open.payment.unipay.trade.controller;

import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.common.util.DaxRes;
import cn.daxpay.open.payment.unipay.aop.PaymentVerify;
import cn.daxpay.open.payment.unipay.param.trade.transfer.TransferOrderQueryParam;
import cn.daxpay.open.payment.unipay.param.trade.transfer.TransferParam;
import cn.daxpay.open.payment.unipay.param.trade.transfer.TransferSyncParam;
import cn.daxpay.open.payment.unipay.result.trade.transfer.TransferCreateResult;
import cn.daxpay.open.payment.unipay.result.trade.transfer.TransferOrderResult;
import cn.daxpay.open.payment.unipay.result.trade.transfer.TransferSyncResult;
import cn.daxpay.open.payment.unipay.trade.service.TransferOrderQueryService;
import cn.daxpay.open.payment.unipay.trade.service.TransferOrderService;
import cn.daxpay.open.payment.unipay.trade.service.TransferOrderSyncService;
import cn.daxpay.open.platform.core.annotation.IgnoreAuth;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/// # 统一转账接口(转账单域)
///
/// 一个业务对象(转账单)一组端点: 发起/查询/同步。
/// 原 `/unipay/transfer`、`/unipay/query/transfer-order`、`/unipay/sync/order/transfer` 统一收拢到本类, 旧路径不再保留。
@PaymentVerify
@IgnoreAuth
@Tag(name = "统一转账接口")
@RestController
@RequestMapping("/unipay/transfer")
@RequiredArgsConstructor
public class UniTransferController {

    private final TransferOrderService transferOrderService;
    private final TransferOrderQueryService transferOrderQueryService;
    private final TransferOrderSyncService transferOrderSyncService;

    /// 发起转账
    @Operation(summary = "转账接口")
    @PostMapping
    public DaxResult<TransferCreateResult> transfer(@RequestBody TransferParam param){
        return DaxRes.ok(transferOrderService.create(param));
    }

    /// 转账单查询
    @Operation(summary = "转账订单查询接口")
    @PostMapping("/query")
    public DaxResult<TransferOrderResult> queryTransferOrder(@RequestBody TransferOrderQueryParam param){
        return DaxRes.ok(transferOrderQueryService.query(param));
    }

    /// 转账单同步(向通道拉取最新状态并回写)
    @Operation(summary = "转账订单同步接口")
    @PostMapping("/sync")
    public DaxResult<TransferSyncResult> syncTransferOrder(@RequestBody TransferSyncParam param){
        return DaxRes.ok(transferOrderSyncService.sync(param));
    }

}
