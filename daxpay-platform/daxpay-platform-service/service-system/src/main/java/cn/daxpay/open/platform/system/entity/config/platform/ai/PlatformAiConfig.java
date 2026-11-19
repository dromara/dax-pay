package cn.daxpay.open.platform.system.entity.config.platform.ai;

import lombok.Data;
import lombok.experimental.Accessors;

/// # 平台AI模型配置
///
/// 大模型接入参数, 经加密配置服务整体加密存储(含 API Key)
@Data
@Accessors(chain = true)
public class PlatformAiConfig {

    /// 服务端点地址(OpenAI 兼容), 如智谱 https://open.bigmodel.cn/api/paas/v4
    private String baseUrl;

    /// API 密钥
    private String apiKey;

    /// 模型名称, 如 glm-4.7 / glm-5.3 / deepseek-flash
    private String model;

    /// 采样温度(0~2), 为空按 0.7
    private Double temperature;
}
