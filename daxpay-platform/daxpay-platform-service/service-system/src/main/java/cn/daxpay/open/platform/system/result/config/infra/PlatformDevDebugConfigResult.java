package cn.daxpay.open.platform.system.result.config.infra;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 开发调试配置结果
///
/// 配置完全由界面维护; 未保存过配置时返回内置默认值。
/// 附带部署模式供前端做生产只读控制。
@Data
@Accessors(chain = true)
@Schema(title = "开发调试配置")
public class PlatformDevDebugConfigResult {

    /// 模拟授权开关(实际生效值)
    @Schema(description = "模拟授权开关(实际生效值, 生产模式恒为 false)")
    private Boolean mockAuthSimEnabled;

    /// mock 子应用基础地址(已去尾斜杠)
    @Schema(description = "mock 子应用基础地址")
    private String mockChannelBaseUrl;

    /// 部署模式
    @Schema(description = "部署模式: DEV / PROD")
    private String deploymentMode;
}
