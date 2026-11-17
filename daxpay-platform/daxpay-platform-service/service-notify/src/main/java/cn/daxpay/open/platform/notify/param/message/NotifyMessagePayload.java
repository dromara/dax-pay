package cn.daxpay.open.platform.notify.param.message;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/// 站内消息投递载荷(已渲染、已解析收件人端)
///
/// 由渲染服务根据 [NotifyMessageSendParam] 生成, 收件人 userId 列表由业务侧解析器单独给出.
@Data
@Accessors(chain = true)
@Schema(title = "站内消息投递载荷")
public class NotifyMessagePayload {

    @Schema(description = "事件码")
    private String bizType;

    @Schema(description = "业务单号")
    private String bizNo;

    @Schema(description = "业务主键ID")
    private Long bizId;

    @Schema(description = "标题(已渲染)")
    private String title;

    @Schema(description = "正文(已渲染)")
    private String content;

    @Schema(description = "跳转路径")
    private String link;

    @Schema(description = "消息级别(normal/important)")
    private String level;

    @Schema(description = "来源模块(payment/device/system)")
    private String source;

    @Schema(description = "接收方端(admin/merchant)")
    private String clientCode;

    @Schema(description = "归属商户号")
    private String mchNo;

    @Schema(description = "幂等键前缀(最终键为 前缀:收件人ID), 为空则不幂等")
    private String dedupBase;

    @Schema(description = "是否聚合事件(重复投递时累加 biz_count 而不新增行)")
    private boolean aggregate;

    @Schema(description = "发送人用户ID(为空表示系统自动事件)")
    private Long senderId;

    @Schema(description = "发送人端编码(admin运营; 为空表示系统自动)")
    private String senderClient;
}
