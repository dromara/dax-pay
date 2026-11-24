package cn.daxpay.open.payment.trade.order.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;

/// # 支付订单摘要
///
/// 退款详情页回显原支付单的精简信息(不含资金/通道明细), 避免为跳转原单再拉一次完整详情。
@Data
@Accessors(chain = true)
@Schema(title = "支付订单摘要")
public class PayOrderBriefResult {

    /// 主键
    @Schema(description = "主键")
    private Long id;

    /// 订单类型(normal-普通支付 / gateway-网关支付)
    @Schema(description = "订单类型(normal/gateway)")
    private String orderType;

    /// 平台业务订单号
    @Schema(description = "平台业务订单号")
    private String orderNo;

    /// 商户业务订单号
    @Schema(description = "商户业务订单号")
    private String bizOrderNo;

    /// 订单标题
    @Schema(description = "订单标题")
    private String title;

    /// 订单金额(分)
    @Schema(description = "订单金额(分)")
    private Long amount;

    /// 订单状态
    @Schema(description = "订单状态")
    private String status;

    /// 支付成功时间
    @Schema(description = "支付成功时间")
    private OffsetDateTime payTime;

    /// 创建时间
    @Schema(description = "创建时间")
    private OffsetDateTime createTime;
}
