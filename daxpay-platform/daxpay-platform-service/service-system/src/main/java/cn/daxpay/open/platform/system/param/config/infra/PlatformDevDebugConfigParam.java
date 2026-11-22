package cn.daxpay.open.platform.system.param.config.infra;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 开发调试配置参数
///
/// 配置完全由界面维护, 保存后以数据库为准; mock 地址留空时使用内置默认地址。
@Data
@Accessors(chain = true)
@Schema(title = "开发调试配置参数")
public class PlatformDevDebugConfigParam {

    /// 模拟授权开关
    @Schema(description = "模拟授权开关")
    private Boolean mockAuthSimEnabled;

    /// mock 子应用基础地址
    @Schema(description = "mock 子应用基础地址, 留空使用内置默认地址")
    private String mockChannelBaseUrl;
}
