package cn.daxpay.open.payment.auth.core;

import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.system.service.config.infra.PlatformDevDebugConfigService;
import cn.hutool.core.util.StrUtil;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/// # mock 子应用授权模拟客户端
///
/// DEV 演示联调专用: 运营端「平台配置 → 开发调试」开启模拟授权开关后,
/// 支付网关的通道授权链接改指 mock 子应用(daxpay-mock-channel)的拟真授权页,
/// `mockcode_` 前缀授权码经 mock 子应用明文 exchange 端点换用户标识(openId/userId),
/// 替代调用真实微信/支付宝 OAuth 接口。明文端点仅限开发机/内网, 生产环境严禁开启。
///
/// 拟真链路: H5 跳 mock 授权页 → 选用户点「同意授权」→ 签发一次性 mockcode_ 回跳
/// {paymentGatewayBaseUrl}/auth/{channel} 落地页 → 授权回调经本客户端 exchange 换用户标识。
///
/// 生产防线: [PlatformDevDebugConfigService#isMockAuthSimActive] 在生产模式恒返回 false,
/// 授权链接生成与回调兑换两处都据此拒绝 mock 链路。
@Slf4j
@Component
@RequiredArgsConstructor
public class MockAuthSimClient {

    /// mock 拟真授权码前缀(与 mock 子应用签发口径一致, 真实微信/支付宝 code 不可能以此开头)
    public static final String MOCK_AUTH_CODE_PREFIX = "mockcode_";

    private final PlatformDevDebugConfigService devDebugConfigService;

    /// 授权模拟开关是否实际生效
    ///
    /// 开发调试配置开启且非生产模式才生效; 生产模式由 [PlatformDevDebugConfigService#isMockAuthSimActive] 强制关闭
    public boolean isEnabled() {
        return devDebugConfigService.isMockAuthSimActive();
    }

    /// 是否 mock 子应用签发的拟真授权码
    public static boolean isMockAuthCode(String authCode) {
        return StrUtil.startWith(authCode, MOCK_AUTH_CODE_PREFIX);
    }

    /// 微信拟真授权页 URL(替代 open.weixin.qq.com OAuth 授权页, query 参数名与授权页读取口径逐字对齐)
    public String buildWxAuthPageUrl(String appId, String authToken, String redirectUri) {
        return mockBaseUrl() + "/#/wxauth?appId=" + appId
                + "&state=" + authToken
                + "&redirect=" + encode(redirectUri);
    }

    /// 支付宝拟真授权页 URL(替代 open.alipay.com 授权页; appId 由授权页缺省取默认模拟应用)
    public String buildAliAuthPageUrl(String authToken, String redirectUri) {
        return mockBaseUrl() + "/#/aliauth?state=" + authToken
                + "&redirect=" + encode(redirectUri);
    }

    /// 微信授权码换 openId
    public ExchangeData exchangeWx(String authCode) {
        return exchange("/mock/ui/api/wxauth/exchange", authCode);
    }

    /// 支付宝授权码换 userId(响应同时回填 openId)
    public ExchangeData exchangeAli(String authCode) {
        return exchange("/mock/ui/api/aliauth/exchange", authCode);
    }

    /// 调 mock 子应用 exchange 端点(DaxResult 封装, code=0 成功; HTTP 恒 200)
    ///
    /// 生产模式或模拟授权未开启时一律拒绝: 授权码来自回调入参, 可能被伪造为 `mockcode_` 前缀,
    /// 若不加校验, 生产环境可凭伪造码换取任意 mock 用户标识。
    private ExchangeData exchange(String path, String authCode) {
        if (!this.isEnabled()) {
            // 通道: 模拟授权未启用, 无法处理 mock 授权码
            throw new BizInfoException(CommonErrorCode.UN_SUPPORTED_OPERATE,
                    "error.channel.mock.authSimDisabled");
        }
        String url = mockBaseUrl() + path;
        try {
            SimResult result = RestClient.create().post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("code", authCode))
                    .retrieve()
                    .body(SimResult.class);
            if (result == null || result.getData() == null) {
                throw new BizInfoException(CommonErrorCode.SYSTEM_ERROR,
                        "error.channel.mock.authSimExchangeFailed", "响应为空");
            }
            if (result.getCode() != 0) {
                throw new BizInfoException(CommonErrorCode.SYSTEM_ERROR,
                        "error.channel.mock.authSimExchangeFailed", result.getMsg());
            }
            return result.getData();
        }
        catch (RestClientException e) {
            log.error("mock 授权模拟 exchange 调用失败: url={}, {}", url, e.getMessage());
            throw new BizInfoException(CommonErrorCode.SYSTEM_ERROR,
                    "error.channel.mock.authSimCallFailed", e.getMessage());
        }
    }

    private String mockBaseUrl() {
        // 开发调试配置优先, 未覆盖时回退字段默认值(已去尾斜杠)
        return devDebugConfigService.getMockChannelBaseUrl();
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    /// mock 子应用统一响应封装(仅取 code/msg/data 三字段)
    @Data
    public static class SimResult {

        /// 业务状态码(0 表示成功)
        private int code;

        /// 提示信息
        private String msg;

        /// 业务数据
        private ExchangeData data;
    }

    /// exchange 返回的用户标识(微信为 openId, 支付宝为 userId+openId, 未回填字段为 null)
    @Data
    public static class ExchangeData {

        /// 用户标识(openId)
        private String openId;

        /// 支付宝用户号(仅支付宝回填)
        private String userId;

        /// 拟真访问令牌
        private String accessToken;
    }
}
