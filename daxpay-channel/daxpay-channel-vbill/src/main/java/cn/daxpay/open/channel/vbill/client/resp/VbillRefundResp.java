package cn.daxpay.open.channel.vbill.client.resp;

import lombok.Data;

import java.time.OffsetDateTime;

@Data
public class VbillRefundResp {

    /// 商户退款单号
    private String outRefundNo;

    /// 随行付网关退款单号(uuid)
    private String outRefundOrderNo;

    /// 随行付原始退款状态 tranSts，缺失时由退款查询确认
    private String refundStatus;

    /// 退款完成时间
    private OffsetDateTime finishTime;
}
