package cn.daxpay.open.platform.common.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.StandardEnvironment;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// # 生产部署模式启动期校验器测试
///
/// 覆盖 `allow-admin-in-prod` 单点放行语义: 为 true 时只跳过"超级管理员登录"一项,
/// 其余生产校验照常; 未配置/为 false 时维持原行为(超管开启即拒绝启动)。
/// 另覆盖三个通道子应用传输密钥的生产校验(N-45-②): dev 默认值/空值拒绝, 独立密钥放行。
class DeploymentModeEnforcerTest {

    private final DeploymentModeEnforcer enforcer = new DeploymentModeEnforcer();

    @Test
    @DisplayName("allow-admin-in-prod=true 时跳过超管校验, 其余合规配置正常通过")
    void shouldSkipAdminCheckWhenAllowed() {
        Map<String, Object> props = prodSafeProps();
        props.put("daxpay.platform.starter.auth.enable-admin", "true");
        props.put("daxpay.platform.starter.auth.allow-admin-in-prod", "true");

        assertDoesNotThrow(() -> enforcer.postProcessEnvironment(env(props), new SpringApplication()));
    }

    @Test
    @DisplayName("allow-admin-in-prod=true 时其余违规仍报错, 且失败信息不含超管违规项")
    void shouldStillFailOnOtherViolationsWhenAdminAllowed() {
        Map<String, Object> props = prodSafeProps();
        props.put("daxpay.platform.starter.auth.enable-admin", "true");
        props.put("daxpay.platform.starter.auth.allow-admin-in-prod", "true");
        props.put("daxpay.platform.common.exception.show-full-message", "true");

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> enforcer.postProcessEnvironment(env(props), new SpringApplication()));
        String message = ex.getMessage();
        assertTrue(message.contains("show-full-message"), "其余违规项必须仍被收集: " + message);
        assertFalse(message.contains("daxpay.platform.starter.auth.enable-admin = "),
                "超管一项应已放行, 不应出现在违规列表中: " + message);
        assertTrue(message.contains("allow-admin-in-prod=true"), "失败信息应注明超管已放行: " + message);
    }

    @Test
    @DisplayName("未配置 allow-admin-in-prod 时超管开启照旧拒绝启动")
    void shouldRejectAdminWhenNotAllowed() {
        Map<String, Object> props = prodSafeProps();
        props.put("daxpay.platform.starter.auth.enable-admin", "true");

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> enforcer.postProcessEnvironment(env(props), new SpringApplication()));
        assertTrue(ex.getMessage().contains("daxpay.platform.starter.auth.enable-admin = "),
                "超管违规项应出现在失败信息中: " + ex.getMessage());
    }

    @Test
    @DisplayName("allow-admin-in-prod=false 等价于未配置")
    void shouldRejectAdminWhenExplicitlyDisabled() {
        Map<String, Object> props = prodSafeProps();
        props.put("daxpay.platform.starter.auth.enable-admin", "true");
        props.put("daxpay.platform.starter.auth.allow-admin-in-prod", "false");

        assertThrows(IllegalStateException.class,
                () -> enforcer.postProcessEnvironment(env(props), new SpringApplication()));
    }

    @Test
    @DisplayName("PROD 使用仓库内 dev 默认传输密钥 → 拒绝启动")
    void shouldRejectDevTransportKeysInProd() {
        Map<String, Object> props = prodSafeProps();
        props.put("daxpay.channel.one.transport-encrypt.key", "0123456789abcdef0123456789abcdef");
        props.put("daxpay.channel.two.transport-encrypt.key", "fedcba9876543210fedcba9876543210");
        props.put("daxpay.channel.three.transport-encrypt.key", "fedcba9876543210fedcba9876543210");

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> enforcer.postProcessEnvironment(env(props), new SpringApplication()));
        String message = ex.getMessage();
        assertTrue(message.contains("dev 默认值"), "应提示沿用 dev 默认密钥: " + message);
        assertTrue(message.contains("daxpay.channel.one.transport-encrypt.key"), message);
        assertTrue(message.contains("daxpay.channel.two.transport-encrypt.key"), message);
        assertTrue(message.contains("daxpay.channel.three.transport-encrypt.key"), message);
    }

    @Test
    @DisplayName("PROD 传输密钥为空 → 拒绝启动")
    void shouldRejectBlankTransportKeyInProd() {
        Map<String, Object> props = prodSafeProps();
        props.put("daxpay.channel.two.transport-encrypt.key", " ");

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> enforcer.postProcessEnvironment(env(props), new SpringApplication()));
        String message = ex.getMessage();
        assertTrue(message.contains("daxpay.channel.two.transport-encrypt.key"), message);
        assertTrue(message.contains("未配置"), "应提示传输密钥未配置: " + message);
    }

    @Test
    @DisplayName("PROD 使用环境变量注入的独立传输密钥 → 校验通过")
    void shouldAcceptIndependentTransportKeysInProd() {
        Map<String, Object> props = prodSafeProps();
        props.put("daxpay.channel.one.transport-encrypt.key", "aaaabbbbccccddddeeeeffff00001111");
        props.put("daxpay.channel.two.transport-encrypt.key", "11110000ffffeeeeddddccccbbbbaaaa");
        props.put("daxpay.channel.three.transport-encrypt.key", "22220000ffffeeeeddddccccbbbbaaaa");

        assertDoesNotThrow(() -> enforcer.postProcessEnvironment(env(props), new SpringApplication()));
    }

    /// 一份 PROD 下除超管外全部合规的属性集合(逐项覆盖 9 项校验)
    private Map<String, Object> prodSafeProps() {
        Map<String, Object> props = new HashMap<>();
        props.put("daxpay.platform.deployment.mode", "PROD");
        // 超管开关: 本集合按「合规」口径置 false(需测放行语义的用例会显式覆盖为 true)
        props.put("daxpay.platform.starter.auth.enable-admin", "false");
        props.put("daxpay.platform.config.sandbox-enabled", "false");
        props.put("daxpay.platform.common.exception.show-full-message", "false");
        props.put("springdoc.api-docs.enabled", "false");
        props.put("springdoc.swagger-ui.enabled", "false");
        props.put("daxpay.platform.common.spring.cors.enable", "false");
        props.put("management.endpoints.web.exposure.include", "health,info,metrics");
        props.put("management.endpoint.health.show-details", "never");
        // 三个通道子应用的传输密钥: 独立密钥才允许在 PROD 启动
        props.put("daxpay.channel.one.transport-encrypt.key", "aaaabbbbccccddddeeeeffff00001111");
        props.put("daxpay.channel.two.transport-encrypt.key", "11110000ffffeeeeddddccccbbbbaaaa");
        props.put("daxpay.channel.three.transport-encrypt.key", "22220000ffffeeeeddddccccbbbbaaaa");
        return props;
    }

    private StandardEnvironment env(Map<String, Object> props) {
        StandardEnvironment environment = new StandardEnvironment();
        // addFirst 保证测试属性优先于系统环境变量(避免宿主环境的 SPRING_* 干扰)
        environment.getPropertySources().addFirst(new MapPropertySource("test", props));
        return environment;
    }
}
