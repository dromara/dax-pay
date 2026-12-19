package cn.daxpay.open.platform.notify.param.notice;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/// 用户端通知查询(铃铛列表)
@Data
@Accessors(chain = true)
@Schema(title = "用户端通知查询")
public class NotifyUserNoticeQuery {

    @Schema(description = "通知类型(notice公告/message个人消息, 为空=全部)")
    private String type;

    @Schema(description = "公告或消息标题关键字")
    private String title;

    @Schema(description = "是否只看未读")
    private Boolean onlyUnread;

    @Schema(description = "业务事件码前缀(如 mch / trade, 为空不筛选)")
    private String bizTypePrefix;

    @Schema(description = "消息级别(normal/important, 为空不筛选)")
    private String level;
}
