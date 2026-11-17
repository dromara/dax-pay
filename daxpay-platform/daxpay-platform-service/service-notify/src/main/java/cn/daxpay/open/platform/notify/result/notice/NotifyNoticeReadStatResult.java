package cn.daxpay.open.platform.notify.result.notice;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/// 公告已读回执统计
///
/// 口径说明: 应读人数、已读人数、忽略人数三者取同一受众集合(按公告的 audience 实时解析),
/// 因此 已读 <= 应读 恒成立; 用户停用后, 其历史已读记录不再计入, 与"跟当前归属走"的可见性决策一致.
@Data
@Accessors(chain = true)
@Schema(title = "公告已读回执统计")
public class NotifyNoticeReadStatResult {

    @Schema(description = "应读人数(当前受众集合内的启用非超管用户数)")
    private Long expectCount;

    @Schema(description = "已读人数(不含忽略)")
    private Long readCount;

    @Schema(description = "忽略人数(用户主动隐藏, 视同已处理)")
    private Long ignoredCount;

    @Schema(description = "未读人数(应读 - 已读 - 忽略)")
    private Long unreadCount;
}
