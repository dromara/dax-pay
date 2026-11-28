package cn.daxpay.open.platform.iam.auth.service;

import cn.daxpay.open.platform.capability.auth.authentication.AuthenticationTemplate;
import cn.daxpay.open.platform.capability.auth.authentication.Authenticator;
import cn.daxpay.open.platform.capability.auth.authentication.PostAuthenticationCheck;
import cn.daxpay.open.platform.capability.auth.authentication.SecondaryAuthRequiredException;
import cn.daxpay.open.platform.capability.auth.handler.LoginFailureHandler;
import cn.daxpay.open.platform.capability.auth.handler.LoginSuccessHandler;
import cn.daxpay.open.platform.capability.auth.util.SecurityUtil;
import cn.daxpay.open.platform.common.config.properties.PlatformStarterProperties;
import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.code.WebHeaderCode;
import cn.daxpay.open.platform.core.entity.UserDetail;
import cn.daxpay.open.platform.core.enums.client.ClientEnum;
import cn.daxpay.open.platform.capability.auth.entity.AuthInfoResult;
import cn.daxpay.open.platform.capability.auth.entity.LoginAuthContext;
import cn.daxpay.open.platform.capability.auth.exception.LoginFailureException;
import cn.daxpay.open.platform.iam.auth.service.twofactor.TwoFactorPreAuthService;
import cn.daxpay.open.platform.iam.exception.auth.ApplicationNotFoundException;
import cn.daxpay.open.platform.iam.result.user.UserInfoResult;
import cn.daxpay.open.platform.iam.service.twofactor.UserTwoFactorService;
import cn.daxpay.open.platform.iam.service.user.UserQueryService;
import cn.daxpay.open.platform.system.entity.config.platform.security.PlatformSessionManagementConfig;
import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.stp.parameter.SaLoginParameter;
import cn.dev33.satoken.stp.parameter.enums.SaLogoutMode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/// # 登录端点服务
///
@Slf4j
@Service
@RequiredArgsConstructor
public class TokenService {

    /// 会话并发护栏下限: 框架内部护栏而非业务限制, 账号的终端记录数不足此值时不做逐条探测, 护栏值直接取下限
    private static final int CONCURRENT_GUARDRAIL_FLOOR = 20;

    /// 会话并发护栏余量: 框架内部护栏而非业务限制, 在存活记录数之上预留的容量, 容忍扫描窗口内的并发登录
    private static final int CONCURRENT_GUARDRAIL_MARGIN = 10;

    /// 会话并发绝对上限: 框架内部护栏而非业务限制, 护栏值与传给框架的并发上限均不超过此值,
    /// 防配置超大值或脚本批量登录导致 terminal 列表无界增长
    private static final int CONCURRENT_CEILING = 100;

    /// token 不存在时 Redis 剩余有效期的返回值(sa-token 约定: -1 永久有效, -2 不存在)
    private static final long TOKEN_NOT_EXIST_TIMEOUT = -2L;

    private final PlatformStarterProperties platformStarterProperties;

    private final List<Authenticator> authenticators;

    private final AuthenticationTemplate authenticationTemplate;

    private final List<PostAuthenticationCheck> postAuthenticationChecks;

    private final List<LoginSuccessHandler> loginSuccessHandlers;

    private final List<LoginFailureHandler> loginFailureHandlers;

    private final UserTwoFactorService userTwoFactorService;

    private final TwoFactorPreAuthService twoFactorPreAuthService;

    private final UserQueryService userQueryService;

    private final IamSecurityConfigService iamSecurityConfigService;

    private final LoginRetryService loginRetryService;

    /// 登录
    public String login(HttpServletRequest request, HttpServletResponse response) {
        String clientCode = this.getClientCode(request);
        String loginType = SecurityUtil.getLoginType(request);
        // 请求终端白名单归一(未携带/非法值回退 web), 与身份域正交
        String terminal = WebHeaderCode.normalizeTerminal(request.getHeader(WebHeaderCode.X_TERMINAL));
        try {
            LoginAuthContext loginAuthContext = new LoginAuthContext().setRequest(request)
                    .setResponse(response)
                    .setAuthProperties(platformStarterProperties.getAuth())
                    .setAuthLoginType(loginType)
                    .setClientCode(clientCode)
                    .setTerminal(terminal);
            // 校验该终端是否支持此种登录方式(按 clientCode + loginType 双键匹配)
            this.validateClient(loginAuthContext);
            // 认证并获取结果
            AuthInfoResult authInfoResult = this.authentication(loginAuthContext);
            // 二次验证检查后创建登录态, 密码与社交登录共用
            return this.completeAuthenticatedLogin(authInfoResult, loginAuthContext);
        }
        catch (SecondaryAuthRequiredException e) {
            // 需二次验证: 不走失败回调, 交给全局异常处理
            throw e;
        }
        catch (LoginFailureException e) {
            // 登录失败回调
            this.loginFailureHandler(request, response, e);
            throw e;
        }
    }

    /// 认证已通过后的统一收尾: 二次验证检查 → 创建登录态 → 成功回调
    ///
    /// 密码与社交登录共用, 保证超时/并发/deviceType 与双因素行为一致。
    /// 若需二次验证则抛 [SecondaryAuthRequiredException], 不创建最终登录态。
    public String completeAuthenticatedLogin(AuthInfoResult authInfoResult, LoginAuthContext context) {
        // 认证后额外检查(如双因素)
        this.applyPostAuthChecks(context, authInfoResult);
        // 请求终端: 优先上下文(登录入口已归一); 社交/通行密钥等旁路入口按请求头补齐, 缺头回落 web 不留空
        String terminal = WebHeaderCode.normalizeTerminal(Objects.nonNull(context.getTerminal())
                ? context.getTerminal() : context.getRequest().getHeader(WebHeaderCode.X_TERMINAL));
        // 创建登录态
        this.doSaLogin(authInfoResult, context.getClientCode(), context.getAuthLoginType(), terminal);
        // 登录成功回调
        this.loginSuccessHandler(context.getRequest(), context.getResponse(), authInfoResult);
        return StpUtil.getTokenValue();
    }

    /// 二次验证: 校验临时凭证 + 动态码/备用码, 通过后创建登录态
    public String secondVerify(HttpServletRequest request, HttpServletResponse response,
                               String preAuthToken, String code, String codeType) {
        TwoFactorPreAuthService.PreAuthContext context = twoFactorPreAuthService.get(preAuthToken);
        // 临时凭证无效或已过期
        if (Objects.isNull(context)) {
            // 认证: 双因素预认证已过期
            throw new LoginFailureException("error.auth.twoFactorPreAuthExpired");
        }
        Long userId = context.userId();
        UserInfoResult userInfoResult = userQueryService.findById(userId);
        // 校验动态码或备用码
        boolean valid;
        if ("BACKUP".equalsIgnoreCase(codeType)) {
            valid = userTwoFactorService.consumeBackupCode(userId, code);
        }
        else {
            valid = userTwoFactorService.verifyTotpCode(userId, code);
        }
        if (!valid) {
            // 双因素认证: 动态码或备用码错误
            // 接入登录失败处理(失败计数 + 锁定 + 失败日志), 避免凭证 5 分钟有效期内无限穷举动态码/备用码。
            // preAuthExpired(context==null) 无 userId, 由 LoginRetryService 守卫跳过, 故仅此处接入。
            LoginFailureException ex = new LoginFailureException(userId, userInfoResult.getAccount(),
                    "error.auth.twoFactorCodeError");
            this.loginFailureHandler(request, response, ex);
            throw ex;
        }
        // 验证通过, 删除临时凭证(单次有效)
        twoFactorPreAuthService.delete(preAuthToken);
        // 恢复登录流程
        UserDetail userDetail = userInfoResult.toUserDetail();
        // 设置密码状态到 UserDetail（与密码登录路径一致, 避免二次验证用户绕过强制改密）
        if (!userDetail.isAdmin()) {
            loginRetryService.setPasswordStatusToUserDetail(userDetail);
        }
        AuthInfoResult authInfoResult = new AuthInfoResult()
                .setId(userDetail.getId())
                .setUserDetail(userDetail);
        // 二次验证请求与首次登录同样携带 x-terminal 头, 归一口径一致
        String terminal = WebHeaderCode.normalizeTerminal(request.getHeader(WebHeaderCode.X_TERMINAL));
        this.doSaLogin(authInfoResult, context.clientCode(), context.loginType(), terminal);
        // 登录成功回调
        this.loginSuccessHandler(request, response, authInfoResult);
        return StpUtil.getTokenValue();
    }

    /// 认证后额外检查: 任一扩展要求二次验证则抛异常(不计入登录失败)
    private void applyPostAuthChecks(LoginAuthContext context, AuthInfoResult authInfoResult) {
        for (PostAuthenticationCheck check : postAuthenticationChecks) {
            if (check.required(context, authInfoResult)) {
                throw check.createException(context, authInfoResult);
            }
        }
    }

    /// 成功处理
    private void loginSuccessHandler(HttpServletRequest request, HttpServletResponse response,
                                     AuthInfoResult authInfoResult) {
        for (LoginSuccessHandler loginSuccessHandler : loginSuccessHandlers) {
            try {
                loginSuccessHandler.onLoginSuccess(request, response, authInfoResult);
            }
            catch (Exception exception) {
                log.error("登录成功处理出现异常: {}", exception.getMessage(), exception);
            }
        }
    }

    /// 失败处理
    private void loginFailureHandler(HttpServletRequest request, HttpServletResponse response,
                                     LoginFailureException e) {
        for (LoginFailureHandler loginFailureHandler : loginFailureHandlers) {
            try {
                loginFailureHandler.onLoginFailure(request, response, e);
            }
            catch (Exception exception) {
                log.error("登录失败处理出现异常: {}", exception.getMessage(), exception);
            }
        }
    }

    /// 获取并校验身份域编码
    private String getClientCode(HttpServletRequest request) {
        String clientCode = SecurityUtil.getClient(request);
        ClientEnum.findByCode(clientCode)
                .orElseThrow(ApplicationNotFoundException::new);
        return clientCode;
    }

    /// 校验该终端是否支持此种登录方式(双键匹配)
    private void validateClient(LoginAuthContext loginAuthContext) {
        String clientCode = loginAuthContext.getClientCode();
        String loginType = loginAuthContext.getAuthLoginType();
        boolean supported = authenticators.stream()
                .anyMatch(auth -> auth.adaptation(clientCode, loginType));
        if (!supported) {
            // 认证: 当前终端不支持该登录方式
            throw new LoginFailureException("error.auth.loginMethodNotSupported");
        }
    }

    /// 认证(双键路由到唯一认证器, 由模板执行流程)
    private @NotNull AuthInfoResult authentication(LoginAuthContext context) {
        String clientCode = context.getClientCode();
        String loginType = context.getAuthLoginType();
        return authenticators.stream()
                .filter(auth -> auth.adaptation(clientCode, loginType))
                .findFirst()
                .map(auth -> authenticationTemplate.authenticate(auth, context))
                // 认证: 未找到对应的登录认证器
                .orElseThrow(() -> new LoginFailureException("error.auth.loginAuthenticatorNotFound"));
    }

    /// 执行 Sa-Token 登录(建立会话)
    private void doSaLogin(AuthInfoResult authInfoResult, String clientCode, String loginType, String terminal) {
        Object userId = authInfoResult.getId();
        var saLoginModel = new SaLoginParameter()
                .setDeviceType(clientCode)
                .setIsLastingCookie(true)
                // 按终端隔离会话, 不共用全局 isShare
                .setIsShare(false);

        var config = iamSecurityConfigService.getSessionManagement();
        // 应用在线时长/活跃超时(对所有终端生效)
        this.applyTimeConfig(saLoginModel, config);
        // 应用并发控制(GATEWAY豁免), 返回是否需要login后按终端踢人
        boolean perDeviceKickOldest = this.applyConcurrentConfig(saLoginModel, config, userId, clientCode);

        authInfoResult.setClient(clientCode)
                .setTerminal(terminal)
                .setLoginType(loginType);
        StpUtil.login(userId, saLoginModel);

        // PER_DEVICE + KICK_OLDEST 必须在 login 后执行(login前本终端尚无token)
        if (perDeviceKickOldest && Objects.nonNull(config.getMaxConcurrentSessions())) {
            StpUtil.stpLogic.logoutByMaxLoginCount(
                    userId, null, clientCode,
                    clampToCeiling(config.getMaxConcurrentSessions()), SaLogoutMode.KICKOUT);
        }

        SaSession session = StpUtil.getSession();
        UserDetail userDetail = authInfoResult.getUserDetail();
        session.set(CommonCode.USER, userDetail);
        // 记录最近一次登录终端, 供在线会话展示(账号级会话仅一份, 多端登录时为最后登录终端)
        session.set(CommonCode.TERMINAL, terminal);
    }

    /// 应用在线时长与活跃超时配置
    private void applyTimeConfig(SaLoginParameter model, PlatformSessionManagementConfig config) {
        if (Objects.isNull(config)) {
            return;
        }
        // 在线时长 -> token 固定有效期(秒)
        if (Objects.nonNull(config.getMaxOnlineHours()) && config.getMaxOnlineHours() > 0) {
            model.setTimeout(config.getMaxOnlineHours() * 3600L);
        }
        // 活跃超时 -> 无操作超时(秒), 0或null表示不限制
        if (Objects.nonNull(config.getActiveTimeoutHours()) && config.getActiveTimeoutHours() > 0) {
            model.setActiveTimeout(config.getActiveTimeoutHours() * 3600L);
        }
    }

    /// 应用并发登录控制
    /// 返回 true 表示需要在 login 后手动按终端踢最早会话(PER_DEVICE + KICK_OLDEST 场景)
    private boolean applyConcurrentConfig(SaLoginParameter model, PlatformSessionManagementConfig config,
                                          Object userId, String clientCode) {
        if (Objects.isNull(config) || !Boolean.TRUE.equals(config.getEnabled())) {
            allowConcurrent(model, userId);
            return false;
        }
        // GATEWAY 终端豁免: 网关为机器API调用, 不受并发限制
        if (ClientEnum.GATEWAY.getCode().equals(clientCode)) {
            allowConcurrent(model, userId);
            return false;
        }
        Integer max = config.getMaxConcurrentSessions();
        String strategy = config.getConcurrentStrategy();
        boolean perDevice = "PER_DEVICE".equals(config.getConcurrentScope());

        // NEW_SESSION 或未配并发数: 允许并发, 不限制
        if (Objects.isNull(max) || max <= 0 || "NEW_SESSION".equals(strategy)) {
            allowConcurrent(model, userId);
            return false;
        }
        if ("KICK_OLDEST".equals(strategy)) {
            if (perDevice) {
                // PER_DEVICE: setMaxLoginCount是全局的, 需login后手动按deviceType踢
                // 此处必须显式放开全局计数, 否则 login 内部会先按框架默认值把跨终端总数掐掉
                allowConcurrent(model, userId);
                return true;
            }
            // GLOBAL: Sa-Token login内部自动注销超额最早会话
            model.setIsConcurrent(true)
                 .setMaxLoginCount(clampToCeiling(max))
                 .setOverflowLogoutMode(SaLogoutMode.KICKOUT);
            return false;
        }
        if ("DENY_NEW".equals(strategy)) {
            // 登录前预检: PER_DEVICE按当前终端计数, GLOBAL按所有终端总和
            List<String> tokens = perDevice
                    ? StpUtil.getTokenValueListByLoginId(userId, clientCode)
                    : StpUtil.getTokenValueListByLoginId(userId);
            // 只数「可占用名额的会话」, 不能按列表长度计数: terminal 记录只在登出/踢人/裁剪时移除, token 自然过期后记录仍残留,
            // 按长度计数会让失效记录占着名额, 攒到上限即把账号永久锁死
            if (isDenyNewReached(tokens, TokenService::occupiesQuota, max)) {
                // 认证: 超出并发登录限制
                throw new LoginFailureException("error.auth.concurrentLimitExceeded");
            }
            // 预检已放行, 登录内部不能再按框架默认值踢人, 否则会绕过「拒绝新会话」策略
            allowConcurrent(model, userId);
            return false;
        }
        // 未知策略: 允许并发, 不限制
        allowConcurrent(model, userId);
        return false;
    }

    /// 放开并发限制, 上限改为动态护栏
    /// SaLoginParameter 构造时会从全局配置注入 maxLoginCount(框架默认 12), 仅 setIsConcurrent(true) 并不会解除该限制;
    /// 凡是「不限制」或「由本类自行按终端计数」的场景, 都必须显式覆盖该值, 否则会被框架默认值隐性限流
    ///
    /// 护栏值是框架内部护栏, 不是业务限制: 上限只用来让框架在 login 内部回收已失效的终端记录(token 键已不存在的记录),
    /// 存活记录数未达绝对上限时护栏值恒高于存活记录数, 键仍存在的记录不会被裁掉(计算口径见 [TokenService#resolveGuardrail]);
    /// 框架对会话的写是无锁整对象覆盖, 业务代码整会话读写会放大并发丢记录的竞态, 故失效记录不在此自行清理;
    /// 护栏计算出错(如 Redis 异常)时异常直接抛出, 不回落到下限: 回落会让存活记录多于下限的账号被框架误裁
    private void allowConcurrent(SaLoginParameter model, Object userId) {
        int guardrail = resolveGuardrail(StpUtil.getTokenValueListByLoginId(userId), TokenService::isTokenKeyAlive);
        model.setIsConcurrent(true).setMaxLoginCount(guardrail);
    }

    /// 终端记录是否存活: token 键仍存在(剩余有效期不为 -2)
    /// 护栏判定不可改用框架的 isValidToken 判据: 框架裁剪按位置从列表头开始淘汰,
    /// 若把「被活跃超时冻结但键还在」的记录算作已死, 护栏值会偏低, 排在它前面、仍在使用的老会话会被误裁
    private static boolean isTokenKeyAlive(String token) {
        return StpUtil.getTokenTimeout(token) != TOKEN_NOT_EXIST_TIMEOUT;
    }

    /// 会话是否占用并发名额: token 合法且未被活跃超时冻结(框架自带的有效会话判据)
    private static boolean occupiesQuota(String token) {
        return StpUtil.stpLogic.isValidToken(token);
    }

    /// 由终端记录列表计算护栏值(纯计算, 不依赖存储): 记录数不足下限时直接取下限, 不做任何逐条探测
    static int resolveGuardrail(List<String> tokens, Predicate<String> isAlive) {
        if (tokens.size() < CONCURRENT_GUARDRAIL_FLOOR) {
            return CONCURRENT_GUARDRAIL_FLOOR;
        }
        // 存活数达到「绝对上限 - 余量」后护栏值必为绝对上限, 继续探测无意义, 提前停止以限制扫描成本
        int aliveCount = countTokens(tokens, isAlive, CONCURRENT_CEILING - CONCURRENT_GUARDRAIL_MARGIN);
        return resolveGuardrail(aliveCount);
    }

    /// 由存活记录数计算护栏值: min(max(护栏下限, 存活记录数 + 余量), 绝对上限)
    static int resolveGuardrail(int aliveCount) {
        return Math.min(Math.max(CONCURRENT_GUARDRAIL_FLOOR, aliveCount + CONCURRENT_GUARDRAIL_MARGIN), CONCURRENT_CEILING);
    }

    /// 统计满足判据的 token 数(纯计算): 命中数达到 limit 即停止探测, 返回值不超过 limit
    static int countTokens(List<String> tokens, Predicate<String> matcher, int limit) {
        int matched = 0;
        for (String token : tokens) {
            if (matched >= limit) {
                break;
            }
            if (matcher.test(token)) {
                matched++;
            }
        }
        return matched;
    }

    /// DENY_NEW 预检判定(纯计算): 可占用名额的会话数达到上限即拒绝新登录
    static boolean isDenyNewReached(List<String> tokens, Predicate<String> isOccupying, int max) {
        // 命中数达到上限即可定论, 无需数完
        return countTokens(tokens, isOccupying, max) >= max;
    }

    /// 并发上限钳制(纯计算): 传给框架的并发上限不超过绝对上限
    static int clampToCeiling(int max) {
        return Math.min(max, CONCURRENT_CEILING);
    }

    /// 退出
    public void logout() {
        StpUtil.logout();
    }

}
