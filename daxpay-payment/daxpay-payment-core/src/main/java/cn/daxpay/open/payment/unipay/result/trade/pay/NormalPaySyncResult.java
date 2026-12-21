package cn.daxpay.open.payment.unipay.result.trade.pay;

import cn.daxpay.open.platform.core.enums.pay.pay.PayStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 支付同步结果
///
@Data
@Accessors(chain = true)
@Schema(title = "支付同步结果")
public class NormalPaySyncResult {

    /// 平台业务单号(容器 orderNo)
    @Schema(description = "平台订单号")
    private String orderNo;

    /// 资金交易号(tradeNo)
    @Schema(description = "资金交易号")
    private String tradeNo;

    /// 商户订单号
    @Schema(description = "商户订单号")
    private String bizOrderNo;

    /// 交易形态: normal-普通支付 / gateway-网关支付
    @Schema(description = "支付订单类型")
    private String tradeType;

    /// 同步后的支付订单状态(对外统一枚举, 值域 wait/progress/success/fail/close/cancel/timeout)
    /// @see PayStatusEnum
    @Schema(description = "同步状态")
    private String orderStatus;

    /// 资金态原始编码(PayFundStatusEnum: init/processing/success/fail/close/cancel),
    /// 排查用; 网关未支付时为空
    @Schema(description = "资金态原始编码")
    private String fundStatus;

    /// 是否触发了调整
    @Schema(description = "是否触发了调整")
    private boolean adjust;

}

