package cn.daxpay.open.payment.trade.complaint.bo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

/// # 投诉同步条目 BO
///
/// 通道策略 [cn.daxpay.open.payment.strategy.complaint.AbsComplaintStrategy#doSyncList]
/// 产出的标准化投诉单(通道差异已吸收), 由领域服务负责落库与订单反查。
@Data
@Accessors(chain = true)
public class ComplaintSyncBo {

    /// 渠道投诉工单ID
    private String channelComplaintId;

    /// 投诉平台类型(见 ComplaintPlatformEnum)
    private String platform;

    /// 商户侧交易号(平台上送通道的订单号, 可空)
    private String outTradeNo;

    /// 通道交易号(可空)
    private String outOrderNo;

    /// 投诉涉及金额(分, 可空)
    private Long amount;

    /// 投诉类型(通道原始类型/标签, 可空)
    private String complaintType;

    /// 投诉原因摘要(可空)
    private String complaintReason;

    /// 投诉内容全文(可空)
    private String complaintContent;

    /// 顾客升级/补充内容(可空)
    private String upgradeContent;

    /// 通道投诉详情链接(可空)
    private String complainUrl;

    /// 投诉人名称(可空)
    private String payerName;

    /// 投诉人联系方式(可空)
    private String payerContact;

    /// 统一状态(见 ComplaintStatusEnum)
    private String status;

    /// 通道原始状态(可空)
    private String channelStatus;

    /// 投诉发生时间(通道侧, 带时区偏移, 可空)
    private OffsetDateTime complaintTime;

    /// 通道处理时限(带时区偏移, 可空)
    private OffsetDateTime deadline;

    /// 完结时间(带时区偏移, 可空)
    private OffsetDateTime finishTime;

    /// 商家已回复次数
    private Integer replyCount;

    /// 用户投诉图片资源列表(微信临时URL/支付宝公网URL, 查看时经代理拉取)
    private List<String> imageUrls = new ArrayList<>();

    /// 协商记录(增量, 通道有独立协商历史接口时填充)
    private List<ComplaintNegoSyncBo> negos = new ArrayList<>();

    /// 通道原始报文(JSON 字符串, 可空)
    private String rawJson;
}
