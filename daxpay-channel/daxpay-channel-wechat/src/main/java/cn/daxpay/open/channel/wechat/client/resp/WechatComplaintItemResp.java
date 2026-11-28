package cn.daxpay.open.channel.wechat.client.resp;

import lombok.Data;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

/// # 微信投诉条目响应
///
/// 与子应用 dax-pay-channel-one 的 `WechatComplaintItemResp` 镜像, 经声明式 HTTP 客户端序列化传输, 字段对齐。
@Data
public class WechatComplaintItemResp {

    /// 渠道投诉工单ID(complaint_id)
    private String channelComplaintId;

    /// 被诉商户号(complained_mchid)
    private String complainedMchid;

    /// 商户订单号(投诉关联交易的 out_trade_no, 取首条, 可空)
    private String outTradeNo;

    /// 微信支付订单号(transaction_id, 取首条, 可空)
    private String outOrderNo;

    /// 投诉涉及金额(分, 可空)
    private Long amount;

    /// 投诉类型(problem_type, 可空)
    private String complaintType;

    /// 投诉原因摘要(可空)
    private String complaintReason;

    /// 投诉内容全文(可空)
    private String complaintContent;

    /// 投诉人联系方式(payer_phone, 可空)
    private String payerContact;

    /// 统一状态(pending/processing/finished, 子应用已映射)
    private String status;

    /// 微信原始状态(complaint_state, 可空)
    private String channelStatus;

    /// 投诉发生时间(带时区偏移, 可空)
    private OffsetDateTime complaintTime;

    /// 用户投诉图片 URL 列表(临时资源, 可空)
    private List<String> imageUrls = new ArrayList<>();

    /// 协商历史增量(可空)
    private List<WechatComplaintNegoItemResp> negos = new ArrayList<>();
}
