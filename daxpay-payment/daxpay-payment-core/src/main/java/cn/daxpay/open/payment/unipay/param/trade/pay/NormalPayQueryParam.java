package cn.daxpay.open.payment.unipay.param.trade.pay;

import cn.daxpay.open.payment.unipay.param.MerchantPaymentCommonParam;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

/// # 支付单查询参数
///
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(title = "支付单查询参数")
public class NormalPayQueryParam extends MerchantPaymentCommonParam {

    /// 支付订单号、商户订单号、通道订单号至少要传输一个, 定位优先级 orderNo > bizOrderNo > outOrderNo。
    /// orderNo 依次匹配**资金交易号(tradeNo) → 普通支付容器单号 → 网关支付容器单号**,
    /// 因此既接受资金交易号, 也接受下单响应中的容器单号(两者同名不同义, 由服务端统一解析)。
    @Schema(description = "订单号(资金交易号tradeNo 或 容器订单号)")
    @Size(max = 100, message = "{validation.field.orderNo.size}")
    private String orderNo;

    /// 商户订单号(orderNo 为空时按 商户号+商户订单号 定位)
    @Schema(description = "商户订单号")
    @Size(max = 100, message = "{validation.field.bizOrderNo.size}")
    private String bizOrderNo;

    /// 支付订单号/商户订单号/通道订单号至少要传输一个，支付订单号 > 商户订单号 > 通道订单号
    @Schema(description = "通道订单号(三方返回)")
    @Size(max = 150, message = "{validation.field.outOrderNo.size}")
    private String outOrderNo;
}
