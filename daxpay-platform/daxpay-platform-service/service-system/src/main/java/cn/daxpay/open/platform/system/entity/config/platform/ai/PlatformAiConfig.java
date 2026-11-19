package cn.daxpay.open.platform.system.entity.config.platform.ai;

import lombok.Data;
import lombok.experimental.Accessors;

/// # 平台AI模型配置
///
/// 大模型接入参数, 经加密配置服务整体加密存储(含 API Key)
@Data
@Accessors(chain = true)
public class PlatformAiConfig {

    /// 是否启用 AI 助手(总开关, 为空视为启用以兼容存量配置)
    private Boolean enabled;

    /// 服务端点地址(OpenAI 兼容), 如智谱 https://open.bigmodel.cn/api/paas/v4
    private String baseUrl;

    /// API 密钥
    private String apiKey;

    /// 模型名称, 如 glm-4.7 / glm-5.3 / deepseek-flash
    private String model;

    /// 采样温度(0~2), 为空按 0.7
    private Double temperature;

    /// 核采样 top_p(0~1), 为空不下发
    private Double topP;

    /// 最大输出 token 数, 为空不下发(由模型默认)
    private Integer maxTokens;

    /// 频率惩罚(-2~2), 为空不下发
    private Double frequencyPenalty;

    /// 存在惩罚(-2~2), 为空不下发
    private Double presencePenalty;

    /// 请求超时(毫秒), 为空按 60000
    private Integer timeoutMs;

    /// 失败重试次数, 为空按 2
    private Integer maxRetries;

    /// 推理强度 minimal/low/medium/high, 为空不下发(仅 OpenAI 系推理模型有效)
    private String reasoningEffort;

    /// 供应商私有请求参数(JSON 对象文本), 如智谱 {"thinking":{"type":"enabled"}}
    private String extraBody;

    /// 是否接收并展示思考过程(需模型返回 reasoning_content)
    private Boolean showReasoning;
}
