package cn.daxpay.open.channel.jeepay.client.resp;

import lombok.Data;

/// # Jeepay通道退款响应(主应用侧)
///
/// Jeepay 退款为异步受理模式, 仅明确退款成功并返回退款单号时 `complete` 为 true。
@Data
public class JeepayRefundResp {

    /// 商户退款单号(透传 JeepayRefundReq.outRefundNo)
    private String outRefundNo;

    /// Jeepay退款单号(refundOrderId)
    private String tradeNo;

    /// 是否已终态成功(需返回退款单号且 state=2)
    private Boolean complete;
}
