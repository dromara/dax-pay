package cn.daxpay.open.channel.mock.strategy;

import cn.daxpay.open.channel.mock.client.MockChannelClient;
import cn.daxpay.open.channel.mock.client.credential.MockSdkCredential;
import cn.daxpay.open.channel.mock.client.enums.MockPayBodyType;
import cn.daxpay.open.channel.mock.client.req.MockPayReq;
import cn.daxpay.open.channel.mock.client.resp.MockPayResp;
import cn.daxpay.open.channel.mock.service.MockCredentialSupport;
import cn.daxpay.open.channel.mock.service.MockPayService;
import cn.daxpay.open.channel.mock.service.isv.MockIsvPaymentSwitchService;
import cn.daxpay.open.channel.mock.strategy.pay.MockIsvPayStrategy;
import cn.daxpay.open.payment.auth.core.AppScopeEnum;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.strategy.pay.PayStrategyContext;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam;
import cn.daxpay.open.payment.wx.facade.WxAppFacade;
import cn.daxpay.open.payment.wx.facade.WxAppView;
import cn.daxpay.open.payment.wx.facade.WxIsvAppPair;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.system.entity.config.platform.infra.PlatformUrlConfig;
import cn.daxpay.open.platform.system.service.config.infra.PlatformUrlConfigService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/// # mock 服务商支付微信应用选择测试
///
/// 微信 JSAPI 族选用商户档应用，未绑定时使用平台档应用。
/// 从策略到子应用请求校验 appId 与 openId，其他支付方式只校验服务商支付开关。
///
/// 全程 Mockito 隔离门面与子应用客户端, 不连库、不起 Spring。
@ExtendWith(MockitoExtension.class)
class MockIsvPayDualAppTest {

    private static final String MCH_NO = "M1789005525459";
    private static final String CHANNEL_MCH_NO = "MOCK-ISV-CM-001";
    private static final String SP_APP_ID = "wx-sp-app";
    private static final String SUB_APP_ID = "wx-sub-app";

    @Mock
    private MockIsvPaymentSwitchService mockIsvPaymentSwitchService;
    @Mock
    private WxAppFacade wxAppFacade;
    @Mock
    private MockChannelClient mockChannelClient;
    @Mock
    private PlatformUrlConfigService platformUrlConfigService;
    @Mock
    private MockCredentialSupport mockCredentialSupport;

    /// 服务商策略(MOCK_ISV)
    private MockIsvPayStrategy newStrategy() {
        var service = new MockPayService(mockChannelClient, platformUrlConfigService, mockCredentialSupport);
        return new MockIsvPayStrategy(service, mockIsvPaymentSwitchService, wxAppFacade);
    }

    /// 微信下单参数(方式由用例自定, 未显式指定 channelAppId)
    private NormalPayParam payParam(String method) {
        NormalPayParam payParam = new NormalPayParam();
        payParam.setMchNo(MCH_NO);
        payParam.setChannelMchNo(CHANNEL_MCH_NO);
        payParam.setCapability(method);
        payParam.setMethod(method);
        payParam.setOpenId("o-openid-1");
        payParam.setTitle("服务商单");
        payParam.setAmount(100L);
        return payParam;
    }

    private WxAppView view(AppScopeEnum scope, String wxAppId) {
        return new WxAppView(scope, 1L, wxAppId, "MINI", "secret", "应用");
    }

    /// sp(平台档) + sub(商户档) 双应用对; sub 传 null 表示未绑定商户档应用
    private WxIsvAppPair pair(String subAppId) {
        return new WxIsvAppPair(view(AppScopeEnum.PLATFORM, SP_APP_ID),
                subAppId == null ? null : view(AppScopeEnum.MERCHANT, subAppId));
    }

    @Test
    @DisplayName("非 JSAPI 方式只校验服务商支付开关")
    void nonJsapiSkipsResolve() {
        NormalPayParam payParam = payParam("wechat_qr");
        newStrategy().doBeforePay(new PayStrategyContext().setPayParam(payParam));
        verify(mockIsvPaymentSwitchService).assertPaymentEnabled();
        verifyNoInteractions(wxAppFacade);
        assertNull(payParam.getChannelAppId());
    }

    @ParameterizedTest
    @CsvSource({"wechat_jsapi, true", "wechat_mini, false", "wechat_cashier, true"})
    @DisplayName("服务商下单按商户档优先选定应用，并与买家 openId 一起传给子应用")
    void sendsSelectedAppIdAndOpenId(String method, boolean hasSubApp) {
        NormalPayParam payParam = payParam(method);
        when(wxAppFacade.resolveIsvPair(MCH_NO, CHANNEL_MCH_NO, method, null,
                ProductEnum.MOCK_ISV.getCode())).thenReturn(pair(hasSubApp ? SUB_APP_ID : null));
        PayTrade order = mock(PayTrade.class);
        when(order.getTradeNo()).thenReturn("T20261108001");
        when(order.getMchNo()).thenReturn(MCH_NO);
        when(mockCredentialSupport.build(CHANNEL_MCH_NO)).thenReturn(new MockSdkCredential());
        PlatformUrlConfig urlConfig = new PlatformUrlConfig();
        urlConfig.setBackendBaseUrl("http://127.0.0.1:9999");
        when(platformUrlConfigService.getUrlConfig()).thenReturn(urlConfig);
        MockPayResp resp = new MockPayResp();
        resp.setTradeNo("MOCK-T-1");
        resp.setComplete(Boolean.TRUE);
        resp.setPayBodyType(MockPayBodyType.URL);
        resp.setPayBody("http://127.0.0.1:10888/confirm");
        resp.setAmount(100L);
        resp.setFinishTime(OffsetDateTime.parse("2026-11-08T02:00:00Z"));
        ArgumentCaptor<MockPayReq> captor = ArgumentCaptor.forClass(MockPayReq.class);
        when(mockChannelClient.pay(captor.capture())).thenReturn(new DaxResult<>(0, resp, "ok"));
        var strategy = newStrategy();
        var ctx = new PayStrategyContext().setTrade(order).setPayParam(payParam);
        strategy.doBeforePay(ctx);
        strategy.doPay(ctx);

        verify(mockIsvPaymentSwitchService).assertPaymentEnabled();
        String expectedAppId = hasSubApp ? SUB_APP_ID : SP_APP_ID;
        assertEquals(expectedAppId, payParam.getChannelAppId());
        assertEquals(expectedAppId, captor.getValue().getAppId());
        assertEquals(payParam.getOpenId(), captor.getValue().getOpenId());
    }
}
