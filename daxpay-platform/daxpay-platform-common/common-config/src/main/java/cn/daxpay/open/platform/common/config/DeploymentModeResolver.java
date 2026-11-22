package cn.daxpay.open.platform.common.config;

import cn.daxpay.open.platform.common.config.properties.DeploymentProperties;
import org.springframework.core.env.Environment;

/// # 部署模式解析工具
///
/// 与 [DeploymentModeEnforcer] 的推断口径完全一致:
/// 显式配置 `daxpay.platform.deployment.mode` 优先, 未配置时 `spring.profiles.active` 含 `prod` 即
/// [DeploymentProperties.Mode#PROD], 否则 [DeploymentProperties.Mode#DEV]。
///
/// 供运行期需要区分开发/生产模式的业务使用(如开发调试配置仅非生产可改、模拟授权生产强制关闭),
/// 避免同一推断规则在各业务服务里重复实现。
public final class DeploymentModeResolver {

    /// 部署模式配置键
    public static final String MODE_PROPERTY = "daxpay.platform.deployment.mode";

    private DeploymentModeResolver() {
    }

    /// 解析当前部署模式
    ///
    /// @param environment Spring 环境
    /// @return 显式配置优先, 否则按 active profile 推断
    public static DeploymentProperties.Mode resolve(Environment environment) {
        String explicit = environment.getProperty(MODE_PROPERTY);
        if (explicit != null && !explicit.isBlank()) {
            return "PROD".equalsIgnoreCase(explicit.trim())
                    ? DeploymentProperties.Mode.PROD
                    : DeploymentProperties.Mode.DEV;
        }
        for (String profile : environment.getActiveProfiles()) {
            if ("prod".equalsIgnoreCase(profile)) {
                return DeploymentProperties.Mode.PROD;
            }
        }
        return DeploymentProperties.Mode.DEV;
    }

    /// 是否生产部署模式
    ///
    /// @param environment Spring 环境
    /// @return 生产模式返回 true
    public static boolean isProdMode(Environment environment) {
        return resolve(environment) == DeploymentProperties.Mode.PROD;
    }
}
