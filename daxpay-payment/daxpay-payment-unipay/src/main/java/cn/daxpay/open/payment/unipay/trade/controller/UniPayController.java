package cn.daxpay.open.payment.unipay.trade.controller;

import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.common.util.DaxRes;
import cn.daxpay.open.payment.trade.runtime.service.close.PayCloseService;
import cn.daxpay.open.payment.trade.runtime.service.pay.gateway.GatewayPayAssistService;
import cn.daxpay.open.payment.trade.runtime.service.pay.normal.NormalPayService;
import cn.daxpay.open.payment.trade.runtime.service.sync.PaySyncService;
import cn.daxpay.open.payment.unipay.aop.PaymentVerify;
import cn.daxpay.open.payment.unipay.param.gateway.GatewayPrePayParam;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayCloseParam;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayQueryParam;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPaySyncParam;
import cn.daxpay.open.payment.unipay.result.gateway.GatewayPrePayResult;
import cn.daxpay.open.payment.unipay.result.trade.pay.NormalPayOrderResult;
import cn.daxpay.open.payment.unipay.result.trade.pay.NormalPayResult;
import cn.daxpay.open.payment.unipay.result.trade.pay.NormalPaySyncResult;
import cn.daxpay.open.payment.unipay.trade.service.NormalPayOrderQueryService;
import cn.daxpay.open.platform.core.annotation.IgnoreAuth;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/// # 统一支付接口(支付单域)
///
/// 一个业务对象(支付单)一组端点: 下单/预下单/查询/同步/关单。
/// 原分散端点统一收拢到本类: `/unipay/pay`(下单)、`/unipay/gateway/pre-pay`(预下单)、
/// `/unipay/query/pay-order` 与 `/unipay/gateway/query`(查询)、`/unipay/sync/order/pay`(同步)、
/// `/unipay/close`(关单), 旧路径不再保留。
@PaymentVerify
@IgnoreAuth
@Tag(name = "统一支付接口")
@RestController
@RequestMapping("/unipay/pay")
@RequiredArgsConstructor
public class UniPayController {

    private final NormalPayService normalPayService;
    private final GatewayPayAssistService gatewayPayAssistService;
    private final NormalPayOrderQueryService normalPayOrderQueryService;
    private final PaySyncService paySyncService;
    private final PayCloseService payCloseService;

    /// 直连下单(商户指定支付方式, 返回支付参数体)
    @Operation(summary = "支付接口")
    @PostMapping
    public DaxResult<NormalPayResult> pay(@RequestBody NormalPayParam payParam) {
        return DaxRes.ok(normalPayService.pay(payParam));
    }

    /// 网关预下单(用户在前端选择支付方式, 返回 H5/小程序落地页链接)
    @Operation(summary = "网关预下单接口")
    @PostMapping("/pre")
    public DaxResult<GatewayPrePayResult> prePay(@RequestBody GatewayPrePayParam param) {
        return DaxRes.ok(gatewayPayAssistService.prePay(param));
    }

    /// 支付单查询(普通单与网关单统一入口, `orderNo` 兼容资金交易号与容器单号)
    @Operation(summary = "支付订单查询接口")
    @PostMapping("/query")
    public DaxResult<NormalPayOrderResult> query(@RequestBody NormalPayQueryParam param) {
        return DaxRes.ok(normalPayOrderQueryService.queryPayOrder(param));
    }

    /// 支付单同步(向通道拉取最新状态并回写)
    @Operation(summary = "支付订单同步接口")
    @PostMapping("/sync")
    public DaxResult<NormalPaySyncResult> sync(@RequestBody NormalPaySyncParam param) {
        return DaxRes.ok(paySyncService.sync(param));
    }

    /// 关闭/撤销支付单
    @Operation(summary = "关闭和撤销接口")
    @PostMapping("/close")
    public DaxResult<Void> close(@RequestBody NormalPayCloseParam param) {
        payCloseService.close(param);
        return DaxRes.ok();
    }
}
