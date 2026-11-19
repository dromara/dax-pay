package cn.daxpay.open.platform.system.result.config.ai;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/// # AI 模型连通性检查结果
///
@Data
@Accessors(chain = true)
@Schema(title = "AI 模型连通性检查结果")
public class AiConfigCheckResult {

    /// 是否通过
    @Schema(description = "是否通过")
    private Boolean success;

    /// 耗时(毫秒)
    @Schema(description = "耗时(毫秒)")
    private Long latency;

    /// 结果说明
    @Schema(description = "结果说明")
    private String message;

    /// 模型回复摘要(仅成功时有值, 用于确认端点与模型真实可用)
    @Schema(description = "模型回复摘要(仅成功时有值)")
    private String reply;

    /// 成功结果
    public static AiConfigCheckResult ok(String message, Long latency) {
        return new AiConfigCheckResult().setSuccess(true).setMessage(message).setLatency(latency);
    }

    /// 失败结果
    public static AiConfigCheckResult fail(String message) {
        return new AiConfigCheckResult().setSuccess(false).setMessage(message);
    }

    /// 失败结果(带耗时)
    public static AiConfigCheckResult fail(String message, Long latency) {
        return new AiConfigCheckResult().setSuccess(false).setMessage(message).setLatency(latency);
    }
}
