package cn.daxpay.open.payment.trade.runtime.service.pay.gateway;

import cn.daxpay.open.payment.auth.UnifiedAuthService;
import cn.daxpay.open.payment.auth.core.AppScopeEnum;
import cn.daxpay.open.payment.merchant.service.gateway.GatewayPayConfigResolveService;
import cn.daxpay.open.payment.route.service.model.RouteSnapshot;
import cn.daxpay.open.payment.route.service.runtime.PayRouteService;
import cn.daxpay.open.payment.trade.order.entity.GatewayPayOrder;
import cn.daxpay.open.payment.trade.runtime.service.pay.gateway.support.GatewayRoutePinStore;
import cn.daxpay.open.payment.unipay.param.assist.GenerateAuthUrlParam;
import cn.daxpay.open.payment.unipay.param.gateway.GatewayAuthUrlParam;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam;
import cn.daxpay.open.payment.wx.facade.WxAppFacade;
import cn.daxpay.open.payment.wx.facade.WxAppView;
import cn.daxpay.open.payment.wx.facade.WxIsvAppPair;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class GatewayWechatSnapshotTest {
    @Test
    void legacyPinJsonReadsAsRouteOnly() {
        var json = new tools.jackson.databind.ObjectMapper();
        var route = json.readValue("""
                {"channelMchNo":"C1","capability":"wechat_jsapi"}
                """, RouteSnapshot.class);
        assertEquals(new RouteSnapshot("C1", "wechat_jsapi", null, null), route);
        var spOnly = new RouteSnapshot("C1", "wechat_jsapi", "sp", null);
        assertEquals(spOnly, json.readValue(json.writeValueAsString(spOnly), RouteSnapshot.class));
    }

    @Test
    void authPinsBothApplicationsAndReusesThemBeforeAndAfterPayment() {
        var assist = mock(GatewayPayAssistService.class);
        var auth = mock(UnifiedAuthService.class);
        var wx = mock(WxAppFacade.class);
        var config = mock(GatewayPayConfigResolveService.class);
        var routes = mock(PayRouteService.class);
        var pins = mock(GatewayRoutePinStore.class);
        var service = new GatewayAuthService(assist, auth, config, routes, null, wx, null, pins);
        var order = new GatewayPayOrder();
        order.setOrderNo("G1");
        order.setMchNo("M1");
        order.setAppId("A1");
        order.setStatus("wait_pay");
        order.setGatewayType("aggregate");
        order.setRequestChannelAppId("sub");
        when(assist.getOrderAndCheck("G1")).thenReturn(order);
        when(config.resolveRequired(eq("A1"), any(), any()))
                .thenReturn(new GatewayPayConfigResolveService.Resolved("wechat_jsapi", "C1", "wechat_jsapi"));
        var snapshot = new RouteSnapshot("C1", "wechat_jsapi", "sp", "sub");
        when(pins.get("G1", "wechat_jsapi")).thenReturn(Optional.empty()).thenReturn(Optional.of(snapshot));
        org.mockito.stubbing.Answer<Void> route = invocation -> {
            NormalPayParam arg = invocation.getArgument(0);
            arg.setProduct("wechat_isv");
            return null;
        };
        doAnswer(route).when(routes).resolve(any(NormalPayParam.class));
        doAnswer(route).when(routes).resolve(any(NormalPayParam.class), eq(snapshot));
        var param = new GatewayAuthUrlParam();
        param.setOrderNo("G1");
        param.setAuthType("wechat");
        param.setClientEnv("wechat");
        var sp = new WxAppView(AppScopeEnum.PLATFORM, 1L, "sp", "web_app", null, null);
        var sub = new WxAppView(AppScopeEnum.MERCHANT, 2L, "sub", "web_app", null, null);
        when(wx.resolvePaymentPair("M1", "C1", "wechat_jsapi", "sub", false))
                .thenReturn(new WxIsvAppPair(sp, sub));
        when(wx.resolveSnapshotPayer("M1", "sp", "sub")).thenReturn(sub);
        service.generateAuthUrl(param);
        verify(pins).put(eq("G1"), eq("wechat_jsapi"), eq(snapshot), any());
        service.generateAuthUrl(param);
        order.setStatus("paying");
        order.setProduct("wechat_isv");
        order.setChannelMchNo("C1");
        order.setCapability("wechat_jsapi");
        order.setSpAppId("sp");
        order.setSubAppId("sub");
        order.setChannelAppId("sub");
        service.generateAuthUrl(param);
        verify(wx, times(2)).resolveSnapshotPayer("M1", "sp", "sub");
        var generated = ArgumentCaptor.forClass(GenerateAuthUrlParam.class);
        verify(auth, times(3)).generateAuthUrl(generated.capture());
        for (var value : generated.getAllValues()) {
            assertEquals(2L, value.getAppRefId());
            assertEquals(AppScopeEnum.MERCHANT.getCode(), value.getAppScope());
        }

        // 支付中仅有 sp 的订单，即使新绑定了子商户应用也只能使用原平台档。
        order.setChannelAppId("sp");
        order.setSubAppId(null);
        when(wx.resolveSnapshotPayer("M1", "sp", null)).thenReturn(sp);
        service.generateAuthUrl(param);
        verify(auth, times(4)).generateAuthUrl(generated.capture());
        assertEquals(1L, generated.getValue().getAppRefId());
        assertEquals(AppScopeEnum.PLATFORM.getCode(), generated.getValue().getAppScope());
    }
}
