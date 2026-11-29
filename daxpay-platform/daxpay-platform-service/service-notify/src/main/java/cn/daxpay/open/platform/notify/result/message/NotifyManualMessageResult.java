package cn.daxpay.open.platform.notify.result.message;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;

/// 站内消息台账行(按发送批次聚合)
///
/// 一次发送对 N 个收件人写 N 行, 本结果按批次号收敛为一行, 用于运营端"用户通知"列表:
/// 看到的是"发了什么、发给多少人、多少人读过", 而不是收件人明细.
/// 手工发送与系统事件消息共用本结构, 以 bizType 区分.
@Data
@Accessors(chain = true)
@Schema(title = "站内消息台账行")
public class NotifyManualMessageResult {

    @Schema(description = "批次号(一次发送共享)")
    private String bizNo;

    @Schema(description = "消息类型码(manual手工/系统事件的事件码)")
    private String bizType;

    @Schema(description = "消息类型名称(手工发送或事件中文名, 未知码回退原码)")
    private String bizTypeDesc;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "正文")
    private String content;

    @Schema(description = "跳转路径")
    private String link;

    @Schema(description = "消息级别(normal/important)")
    private String level;

    @Schema(description = "发送人用户ID")
    private Long senderId;

    @Schema(description = "发送人端编码(admin)")
    private String senderClient;

    @Schema(description = "发送人姓名(系统消息或用户已删除时为空)")
    private String senderName;

    @Schema(description = "是否已撤回(批次级标记)")
    private Boolean revoked;

    @Schema(description = "收件人数")
    private Long recipientCount;

    @Schema(description = "已读人数")
    private Long readCount;

    @Schema(description = "发送时间")
    private OffsetDateTime createTime;
}
