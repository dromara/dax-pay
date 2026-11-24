package cn.daxpay.open.payment.merchant.controller.trade;

import cn.daxpay.open.payment.merchant.service.trade.MchGatewayPayOrderService;
import cn.daxpay.open.payment.merchant.service.trade.detail.MchTradeDetailService;
import cn.daxpay.open.payment.trade.order.convert.export.GatewayOrderExportConvert;
import cn.daxpay.open.payment.trade.order.param.GatewayPayOrderQuery;
import cn.daxpay.open.payment.trade.order.result.GatewayPayOrderResult;
import cn.daxpay.open.payment.trade.order.result.PayOrderDetailResult;
import cn.daxpay.open.payment.trade.order.result.export.GatewayOrderExportResult;
import cn.daxpay.open.payment.unipay.result.trade.pay.NormalPaySyncResult;
import cn.daxpay.open.platform.common.excel.ExcelUtils;
import cn.daxpay.open.platform.core.annotation.OperateLog;
import cn.daxpay.open.platform.core.annotation.PermCode;
import cn.daxpay.open.platform.core.code.PermCodes;
import cn.daxpay.open.platform.core.enums.common.OperateLogType;
import cn.daxpay.open.platform.core.rest.Res;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import cn.daxpay.open.platform.core.rest.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/// # 网关支付业务单(商户端)
///
/// 业务编排委托 [MchGatewayPayOrderService]；强制当前商户过滤。
@PermCode(menuCode = PermCodes.Trade.GatewayOrder.MENU)
@Validated
@Tag(name = "网关支付业务单(商户端)")
@RestController
@RequestMapping("/mch/order/gateway-pay")
@RequiredArgsConstructor
public class MchGatewayPayOrderController {

    private final MchGatewayPayOrderService mchGatewayPayOrderService;
    private final MchTradeDetailService mchTradeDetailService;

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "网关支付业务单分页")
    @GetMapping("/page")
    public Result<PageResult<GatewayPayOrderResult>> page(PageParam pageParam, GatewayPayOrderQuery query) {
        return Res.ok(mchGatewayPayOrderService.page(pageParam, query));
    }

    /// 聚合详情: 主单 + 资金交易 + 退款/分账/流水/回调/通知/异常分节(分节按权限码过滤)
    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "网关支付订单聚合详情")
    @GetMapping("/detail")
    public Result<PayOrderDetailResult> detail(
            @NotNull(message = "{validation.field.id.notNull}") Long id) {
        return Res.ok(mchTradeDetailService.gatewayPayDetail(id));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "根据ID查询详情")
    @GetMapping("/get-by-id")
    public Result<GatewayPayOrderResult> findById(
            @NotNull(message = "{validation.field.id.notNull}") Long id) {
        return Res.ok(mchGatewayPayOrderService.findById(id));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "同步支付状态")
    @PostMapping("/sync")
    public Result<NormalPaySyncResult> sync(
            @NotNull(message = "{validation.field.id.notNull}") Long id) {
        return Res.ok(mchGatewayPayOrderService.sync(id));
    }

    @PermCode(code = PermCodes.Action.EXPORT)
    @Operation(summary = "导出网关支付业务单")
    @OperateLog(title = "导出网关支付业务单", businessType = OperateLogType.EXPORT, saveParam = false)
    @PostMapping("/export")
    public void export(HttpServletResponse response, GatewayPayOrderQuery query) {
        // 导出时间范围必填, 跨度上限 90 天
        ExcelUtils.validateExportTimeRange(query.getCreateTimeStart(), query.getCreateTimeEnd());
        ExcelUtils.exportPaged(GatewayOrderExportResult.class, "export.gateway_order.fileName", response,
                (pageNo, size) -> mchGatewayPayOrderService.page(new PageParam(pageNo, size), query),
                GatewayOrderExportConvert.CONVERT::toExportResultList);
    }
}
