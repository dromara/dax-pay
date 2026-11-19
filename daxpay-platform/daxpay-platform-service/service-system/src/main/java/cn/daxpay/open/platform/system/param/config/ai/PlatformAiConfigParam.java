package cn.daxpay.open.platform.system.param.config.ai;

import cn.daxpay.open.platform.common.json.deserializer.CredentialKeepWhenBlankDeserializer;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.experimental.Accessors;
import tools.jackson.databind.annotation.JsonDeserialize;

/// # 平台AI模型配置参数
///
@Data
@Accessors(chain = true)
@Schema(title = "平台AI模型配置参数")
public class PlatformAiConfigParam {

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
}
