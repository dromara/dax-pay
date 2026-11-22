package cn.daxpay.open.platform.notify.param.message;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/// 手工消息台账查询参数
///
/// senderClient 由端服务按登录态注入(运营端固定 admin), 不接受前端传值, 避免越端查看他人发送记录.
@Data
@Accessors(chain = true)
@Schema(title = "手工消息台账查询参数")
public class NotifyManualMessageQuery {

    @Schema(description = "发送端编码(admin运营, 后端注入)")
    private String senderClient;

    @Schema(description = "消息类型筛选(manual仅手工/system仅系统事件, 为空查全部)")
    private String bizType;

    @Schema(description = "撤回状态筛选(true已撤回/false未撤回, 为空查全部)")
    private Boolean revoked;

    @Schema(description = "发送人用户ID(可选, 为空查看全部发送人)")
    private Long senderId;

    @Schema(description = "标题关键字")
    private String keyword;
}
