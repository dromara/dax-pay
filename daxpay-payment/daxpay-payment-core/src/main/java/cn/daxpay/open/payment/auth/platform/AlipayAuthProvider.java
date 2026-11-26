package cn.daxpay.open.payment.auth.platform;

import cn.daxpay.open.payment.unipay.param.assist.AuthCodeParam;
import cn.daxpay.open.payment.unipay.result.assist.AuthResult;
import cn.daxpay.open.payment.unipay.result.assist.AuthUrlResult;
import cn.daxpay.open.platform.capability.alipay.auth.config.AlipayAuthConfig;
import cn.daxpay.open.platform.capability.alipay.auth.result.AlipayAuthResult;
import cn.daxpay.open.platform.capability.alipay.auth.service.AlipayAuthCapability;
import cn.daxpay.open.platform.common.spring.util.SecureRandoms;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.enums.unipay.ChannelAuthStatusEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.system.service.config.auth.PlatformAlipayAuthConfigService;
import cn.daxpay.open.platform.system.service.config.infra.PlatformUrlConfigService;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import cn.daxpay.open.payment.auth.core.AuthScene;
import cn.daxpay.open.payment.auth.core.AuthSourceEnum;
import cn.daxpay.open.payment.auth.core.AuthSession;
import cn.daxpay.open.payment.auth.core.AuthSessionStore;
import cn.daxpay.open.payment.auth.core.AuthRedirectUri;
import cn.daxpay.open.payment.auth.core.MockAuthSimClient;
import cn.daxpay.open.payment.auth.UnifiedAuthService;

/// # 支付宝平台级认证 Provider
///
/// 会话标记 `source=platform_alipay`, 认证分发层 [UnifiedAuthService] 据 source 查找本 Provider。
@Slf4j
@Component
@RequiredArgsConstructor
public class AlipayAuthProvider implements PlatformAuthProvider {

    /// 支付宝授权范围: auth_base(静默授权, 仅取 userId, 不弹确认页)
    private static final String ALIPAY_SCOPE = "auth_base";

    private final AuthSessionStore authSessionStore;
    private final PlatformAlipayAuthConfigService platformAlipayAuthConfigService;
    private final PlatformUrlConfigService platformUrlConfigService;
    private final AlipayAuthCapability alipayAuthCapability;
    private final MockAuthSimClient mockAuthSimClient;

    @Override
    public AuthSourceEnum sourceCode() {
        return AuthSourceEnum.PLATFORM_ALIPAY;
    }

    /// 生成支付宝授权链接
    ///
    /// 配置校验前置, 再建 session/queryCode 落 Redis, 最后拼装授权 URL。
    /// mock 授权模拟开启时跳过平台级配置校验(演示环境可不配「三方平台管理」),
    /// 授权链接指向 mock 子应用拟真授权页。
    @Override
    public AuthUrlResult generateAuthUrl(String returnPath) {
        // mock 授权模拟: 不加载平台配置, 会话流程与真实分支同构, 仅授权 URL 来源不同
        if (mockAuthSimClient.isEnabled()) {
            return generateMockAuthUrl(returnPath);
        }
        // 配置校验前置, 避免配置缺失时 session 残留至 TTL
        AlipayAuthConfig config = loadConfigOrThrow();
        String authToken = IdUtil.fastSimpleUUID();
        String queryCode = SecureRandoms.alphanumeric(10);
        AuthSession session = new AuthSession()
                .setSource(AuthSourceEnum.PLATFORM_ALIPAY.getCode())
                .setQueryCode(queryCode)
                .setReturnPath(returnPath)
                .setScene(AuthScene.PLATFORM.getCode());
        authSessionStore.saveSession(authToken, session);
        // redirect_uri 为固定路径(见 [AuthRedirectUri]), authToken 通过 OAuth state 透传
        String redirectUri = AuthRedirectUri.ALIPAY.buildRedirectUri(platformUrlConfigService);
        String authUrl = alipayAuthCapability.generateAuthUrl(config, redirectUri, ALIPAY_SCOPE, authToken, false);
        authSessionStore.saveWaitingResult(queryCode);
        return new AuthUrlResult().setAuthUrl(authUrl).setQueryCode(queryCode).setAuthToken(authToken);
    }

    /// mock 授权模拟: 生成指向 mock 子应用拟真授权页的授权链接(会话/轮询流程与真实分支同构)
    private AuthUrlResult generateMockAuthUrl(String returnPath) {
        String authToken = IdUtil.fastSimpleUUID();
        String queryCode = SecureRandoms.alphanumeric(10);
        AuthSession session = new AuthSession()
                .setSource(AuthSourceEnum.PLATFORM_ALIPAY.getCode())
                .setQueryCode(queryCode)
                .setReturnPath(returnPath)
                .setScene(AuthScene.PLATFORM.getCode());
        authSessionStore.saveSession(authToken, session);
        String redirectUri = AuthRedirectUri.ALIPAY.buildRedirectUri(platformUrlConfigService);
        String authUrl = mockAuthSimClient.buildAliAuthPageUrl(authToken, redirectUri);
        authSessionStore.saveWaitingResult(queryCode);
        return new AuthUrlResult().setAuthUrl(authUrl).setQueryCode(queryCode).setAuthToken(authToken);
    }

    /// 通过 authCode 换 userId/openId(平台级配置)
    ///
    /// 统一映射: 支付链路按 openId 取值, 同时回填 userId; 结果落库供 queryCode 轮询。
    /// `mockcode_` 前缀 code 为 mock 子应用拟真授权页签发, 走 mock exchange 换 userId。
    @Override
    public AuthResult auth(AuthCodeParam param, AuthSession session) {
        // mock 拟真授权码: 不加载平台配置, 经 mock 子应用 exchange 换 userId(openId 同步回填)
        if (MockAuthSimClient.isMockAuthCode(param.getAuthCode())) {
            MockAuthSimClient.ExchangeData data = mockAuthSimClient.exchangeAli(param.getAuthCode());
            String mockUserId = StrUtil.blankToDefault(data.getUserId(), data.getOpenId());
            if (StrUtil.isBlank(mockUserId)) {
                throw new BizInfoException(CommonErrorCode.SYSTEM_ERROR, "error.alipay.authFailed", "userId is blank");
            }
            AuthResult mockResult = new AuthResult()
                    .setOpenId(mockUserId)
                    .setUserId(mockUserId)
                    .setAccessToken(data.getAccessToken())
                    .setStatus(ChannelAuthStatusEnum.SUCCESS.getCode());
            fillReturnPath(mockResult, session);
            authSessionStore.writeResultByQueryCode(param.getQueryCode(), session, mockResult);
            return mockResult;
        }
        AlipayAuthConfig config = loadConfigOrThrow();
        AlipayAuthResult alipayResult = alipayAuthCapability.getUserId(config, param.getAuthCode());
        String userId = StrUtil.blankToDefault(alipayResult.getUserId(), alipayResult.getOpenId());
        if (StrUtil.isBlank(userId)) {
            // 支付宝: 获取用户标识失败
            throw new BizInfoException(CommonErrorCode.SYSTEM_ERROR, "error.alipay.authFailed", "userId is blank");
        }
        AuthResult authResult = new AuthResult()
                .setOpenId(userId)
                .setUserId(userId)
                .setAccessToken(alipayResult.getAccessToken())
                .setStatus(ChannelAuthStatusEnum.SUCCESS.getCode());
        fillReturnPath(authResult, session);
        authSessionStore.writeResultByQueryCode(param.getQueryCode(), session, authResult);
        return authResult;
    }

    /// 加载支付宝配置并校验完整性
    private AlipayAuthConfig loadConfigOrThrow() {
        AlipayAuthConfig config = platformAlipayAuthConfigService.toCapabilityConfig();
        if (!alipayAuthCapability.isConfigured(config)) {
            // 支付宝: 平台级支付宝配置不完整, 请先在「三方平台管理」中配置
            throw new BizInfoException(CommonErrorCode.SYSTEM_ERROR, "error.social.alipayNotConfigured");
        }
        return config;
    }
}
