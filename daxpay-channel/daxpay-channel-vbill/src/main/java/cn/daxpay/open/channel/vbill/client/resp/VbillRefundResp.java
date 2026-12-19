package cn.daxpay.open.channel.vbill.client.resp;

import lombok.Data;

import java.time.OffsetDateTime;

@Data
public class VbillRefundResp {

    /// 商户退款单号
    private String outRefundNo;

    /// 随行付网关退款单号(uuid)
    private String outRefundOrderNo;

    /// 随行付原始退款状态 tranSts，旧版子应用未返回时由退款查询确认
    private String refundStatus;

    /// 兼容旧版主应用，仅 REFUNDSUC 时为 true
    private Boolean complete;

    /// 退款完成时间
    private OffsetDateTime finishTime;
}
