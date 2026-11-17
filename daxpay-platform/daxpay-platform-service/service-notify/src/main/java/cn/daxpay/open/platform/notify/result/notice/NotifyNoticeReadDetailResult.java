package cn.daxpay.open.platform.notify.result.notice;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;

/// 公告已读回执明细
///
/// 一条记录对应受众集合内的一个用户: 有阅读记录时回填阅读时间与忽略标记, 无记录时 readTime 为空表示未读.
@Data
@Accessors(chain = true)
@Schema(title = "公告已读回执明细")
public class NotifyNoticeReadDetailResult {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户名称")
    private String userName;

    @Schema(description = "登录账号")
    private String account;

    @Schema(description = "端编码(admin/merchant)")
    private String clientCode;

    @Schema(description = "阅读时间(为空表示未读)")
    private OffsetDateTime readTime;

    @Schema(description = "是否忽略")
    private Boolean isIgnored;
}
