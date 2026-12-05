package cn.daxpay.open.channel.douyin.client.resp;

import lombok.Data;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

/// # 抖音投诉条目响应
///
/// 与子应用 dax-pay-channel-one 的 `DouyinComplaintItemResp` 镜像, 经声明式 HTTP 客户端序列化传输, 字段对齐。
/// 状态/类型等通道差异已由子应用标准化: status 为统一三态(pending/processing/finished),
/// complaintType 已转中文, 抖音原始状态放 channelStatus。
@Data
@Accessors(chain = true)
public class DouyinComplaintItemResp {

    /// 抖音投诉工单ID
    private String channelComplaintId;

    /// 商户订单号(out_trade_no, 可空)
    private String outTradeNo;

    /// 抖音交易号(可空)
    private String outOrderNo;

    /// 投诉涉及金额(分, 可空)
    private Long amount;

    /// 投诉类型(子应用已转中文, 可空)
    private String complaintType;

    /// 投诉原因摘要(可空)
    private String complaintReason;

    /// 投诉内容全文(可空)
    private String complaintContent;

    /// 投诉人联系方式(可空)
    private String payerContact;

    /// 统一状态: pending/processing/finished
    private String status;

    /// 抖音原始状态(PENDING/PROCESSING/PROCESSED, 可空)
    private String channelStatus;

    /// 投诉发生时间(带时区偏移, 可空)
    private OffsetDateTime complaintTime;

    /// 用户投诉图片 media_id 列表(临时资源, 查看时经主应用代理拉取, 可空)
    private List<String> imageMediaIds = new ArrayList<>();

    /// 用户投诉附件 URL 列表(仅留档, 可空)
    private List<String> attachmentUrls = new ArrayList<>();

    /// 协商记录增量(可空)
    private List<NegoItem> negos = new ArrayList<>();

    /// 投诉协商记录项
    @Data
    @Accessors(chain = true)
    public static class NegoItem {

        /// 抖音协商记录ID(幂等键, 可空表示无渠道 ID)
        private String channelNegoId;

        /// 协商方向(见 ComplaintNegoDirectionEnum)
        private String direction;

        /// 留言内容(可空)
        private String content;

        /// 协商发生时间(带时区偏移, 可空)
        private OffsetDateTime negoTime;
    }
}
