package cn.daxpay.open.platform.notify.result.message;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;

/// 手工消息台账行(按发送批次聚合)
///
/// 一次发送对 N 个收件人写 N 行, 本结果按批次号收敛为一行, 用于运营端"已发消息"列表:
/// 看到的是"发了什么、发给多少人、多少人读过", 而不是收件人明细.
@Data
@Accessors(chain = true)
@Schema(title = "手工消息台账行")
public class NotifyManualMessageResult {

    @Schema(description = "批次号(一次发送共享)")
    private String bizNo;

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

    @Schema(description = "收件人数")
    private Long recipientCount;

    @Schema(description = "已读人数")
    private Long readCount;

    @Schema(description = "发送时间")
    private OffsetDateTime createTime;
}
