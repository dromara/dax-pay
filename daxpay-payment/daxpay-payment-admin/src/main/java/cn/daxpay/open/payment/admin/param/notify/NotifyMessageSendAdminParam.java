package cn.daxpay.open.payment.admin.param.notify;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/// 运营端手工发送站内消息参数
///
/// 只允许"按主体"与"按人"两种定向粒度: 群发(全部商户)不走消息扇出, 走公告受众,
/// 避免一次操作写出上千行并让后来注册的主体看不到历史.
/// 标题/正文/链接的长度与必填校验在服务层完成(文案归 error.notify.message.* 词条, 避免与全局 validation 同名字段文案串义).
@Data
@Accessors(chain = true)
@Schema(title = "运营端手工发送站内消息参数")
public class NotifyMessageSendAdminParam {

    @NotBlank(message = "{validation.field.targetType.notBlank}")
    @Schema(description = "收件人类型(MCH_ADMIN商户管理员/USER指定用户)")
    private String targetType;

    @Schema(description = "目标主体编号(商户号, 收件人类型为 MCH_ADMIN 时必填)")
    private String targetNo;

    @Schema(description = "指定收件人用户ID列表(收件人类型为 USER 时必填)")
    private List<Long> targetUserIds;

    @Schema(description = "标题(必填, 最长128)")
    private String title;

    @Schema(description = "正文(必填, 最长1000)")
    private String content;

    @Schema(description = "跳转路径(站内路由, 可为空, 最长255)")
    private String link;

    @Schema(description = "消息级别(normal普通/important重要, 为空按普通)")
    private String level;
}
