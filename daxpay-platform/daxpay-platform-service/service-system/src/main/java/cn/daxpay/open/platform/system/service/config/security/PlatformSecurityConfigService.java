package cn.daxpay.open.platform.system.service.config.security;

import cn.daxpay.open.platform.common.json.util.JacksonUtil;
import cn.daxpay.open.platform.system.convert.config.security.PlatformSecurityConfigConvert;
import cn.daxpay.open.platform.system.entity.config.platform.security.*;
import cn.daxpay.open.platform.system.enums.PayRiskOpenIdLevelEnum;
import cn.daxpay.open.platform.system.enums.PlatformConfigTypeEnum;
import cn.daxpay.open.platform.system.param.config.security.*;
import cn.daxpay.open.platform.system.result.config.security.*;
import cn.daxpay.open.platform.system.service.config.SystemPlatformConfigService;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/// # 平台安全配置服务
///
/// 统一管理密码策略、登录安全、会话管理、双因素认证、API安全等安全类配置。
/// API安全配置在支付切面高频读取，使用多级缓存（[system:api-security-config]），
/// 缓存 JSON 字符串避免 L2 Redis 反序列化为 LinkedHashMap 的类型问题。
///
/// ## 开放接口防重放默认值（2026-11-26）
///
/// 新装实例默认开启（Nonce 一次性消费 + 请求时间窗口双向校验, Nonce 有效期 600 秒）：
/// 开放接口是资金操作入口, 开箱即应有防重放。存量库不因代码默认值改变而生效——配置早已被
/// [SystemPlatformConfigService#getOrCreateConfig] 按旧默认值落成
/// `nonceVerifyEnabled=false` / `reqTimeoutEnabled=false`, 本仓不维护跨版本增量 SQL,
/// 这些库保持关闭, 需到运营端「安全配置」页手工开启。
/// 读取与保存两侧统一走 [#normalizeReplayPolicy] 归一化, 保证界面回显、运行时判定、落库数据三者口径一致。
@Slf4j
@Service
public class PlatformSecurityConfigService {

    /// API安全配置缓存名（L1 Caffeine + L2 Redis）
    public static final String API_SECURITY_CACHE_NAME = "system:api-security-config";

    /// 防重放 Nonce 有效期相对请求时间窗的倍数下限
    ///
    /// 时间窗是双向绝对值校验, 商户侧 `reqTime` 最多可领先服务器一个窗口(`reqTimeoutSeconds`),
    /// 该请求在整个可接受生命周期里最晚到 `reqTime + reqTimeoutSeconds` 仍算合法,
    /// 换算成服务器时间约为「首次到达时刻 + 2 倍窗口」。Nonce 记录必须活到那一刻,
    /// 否则攻击者把同一报文留到窗口后半段重放时, nonce 已过期即被当作新请求放行。
    private static final int REPLAY_TTL_WINDOW_FACTOR = 2;

    /// 防重放请求时间窗兜底值（秒）, 与 [PlatformApiSecurityConfig] 字段默认值及消费端兜底保持一致
    private static final int REPLAY_DEFAULT_WINDOW_SECONDS = 300;

    private final SystemPlatformConfigService systemConfigService;

    /// 自注入，保证读 API 安全配置走 Spring 缓存代理
    private final PlatformSecurityConfigService self;

    public PlatformSecurityConfigService(
            SystemPlatformConfigService systemConfigService,
            @Lazy PlatformSecurityConfigService self) {
        this.systemConfigService = systemConfigService;
        this.self = self;
    }

    /// 获取密码策略配置
    public PlatformPasswordPolicyConfig getPasswordPolicyConfig() {
        return systemConfigService.getOrCreateConfig(PlatformConfigTypeEnum.SECURITY_PASSWORD_POLICY,
                PlatformPasswordPolicyConfig.class,
                defaultPasswordPolicyConfig());
    }

    /// 密码策略默认值: 新装默认开启强度校验（8-32 位, 大写字母 + 小写字母 + 数字必需, 特殊字符可选）
    ///
    /// 2026-11-26 由「默认关闭」改为「默认开启」: 密码是人账权限的第一道门, 新装实例开箱即应有基本强度要求。
    /// 默认不要求特殊字符, 保证「大小写 + 数字」的常规密码可正常使用（避免开启后把正常密码全拒）;
    /// 系统随机生成的初始密码固定 16 位且四类字符齐全, 必定通过本策略（见 `PasswordPolicyService#generateSecurePassword`）。
    ///
    /// 存量库不因代码默认值改变而生效——配置早已被 [SystemPlatformConfigService#getOrCreateConfig]
    /// 按旧默认值落成 `enabled=false`, 需到平台安全配置页手工开启(本仓不维护跨版本增量 SQL)。
    private PlatformPasswordPolicyConfig defaultPasswordPolicyConfig() {
        return new PlatformPasswordPolicyConfig()
                .setEnabled(true)
                .setMinLength(PlatformPasswordPolicyConfig.DEFAULT_MIN_LENGTH)
                .setMaxLength(PlatformPasswordPolicyConfig.DEFAULT_MAX_LENGTH)
                .setRequireUppercase(true)
                .setRequireLowercase(true)
                .setRequireDigit(true)
                .setRequireSpecialChar(false)
                .setSpecialChars(PlatformPasswordPolicyConfig.DEFAULT_SPECIAL_CHARS)
                .setRotationDays(0)
                .setExpireWarnDays(PlatformPasswordPolicyConfig.DEFAULT_EXPIRE_WARN_DAYS)
                .setHistoryCount(PlatformPasswordPolicyConfig.DEFAULT_HISTORY_COUNT);
    }

    /// 获取密码策略配置
    public PlatformPasswordPolicyConfigResult findPasswordPolicyConfig() {
        return PlatformSecurityConfigConvert.CONVERT.toPasswordPolicyResult(this.getPasswordPolicyConfig());
    }

    /// 获取密码策略校验配置(匿名端点用)
    ///
    /// 只返回前端强度校验提示必需的字段(启用开关/长度区间/四类字符要求/特殊字符集合),
    /// 轮换周期、过期提醒天数、历史密码次数等策略参数不向匿名调用方暴露。
    public PlatformPasswordPolicyValidateResult findPasswordPolicyValidateConfig() {
        PlatformPasswordPolicyConfig config = this.getPasswordPolicyConfig();
        return new PlatformPasswordPolicyValidateResult()
                .setEnabled(config.getEnabled())
                .setMinLength(config.getMinLength())
                .setMaxLength(config.getMaxLength())
                .setRequireUppercase(config.getRequireUppercase())
                .setRequireLowercase(config.getRequireLowercase())
                .setRequireDigit(config.getRequireDigit())
                .setRequireSpecialChar(config.getRequireSpecialChar())
                .setSpecialChars(config.getSpecialChars());
    }

    /// 更新密码策略配置
    public void updatePasswordPolicyConfig(PlatformPasswordPolicyConfigParam param) {
        PlatformPasswordPolicyConfig data = this.getPasswordPolicyConfig();
        PlatformSecurityConfigConvert.CONVERT.copy(param, data);
        systemConfigService.updateConfig(PlatformConfigTypeEnum.SECURITY_PASSWORD_POLICY, data);
    }

    /// 获取登录安全配置
    public PlatformLoginSecurityConfig getLoginSecurityConfig() {
        return systemConfigService.getOrCreateConfig(PlatformConfigTypeEnum.SECURITY_LOGIN,
                PlatformLoginSecurityConfig.class,
                defaultLoginSecurityConfig());
    }

    /// 登录安全配置默认值: 新装默认开启登录失败锁定（5 次 / 锁定 30 分钟 / 失败计数不自动重置, 登录或验证成功即清零）
    ///
    /// 2026-11-26 由「默认关闭」改为「默认开启」: 登录入口是账号爆破的首要目标, 新装实例开箱即应具备锁定能力。
    /// 数值字段统一取 [PlatformLoginSecurityConfig] 的常量, 与消费端兜底值（未配置时的取值）同源, 不会互相冲突;
    /// 成功后计数清零, 锁定只作用于「连续认证失败」, 不会把正常用户的历史失败累积成锁定。
    /// 验证码触发（3 次失败后要求验证码）保持默认开启, 与锁定形成前后两道防线。
    ///
    /// 存量库不因代码默认值改变而生效——配置早已被 [SystemPlatformConfigService#getOrCreateConfig]
    /// 按旧默认值落成 `lockoutEnabled=false`, 需到平台安全配置页手工开启(本仓不维护跨版本增量 SQL)。
    private PlatformLoginSecurityConfig defaultLoginSecurityConfig() {
        return new PlatformLoginSecurityConfig()
                .setLockoutEnabled(true)
                .setMaxFailedAttempts(PlatformLoginSecurityConfig.DEFAULT_MAX_FAILED_ATTEMPTS)
                .setLockoutDurationMinutes(PlatformLoginSecurityConfig.DEFAULT_LOCKOUT_DURATION_MINUTES)
                .setFailureResetMinutes(PlatformLoginSecurityConfig.DEFAULT_FAILURE_RESET_MINUTES)
                .setCaptchaEnabled(true)
                .setCaptchaTriggerAttempts(PlatformLoginSecurityConfig.DEFAULT_CAPTCHA_TRIGGER_ATTEMPTS);
    }

    /// 获取登录安全配置
    public PlatformLoginSecurityConfigResult findLoginSecurityConfig() {
        return PlatformSecurityConfigConvert.CONVERT.toLoginSecurityResult(this.getLoginSecurityConfig());
    }

    /// 更新登录安全配置
    public void updateLoginSecurityConfig(PlatformLoginSecurityConfigParam param) {
        PlatformLoginSecurityConfig data = this.getLoginSecurityConfig();
        PlatformSecurityConfigConvert.CONVERT.copy(param, data);
        systemConfigService.updateConfig(PlatformConfigTypeEnum.SECURITY_LOGIN, data);
    }

    /// 获取会话管理配置
    public PlatformSessionManagementConfig getSessionManagementConfig() {
        return systemConfigService.getOrCreateConfig(PlatformConfigTypeEnum.SECURITY_SESSION,
                PlatformSessionManagementConfig.class,
                defaultSessionConfig());
    }

    /// 会话管理配置默认值: 新系统开箱即用
    private PlatformSessionManagementConfig defaultSessionConfig() {
        return new PlatformSessionManagementConfig()
                .setEnabled(true)
                .setMaxOnlineHours(72)
                .setActiveTimeoutHours(24)
                .setMaxConcurrentSessions(5)
                .setConcurrentStrategy("KICK_OLDEST")
                .setConcurrentScope("GLOBAL");
    }

    /// 获取会话管理配置
    public PlatformSessionManagementConfigResult findSessionManagementConfig() {
        return PlatformSecurityConfigConvert.CONVERT.toSessionManagementResult(this.getSessionManagementConfig());
    }

    /// 更新会话管理配置
    public void updateSessionManagementConfig(PlatformSessionManagementConfigParam param) {
        PlatformSessionManagementConfig data = this.getSessionManagementConfig();
        PlatformSecurityConfigConvert.CONVERT.copy(param, data);
        systemConfigService.updateConfig(PlatformConfigTypeEnum.SECURITY_SESSION, data);
    }

    /// 获取双因素认证配置
    public PlatformTwoFactorAuthConfig getTwoFactorAuthConfig() {
        return systemConfigService.getOrCreateConfig(PlatformConfigTypeEnum.SECURITY_TWO_FACTOR_AUTH,
                PlatformTwoFactorAuthConfig.class,
                defaultTwoFactorAuthConfig());
    }

    /// 双因素认证配置默认值: 向后兼容档, 默认不启用(与配置缺失时行为一致), issuer/备用码数量与消费端兜底值对齐
    private PlatformTwoFactorAuthConfig defaultTwoFactorAuthConfig() {
        return new PlatformTwoFactorAuthConfig()
                .setEnabled(false)
                .setIssuer(PlatformTwoFactorAuthConfig.DEFAULT_ISSUER)
                .setBackupCodesCount(PlatformTwoFactorAuthConfig.DEFAULT_BACKUP_CODES_COUNT);
    }

    /// 获取双因素认证配置
    public PlatformTwoFactorAuthConfigResult findTwoFactorAuthConfig() {
        return PlatformSecurityConfigConvert.CONVERT.toTwoFactorAuthResult(this.getTwoFactorAuthConfig());
    }

    /// 更新双因素认证配置
    public void updateTwoFactorAuthConfig(PlatformTwoFactorAuthConfigParam param) {
        PlatformTwoFactorAuthConfig data = this.getTwoFactorAuthConfig();
        PlatformSecurityConfigConvert.CONVERT.copy(param, data);
        systemConfigService.updateConfig(PlatformConfigTypeEnum.SECURITY_TWO_FACTOR_AUTH, data);
    }

    /// 获取通行密钥(WebAuthn)配置
    public PlatformWebAuthnConfig getWebAuthnConfig() {
        return systemConfigService.getOrCreateConfig(PlatformConfigTypeEnum.SECURITY_WEBAUTHN,
                PlatformWebAuthnConfig.class,
                defaultWebAuthnConfig());
    }

    /// 通行密钥配置默认值: 默认不启用, rpId 待部署域名确定后配置
    private PlatformWebAuthnConfig defaultWebAuthnConfig() {
        return new PlatformWebAuthnConfig()
                .setEnabled(false)
                .setRpId("")
                .setRpName(PlatformWebAuthnConfig.DEFAULT_RP_NAME)
                .setOrigins(List.of());
    }

    /// 获取通行密钥配置(结果)
    public PlatformWebAuthnConfigResult findWebAuthnConfig() {
        return PlatformSecurityConfigConvert.CONVERT.toWebAuthnResult(this.getWebAuthnConfig());
    }

    /// 更新通行密钥配置
    public void updateWebAuthnConfig(PlatformWebAuthnConfigParam param) {
        PlatformWebAuthnConfig data = this.getWebAuthnConfig();
        PlatformSecurityConfigConvert.CONVERT.copy(param, data);
        systemConfigService.updateConfig(PlatformConfigTypeEnum.SECURITY_WEBAUTHN, data);
    }

    // ========== API安全配置（防重放，高频读取，走多级缓存） ==========

    /// 缓存配置 JSON（L2 安全类型: String；key 带 :json 避免命中旧版 POJO 缓存）
    @Cacheable(value = API_SECURITY_CACHE_NAME, key = "'current:json'")
    public String getApiSecurityConfigJson() {
        PlatformApiSecurityConfig config = systemConfigService.getOrCreateConfig(
                PlatformConfigTypeEnum.API_SECURITY,
                PlatformApiSecurityConfig.class,
                defaultApiSecurityConfig());
        if (Objects.isNull(config)) {
            config = defaultApiSecurityConfig();
        }
        return JacksonUtil.toJson(config);
    }

    /// 获取API安全配置实体（从缓存JSON显式还原类型）
    ///
    /// 返回前统一走 [#normalizeReplayPolicy] 归一化：存量库里「两开关半开」「TTL 小于 2 倍时间窗」
    /// 的历史数据都在读取时被修正，消费端拿到的永远是可直接执行的口径。
    public PlatformApiSecurityConfig getApiSecurityConfig() {
        // 走 self 代理以命中缓存
        String json = self.getApiSecurityConfigJson();
        if (StrUtil.isBlank(json)) {
            return normalizeReplayPolicy(defaultApiSecurityConfig());
        }
        PlatformApiSecurityConfig config = JacksonUtil.toBean(json, PlatformApiSecurityConfig.class);
        return normalizeReplayPolicy(Objects.isNull(config) ? defaultApiSecurityConfig() : config);
    }

    /// API安全配置默认值: 默认开启防重放（Nonce 一次性消费 + 请求时间窗口双向校验）
    ///
    /// 2026-11-26 由「默认双关」改为「默认双开」: 开放接口是资金操作入口, 新装实例开箱即应有防重放。
    /// 存量库不因代码默认值改变而生效——配置早已被 [SystemPlatformConfigService#getOrCreateConfig]
    /// 按旧默认值落成 `nonceVerifyEnabled=false` / `reqTimeoutEnabled=false`, 本仓不维护跨版本增量 SQL,
    /// 已落库的显式双 false 保持关闭, 需到运营端「安全配置」页手工开启。
    ///
    /// 默认 Nonce 有效期直接给到 2 倍时间窗, 使首次落库的 JSON 自身就满足 [#normalizeReplayPolicy] 的约束。
    private PlatformApiSecurityConfig defaultApiSecurityConfig() {
        return new PlatformApiSecurityConfig()
                .setNonceVerifyEnabled(true)
                .setReqTimeoutEnabled(true)
                .setReqTimeoutSeconds(REPLAY_DEFAULT_WINDOW_SECONDS)
                .setNonceTtlSeconds(REPLAY_DEFAULT_WINDOW_SECONDS * REPLAY_TTL_WINDOW_FACTOR);
    }

    /// 防重放策略归一化（两开关联动 + Nonce TTL 下限）, 原地修正并返回同一实例
    ///
    /// 一、两开关联动: Nonce 一次性消费与请求时间窗是同一道防线的两半, 单开任一半都可绕过——
    /// 只开 Nonce 时, 请求在 TTL 过期后可被无限重放（此时没有任何时间戳约束）;
    /// 只开时间窗时, 同一报文在窗口内可被重复提交任意次（没有一次性凭证）。
    /// 因此二者同开同关: 任一为 true 即视为开启防重放, 把另一个补成 true; 同为 false 视为显式关闭, 原样返回。
    ///
    /// 二、TTL 下限: Nonce 有效期不得小于 2 × 时间窗, 理由见 [#REPLAY_TTL_WINDOW_FACTOR];
    /// 不足时抬到下限（存量库 300/300 的组合会在时间窗后半段因 nonce 过期而失去拦截能力）。
    ///
    /// 归一化只做安全侧加强: 不把显式关闭（双 false）重新打开, 也不调小任何数值。
    /// 读取侧（[#getApiSecurityConfig]）与保存侧（[#updateApiSecurityConfig]）共用同一实现,
    /// 保证界面回显、运行时判定、落库数据三者口径一致。
    private PlatformApiSecurityConfig normalizeReplayPolicy(PlatformApiSecurityConfig config) {
        if (Objects.isNull(config)) {
            return null;
        }
        boolean nonceEnabled = Boolean.TRUE.equals(config.getNonceVerifyEnabled());
        boolean timeoutEnabled = Boolean.TRUE.equals(config.getReqTimeoutEnabled());
        if (!nonceEnabled && !timeoutEnabled) {
            // 双 false = 显式关闭防重放, 不做任何加强
            return config;
        }
        config.setNonceVerifyEnabled(true);
        config.setReqTimeoutEnabled(true);
        // 阈值兜底: 缺失或非法时按消费端同款 300 秒处理, 保证归一化后的时间窗不会比消费端默认值更宽
        int windowSeconds = Objects.isNull(config.getReqTimeoutSeconds()) || config.getReqTimeoutSeconds() < 1
                ? REPLAY_DEFAULT_WINDOW_SECONDS : config.getReqTimeoutSeconds();
        config.setReqTimeoutSeconds(windowSeconds);
        // 用 long 算下限, 防止阈值取到 Integer 上限时乘 2 溢出成负数
        long ttlFloor = (long) windowSeconds * REPLAY_TTL_WINDOW_FACTOR;
        if (Objects.isNull(config.getNonceTtlSeconds()) || config.getNonceTtlSeconds() < ttlFloor) {
            config.setNonceTtlSeconds((int) Math.min(ttlFloor, Integer.MAX_VALUE));
        }
        return config;
    }

    /// 获取API安全配置(结果)
    public PlatformApiSecurityConfigResult findApiSecurityConfig() {
        return PlatformSecurityConfigConvert.CONVERT.toApiSecurityResult(self.getApiSecurityConfig());
    }

    /// 更新API安全配置
    ///
    /// 保存前按 [#normalizeReplayPolicy] 归一化, 把「两开关联动」「TTL ≥ 2 × 时间窗」直接落库,
    /// 避免管理员提交的半开状态或过小 TTL 只被运行期修正、界面回显与库值长期不一致。
    @CacheEvict(value = API_SECURITY_CACHE_NAME, allEntries = true)
    public void updateApiSecurityConfig(PlatformApiSecurityConfigParam param) {
        PlatformApiSecurityConfig data = systemConfigService.getOrCreateConfig(
                PlatformConfigTypeEnum.API_SECURITY,
                PlatformApiSecurityConfig.class,
                defaultApiSecurityConfig());
        PlatformSecurityConfigConvert.CONVERT.copy(param, data);
        normalizeReplayPolicy(data);
        systemConfigService.updateConfig(PlatformConfigTypeEnum.API_SECURITY, data);
    }

    // ========== IAM域防重放配置（登录/注册/改密等敏感操作，走多级缓存） ==========

    /// IAM域防重放配置缓存名（L1 Caffeine + L2 Redis）
    public static final String IAM_REPLAY_PROTECT_CACHE_NAME = "system:iam-replay-protect-config";

    /// 缓存配置 JSON
    @Cacheable(value = IAM_REPLAY_PROTECT_CACHE_NAME, key = "'current:json'")
    public String getIamReplayProtectConfigJson() {
        PlatformIamReplayProtectConfig config = systemConfigService.getOrCreateConfig(
                PlatformConfigTypeEnum.IAM_REPLAY_PROTECT,
                PlatformIamReplayProtectConfig.class,
                defaultIamReplayProtectConfig());
        if (Objects.isNull(config)) {
            config = defaultIamReplayProtectConfig();
        }
        return JacksonUtil.toJson(config);
    }

    /// 获取IAM域防重放配置实体（从缓存JSON显式还原类型）
    public PlatformIamReplayProtectConfig getIamReplayProtectConfig() {
        String json = self.getIamReplayProtectConfigJson();
        if (StrUtil.isBlank(json)) {
            return defaultIamReplayProtectConfig();
        }
        PlatformIamReplayProtectConfig config = JacksonUtil.toBean(json, PlatformIamReplayProtectConfig.class);
        return Objects.isNull(config) ? defaultIamReplayProtectConfig() : config;
    }

    /// IAM域防重放配置默认值: 默认启用（登录接口已在使用），保持向后兼容
    private PlatformIamReplayProtectConfig defaultIamReplayProtectConfig() {
        return new PlatformIamReplayProtectConfig()
                .setEnabled(true)
                .setNonceTimeoutSeconds(300)
                .setTimestampToleranceSeconds(300);
    }

    /// 获取IAM域防重放配置(结果)
    public PlatformIamReplayProtectConfigResult findIamReplayProtectConfig() {
        return PlatformSecurityConfigConvert.CONVERT.toIamReplayProtectResult(self.getIamReplayProtectConfig());
    }

    /// 更新IAM域防重放配置
    @CacheEvict(value = IAM_REPLAY_PROTECT_CACHE_NAME, allEntries = true)
    public void updateIamReplayProtectConfig(PlatformIamReplayProtectConfigParam param) {
        PlatformIamReplayProtectConfig data = systemConfigService.getOrCreateConfig(
                PlatformConfigTypeEnum.IAM_REPLAY_PROTECT,
                PlatformIamReplayProtectConfig.class,
                defaultIamReplayProtectConfig());
        PlatformSecurityConfigConvert.CONVERT.copy(param, data);
        systemConfigService.updateConfig(PlatformConfigTypeEnum.IAM_REPLAY_PROTECT, data);
    }

    // ========== 支付安全配置（风控开关，支付主链路高频读取，走多级缓存） ==========

    /// 支付安全配置缓存名（L1 Caffeine + L2 Redis）
    public static final String PAY_SECURITY_CACHE_NAME = "system:pay-security-config";

    /// 缓存配置 JSON（L2 安全类型: String；key 带 :json 避免命中旧版 POJO 缓存）
    @Cacheable(value = PAY_SECURITY_CACHE_NAME, key = "'current:json'")
    public String getPaySecurityConfigJson() {
        PlatformPaySecurityConfig config = systemConfigService.getOrCreateConfig(
                PlatformConfigTypeEnum.PAY_SECURITY,
                PlatformPaySecurityConfig.class,
                defaultPaySecurityConfig());
        if (Objects.isNull(config)) {
            config = defaultPaySecurityConfig();
        }
        return JacksonUtil.toJson(config);
    }

    /// 获取支付安全配置实体（从缓存 JSON 显式还原类型）
    public PlatformPaySecurityConfig getPaySecurityConfig() {
        // 走 self 代理以命中缓存
        String json = self.getPaySecurityConfigJson();
        if (StrUtil.isBlank(json)) {
            return defaultPaySecurityConfig();
        }
        PlatformPaySecurityConfig config = JacksonUtil.toBean(json, PlatformPaySecurityConfig.class);
        if (Objects.isNull(config)) {
            return defaultPaySecurityConfig();
        }
        return config;
    }

    /// 支付安全配置默认值: 默认开启风控、命中阻断、事后补录、增强拦截
    private PlatformPaySecurityConfig defaultPaySecurityConfig() {
        return new PlatformPaySecurityConfig()
                .setRiskEnabled(true)
                .setRiskBlockBeforePay(true)
                .setRiskCheckAfterPay(true)
                .setRiskOpenIdLevel(PayRiskOpenIdLevelEnum.ENHANCED.getCode())
                .setBlockOverseasIp(false)
                .setIpv6MatchEnabled(false);
    }

    /// 获取支付安全配置(结果)
    public PlatformPaySecurityConfigResult findPaySecurityConfig() {
        return PlatformSecurityConfigConvert.CONVERT.toPaySecurityResult(self.getPaySecurityConfig());
    }

    /// 更新支付安全配置
    @CacheEvict(value = PAY_SECURITY_CACHE_NAME, allEntries = true)
    public void updatePaySecurityConfig(PlatformPaySecurityConfigParam param) {
        PlatformPaySecurityConfig data = systemConfigService.getOrCreateConfig(
                PlatformConfigTypeEnum.PAY_SECURITY,
                PlatformPaySecurityConfig.class,
                defaultPaySecurityConfig());
        PlatformSecurityConfigConvert.CONVERT.copy(param, data);
        systemConfigService.updateConfig(PlatformConfigTypeEnum.PAY_SECURITY, data);
    }
}
