package cn.daxpay.open.platform.system.entity.config.platform.infra;

import lombok.Data;
import lombok.experimental.Accessors;

/// # 开发调试配置
///
/// 仅非生产环境可用的调试开关与模拟服务地址, 全局唯一, 通过
/// [cn.daxpay.open.platform.system.enums.PlatformConfigTypeEnum#DEV_DEBUG] 存储于系统配置表。
///
/// 配置完全由运营端「平台配置 → 开发调试」维护, 不读 yml:
/// 未保存过配置时使用本类的字段默认值, 保存后以数据库为准, 恢复默认值即删除配置行。
@Data
@Accessors(chain = true)
public class PlatformDevDebugConfig {

    /// mock 子应用默认地址(未配置时的内置默认值)
    public static final String DEFAULT_MOCK_CHANNEL_BASE_URL = "http://127.0.0.1:10400";

    /// 模拟授权开关: 开启后微信/支付宝 OAuth 授权链接指向 mock 子应用拟真授权页
    /// 默认开启(开箱即可用); 生产模式(PROD)运行时强制关闭
    private Boolean mockAuthSimEnabled = true;

    /// mock 子应用基础地址(需同时被后端与用户浏览器/手机访问)
    private String mockChannelBaseUrl = DEFAULT_MOCK_CHANNEL_BASE_URL;
}
