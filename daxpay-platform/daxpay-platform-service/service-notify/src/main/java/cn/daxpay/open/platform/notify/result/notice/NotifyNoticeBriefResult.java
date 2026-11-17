package cn.daxpay.open.platform.notify.result.notice;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;

/// 通知项(铃铛列表, 公告与个人消息统一结构)
@Data
@Accessors(chain = true)
@Schema(title = "通知项")
public class NotifyNoticeBriefResult {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "通知类型(notice公告/message个人消息)")
    private String type;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "内容摘要")
    private String message;

    @Schema(description = "重要程度(公告专用)")
    private String severity;

    @Schema(description = "是否置顶(公告专用)")
    private Boolean isTop;

    @Schema(description = "是否已读")
    private Boolean isRead;

    @Schema(description = "正文HTML(公告专用, 服务端Markdown渲染结果, 供前端直接渲染)")
    private String htmlContent;

    @Schema(description = "跳转链接(个人消息专用)")
    private String link;

    @Schema(description = "创建时间")
    private OffsetDateTime createTime;

    @Schema(description = "业务事件码(个人消息专用, 如 mch.disabled)")
    private String bizType;

    @Schema(description = "业务单号(个人消息专用)")
    private String bizNo;

    @Schema(description = "业务主键ID(个人消息专用)")
    private Long bizId;

    @Schema(description = "消息级别(normal普通/important重要)")
    private String level;

    @Schema(description = "接收方端(个人消息专用)")
    private String clientCode;

    @Schema(description = "聚合计数(高频事件同一时间窗内的累计条数)")
    private Integer bizCount;
}
