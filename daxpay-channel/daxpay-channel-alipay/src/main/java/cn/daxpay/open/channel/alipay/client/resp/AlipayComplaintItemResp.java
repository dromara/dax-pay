package cn.daxpay.open.channel.alipay.client.resp;

import lombok.Data;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

/// # 支付宝投诉条目响应
///
/// 与子应用 dax-pay-channel-one 的 `AlipayComplaintItemResp` 镜像, 经声明式 HTTP 客户端序列化传输, 字段对齐。
@Data
public class AlipayComplaintItemResp {

    /// 渠道投诉工单ID(支付宝投诉主键 id)
    private String channelComplaintId;

    /// 投诉单号(task_id, 可空)
    private String taskId;

    /// 商户订单号(投诉关联交易的 out_no, 取首条, 可空)
    private String outTradeNo;

    /// 支付宝交易号(trade_no, 取首条, 可空)
    private String outOrderNo;

    /// 投诉涉及金额(分, 子应用已由元转分, 可空)
    private Long amount;

    /// 投诉类型(可空)
    private String complaintType;

    /// 投诉原因摘要(可空)
    private String complaintReason;

    /// 投诉内容全文(可空)
    private String complaintContent;

    /// 投诉人名称(可空)
    private String payerName;

    /// 投诉人联系方式(可空)
    private String payerContact;

    /// 统一状态(pending/processing/finished, 子应用已映射)
    private String status;

    /// 支付宝原始状态(可空)
    private String channelStatus;

    /// 支付宝原始状态描述(可空)
    private String channelStatusDesc;

    /// 投诉发生时间(带时区偏移, 可空)
    private OffsetDateTime complaintTime;

    /// 处理时限(gmt_overdue, 带时区偏移, 可空)
    private OffsetDateTime deadline;

    /// 完结时间(gmt_process, 带时区偏移, 可空)
    private OffsetDateTime finishTime;

    /// 商家侧处理图片 URL 列表(可空)
    private List<String> processImgUrls = new ArrayList<>();

    /// 商家最近处理留言(process_message, 可空)
    private String processMessage;

    /// 顾客升级/补充内容(upgrade_content, 可空)
    private String upgradeContent;

    /// 投诉详情链接(complain_url, 单笔查询返回, 可空)
    private String complainUrl;
}
