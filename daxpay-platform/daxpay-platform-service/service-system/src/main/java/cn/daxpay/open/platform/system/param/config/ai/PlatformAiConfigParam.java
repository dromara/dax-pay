package cn.daxpay.open.platform.system.param.config.ai;

import cn.daxpay.open.platform.common.json.deserializer.CredentialKeepWhenBlankDeserializer;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.experimental.Accessors;
import tools.jackson.databind.annotation.JsonDeserialize;

/// # 平台AI模型配置参数
///
@Data
@Accessors(chain = true)
@Schema(title = "平台AI模型配置参数")
public class PlatformAiConfigParam {

    /// 是否启用 AI 助手(为空视为启用)
    @Schema(description = "是否启用 AI 助手")
    private Boolean enabled;

    /// 服务端点地址(OpenAI 兼容)
    @NotBlank(message = "{validation.field.aiBaseUrl.notBlank}")
    @Pattern(regexp = "^https?://.+$", message = "{validation.field.aiBaseUrl.pattern}")
    @Schema(description = "服务端点地址(OpenAI 兼容), 如 https://open.bigmodel.cn/api/paas/v4")
    private String baseUrl;

    /// API 密钥, 留空表示保持原值不变
    @JsonDeserialize(using = CredentialKeepWhenBlankDeserializer.class)
    @Schema(description = "API 密钥, 留空表示保持原值")
    private String apiKey;

    /// 模型名称
    @NotBlank(message = "{validation.field.aiModel.notBlank}")
    @Schema(description = "模型名称, 如 glm-4.7 / glm-5.3 / deepseek-flash")
    private String model;

    /// 采样温度(0~2), 为空按 0.7
    @DecimalMin(value = "0", message = "{validation.field.aiTemperature.range}")
    @DecimalMax(value = "2", message = "{validation.field.aiTemperature.range}")
    @Schema(description = "采样温度(0~2), 为空按 0.7")
    private Double temperature;

    /// 核采样 top_p(0~1), 为空不下发
    @DecimalMin(value = "0", message = "{validation.field.aiTopP.range}")
    @DecimalMax(value = "1", message = "{validation.field.aiTopP.range}")
    @Schema(description = "核采样 top_p(0~1), 为空不下发")
    private Double topP;

    /// 最大输出 token 数, 为空不下发
    @Min(value = 1, message = "{validation.field.aiMaxTokens.range}")
    @Max(value = 32768, message = "{validation.field.aiMaxTokens.range}")
    @Schema(description = "最大输出 token 数(1~32768), 为空不下发")
    private Integer maxTokens;

    /// 频率惩罚(-2~2), 为空不下发
    @DecimalMin(value = "-2", message = "{validation.field.aiFrequencyPenalty.range}")
    @DecimalMax(value = "2", message = "{validation.field.aiFrequencyPenalty.range}")
    @Schema(description = "频率惩罚(-2~2), 为空不下发")
    private Double frequencyPenalty;

    /// 存在惩罚(-2~2), 为空不下发
    @DecimalMin(value = "-2", message = "{validation.field.aiPresencePenalty.range}")
    @DecimalMax(value = "2", message = "{validation.field.aiPresencePenalty.range}")
    @Schema(description = "存在惩罚(-2~2), 为空不下发")
    private Double presencePenalty;

    /// 请求超时(毫秒), 为空按 60000
    @Min(value = 5000, message = "{validation.field.aiTimeoutMs.range}")
    @Max(value = 300000, message = "{validation.field.aiTimeoutMs.range}")
    @Schema(description = "请求超时(毫秒, 5000~300000), 为空按 60000")
    private Integer timeoutMs;

    /// 失败重试次数, 为空按 2
    @Min(value = 0, message = "{validation.field.aiMaxRetries.range}")
    @Max(value = 5, message = "{validation.field.aiMaxRetries.range}")
    @Schema(description = "失败重试次数(0~5), 为空按 2")
    private Integer maxRetries;

    /// 推理强度(仅 OpenAI 系推理模型有效), 为空不下发
    @Pattern(regexp = "^$|^(minimal|low|medium|high)$", message = "{validation.field.aiReasoningEffort.pattern}")
    @Schema(description = "推理强度: minimal/low/medium/high, 为空不下发")
    private String reasoningEffort;

    /// 供应商私有请求参数(JSON 对象文本)
    @Size(max = 2000, message = "{validation.field.aiExtraBody.size}")
    @Schema(description = "供应商私有请求参数(JSON 对象文本), 如 {\"thinking\":{\"type\":\"enabled\"}}")
    private String extraBody;

    /// 是否接收并展示思考过程
    @Schema(description = "是否接收并展示思考过程(需模型返回 reasoning_content)")
    private Boolean showReasoning;
}
