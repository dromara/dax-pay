package cn.daxpay.open.payment.trade.complaint.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;

/// # 投诉回调记录结果
///
@Data
@Accessors(chain = true)
@Schema(title = "投诉回调记录结果")
public class ComplaintNotifyRecordResult {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "回调通知号")
    private String notifyId;

    @Schema(description = "回调事件类型")
    private String eventType;

    @Schema(description = "回调动作类型")
    private String actionType;

    @Schema(description = "处理状态")
    private String status;

    @Schema(description = "同步任务号")
    private Long taskId;

    @Schema(description = "失败原因")
    private String errorMsg;

    @Schema(description = "接收时间")
    private OffsetDateTime createTime;
}
