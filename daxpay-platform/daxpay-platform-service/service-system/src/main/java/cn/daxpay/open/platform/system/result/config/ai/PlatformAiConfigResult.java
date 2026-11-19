package cn.daxpay.open.platform.system.result.config.ai;

import cn.daxpay.open.platform.common.json.sensitive.SensitiveInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 平台AI模型配置结果
///
@Data
@Accessors(chain = true)
@Schema(title = "平台AI模型配置")
public class PlatformAiConfigResult {

    /// 是否启用 AI 助手
    @Schema(description = "是否启用 AI 助手")
    private Boolean enabled;

    /// 服务端点地址(OpenAI 兼容)
    @Schema(description = "服务端点地址(OpenAI 兼容)")
    private String baseUrl;

    /// API 密钥(脱敏展示)
    @SensitiveInfo(front = 6, end = 6)
    @Schema(description = "API 密钥(脱敏展示)")
    private String apiKey;

    /// 模型名称
    @Schema(description = "模型名称")
    private String model;

    /// 采样温度(0~2)
    @Schema(description = "采样温度(0~2)")
    private Double temperature;

    /// 核采样 top_p(0~1)
    @Schema(description = "核采样 top_p(0~1)")
    private Double topP;

    /// 最大输出 token 数
    @Schema(description = "最大输出 token 数")
    private Integer maxTokens;

    /// 频率惩罚(-2~2)
    @Schema(description = "频率惩罚(-2~2)")
    private Double frequencyPenalty;

    /// 存在惩罚(-2~2)
    @Schema(description = "存在惩罚(-2~2)")
    private Double presencePenalty;

    /// 请求超时(毫秒)
    @Schema(description = "请求超时(毫秒)")
    private Integer timeoutMs;

    /// 失败重试次数
    @Schema(description = "失败重试次数")
    private Integer maxRetries;

    /// 推理强度
    @Schema(description = "推理强度: minimal/low/medium/high")
    private String reasoningEffort;

    /// 供应商私有请求参数(JSON 对象文本)
    @Schema(description = "供应商私有请求参数(JSON 对象文本)")
    private String extraBody;

    /// 是否展示思考过程
    @Schema(description = "是否展示思考过程")
    private Boolean showReasoning;
}
