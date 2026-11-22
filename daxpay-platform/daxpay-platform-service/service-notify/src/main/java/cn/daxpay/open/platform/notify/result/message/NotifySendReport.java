package cn.daxpay.open.platform.notify.result.message;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/// 站内消息投递报告
///
/// 描述一次站内消息投递调用的实际投递结果:
/// 目标收件人数、实际投递行数与未全量投递的原因.
/// 事件通知可忽略报告(静默降级), 手工发送必须读报告给操作者明确反馈(如超上限截断).
///
/// 幂等去重不计入失败: 同一单据重复触发时已存在行会被跳过,
/// 此时 deliveredCount 小于 targetCount 属正常语义, failReason 保持为空.
@Data
@Accessors(chain = true)
@Schema(title = "站内消息投递报告")
public class NotifySendReport {

    @Schema(description = "目标收件人数(解析去重后, 含被上限截断的部分)")
    private int targetCount;

    @Schema(description = "实际投递行数(截断后落库的行数)")
    private int deliveredCount;

    @Schema(description = "未全量投递原因(超上限截断/解析渲染失败等; 全量投递或幂等去重时为空)")
    private String failReason;

    /// 未投递报告(收件人解析失败/无收件人等场景, 一行未写出)
    public static NotifySendReport ofSkipped(String failReason) {
        return new NotifySendReport().setFailReason(failReason);
    }
}
