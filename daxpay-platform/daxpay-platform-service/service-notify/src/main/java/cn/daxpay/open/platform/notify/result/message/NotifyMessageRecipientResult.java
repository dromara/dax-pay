package cn.daxpay.open.platform.notify.result.message;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;

/// 站内消息收件人明细行(按批次下钻)
///
/// 一条记录对应批次内的一个收件人: 姓名与账号经 iam_user_info 关联取回,
/// 收件人被删除时姓名/账号为空但行保留(消息行本身是台账事实, 分母口径不随用户删除变化).
@Data
@Accessors(chain = true)
@Schema(title = "站内消息收件人明细行")
public class NotifyMessageRecipientResult {

    @Schema(description = "收件用户ID")
    private Long userId;

    @Schema(description = "用户姓名(收件人被删除时为空)")
    private String userName;

    @Schema(description = "登录账号")
    private String username;

    @Schema(description = "接收方端编码(admin运营/merchant商户)")
    private String clientCode;

    @Schema(description = "是否已读")
    private Boolean isRead;

    @Schema(description = "阅读时间(未读为空)")
    private OffsetDateTime readTime;
}
