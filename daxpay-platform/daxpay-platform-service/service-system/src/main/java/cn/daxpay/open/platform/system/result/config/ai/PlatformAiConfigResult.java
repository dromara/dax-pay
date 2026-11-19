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
}
