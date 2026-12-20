package cn.daxpay.open.payment.trade.runtime.service.pay.gateway;

import cn.daxpay.open.payment.merchant.service.channel.UnsettledBusinessGuard;
import cn.daxpay.open.payment.trade.runtime.service.pay.common.PayOrderGuard;

import cn.daxpay.open.payment.auth.UnifiedAuthService;
import cn.daxpay.open.payment.auth.core.AppScopeEnum;
import cn.daxpay.open.payment.merchant.dao.gateway.GatewayCashierItemManager;
import cn.daxpay.open.payment.merchant.entity.gateway.GatewayCashierItem;
import cn.daxpay.open.payment.merchant.enums.ClientEnvEnum;
import cn.daxpay.open.payment.merchant.service.gateway.GatewayPayConfigResolveService;
import cn.daxpay.open.payment.merchant.service.store.MchStoreInfoService;
import cn.daxpay.open.payment.route.service.runtime.PayRouteService;
import cn.daxpay.open.payment.testsupport.JacksonTestSupport;
import cn.daxpay.open.payment.trade.enums.GatewayOrderStatusEnum;
import cn.daxpay.open.payment.trade.enums.GatewayPayTypeEnum;
import cn.daxpay.open.payment.trade.order.dao.GatewayPayOrderManager;
import cn.daxpay.open.payment.trade.order.entity.GatewayPayOrder;
import cn.daxpay.open.payment.trade.runtime.service.pay.gateway.support.GatewayRoutePinStore;
import cn.daxpay.open.payment.trade.runtime.service.pay.normal.NormalPayAssistService;
import cn.daxpay.open.payment.unipay.param.assist.GenerateAuthUrlParam;
import cn.daxpay.open.payment.unipay.param.gateway.GatewayAuthUrlParam;
import cn.daxpay.open.payment.unipay.param.gateway.GatewayPrePayParam;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam;
import cn.daxpay.open.payment.wx.facade.WxAppFacade;
import cn.daxpay.open.payment.wx.facade.WxAppView;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.daxpay.open.platform.common.artemis.service.ArtemisTemplateService;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.system.entity.config.platform.infra.PlatformUrlConfig;
import cn.daxpay.open.platform.system.service.config.infra.PlatformUrlConfigService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class GatewayChannelAppTest {

    @Test
    void prePayPersistsChannelAppAndRejectsSwitchOnRetry() {
        JacksonTestSupport.init();
        var orders = mock(GatewayPayOrderManager.class);
        var urls = mock(PlatformUrlConfigService.class);
        var url = mock(PlatformUrlConfig.class);
        when(urls.getUrlConfig()).thenReturn(url);
        when(url.getPaymentGatewayBaseUrl()).thenReturn("https://gateway.example.test");
        var pay = mock(NormalPayAssistService.class);
        when(pay.getExpiredTime(null)).thenReturn(OffsetDateTime.now(ZoneOffset.UTC).plusMinutes(10));
        var service = new GatewayPayAssistService(mock(UnsettledBusinessGuard.class),
                mock(PayOrderGuard.class), orders, null, urls, mock(ArtemisTemplateService.class),
                null, pay, mock(MchStoreInfoService.class), null);
        var param = new GatewayPrePayParam();
        param.setMchNo("M1");
        param.setAppId("A1");
        param.setBizOrderNo("B1");
        param.setAmount(102L);
        param.setChannelAppId("wx-first");
        var type = GatewayPayTypeEnum.AGGREGATE;
        var first = service.doPrePay(param, type);
        var saved = ArgumentCaptor.forClass(GatewayPayOrder.class);
        verify(orders).save(saved.capture());
        assertEquals("wx-first", saved.getValue().getChannelAppId());
        assertEquals("wx-first", saved.getValue().getRequestChannelAppId());
        // 通道回填了另一实际签名应用，重入仍按原始请求校验。
        saved.getValue().setChannelAppId("signer");
        assertEquals("wx-first", saved.getValue().getRequestChannelAppId());
        when(orders.findByBizOrderNoAndMch("B1", "M1")).thenReturn(Optional.of(saved.getValue()));

        assertEquals(first.getOrderNo(), service.doPrePay(param, type).getOrderNo());
        param.setChannelAppId(null);
        assertEquals(first.getH5Url(), service.doPrePay(param, type).getH5Url());
        param.setChannelAppId("wx-other");
        var error = assertThrows(BizInfoException.class, () -> service.doPrePay(param, type));
        assertEquals("pay.error.gateway.channelAppMismatch", error.getMessage());
        assertEquals("signer", saved.getValue().getChannelAppId());
        verify(orders).save(any(GatewayPayOrder.class));
    }

    @ParameterizedTest
    @EnumSource(value = GatewayPayTypeEnum.class, names = {"AGGREGATE", "CASHIER"})
    void firstWechatAuthUsesThePreOrderChannelApp(GatewayPayTypeEnum type) {
        var assist = mock(GatewayPayAssistService.class);
        var auth = mock(UnifiedAuthService.class);
        var config = mock(GatewayPayConfigResolveService.class);
        var route = mock(PayRouteService.class);
        var items = mock(GatewayCashierItemManager.class);
        var wx = mock(WxAppFacade.class);
        var service = new GatewayAuthService(assist, auth, config, route, items, wx, null, mock(GatewayRoutePinStore.class));
        var order = new GatewayPayOrder();
        order.setOrderNo("G1");
        order.setAppId("A1");
        order.setMchNo("M1");
        order.setStatus(GatewayOrderStatusEnum.WAIT_PAY.getCode());
        order.setGatewayType(type.getCode());
        order.setRequestChannelAppId("wx-first");
        order.setExpiredTime(OffsetDateTime.now(ZoneOffset.UTC).plusMinutes(10));
        when(assist.getOrderAndCheck("G1")).thenReturn(order);
        var param = new GatewayAuthUrlParam();
        param.setOrderNo("G1");
        param.setAuthType("wechat");
        param.setClientEnv("wechat");
        if (type == GatewayPayTypeEnum.CASHIER) {
            var item = new GatewayCashierItem();
            item.setAppId("A1");
            item.setCashierType("h5");
            item.setClientEnv("wechat");
            item.setMethod("wechat_jsapi");
            item.setResolveMode("method");
            when(items.findById(1L)).thenReturn(Optional.of(item));
            param.setItemId(1L);
            param.setCashierType("h5");
        } else {
            when(config.resolveRequired(eq("A1"), eq(ClientEnvEnum.WECHAT), any()))
                    .thenReturn(new GatewayPayConfigResolveService.Resolved("wechat_jsapi", null, null));
        }
        doAnswer(invocation -> {
            NormalPayParam pay = invocation.getArgument(0);
            pay.setChannelMchNo("C1");
            pay.setCapability("wechat_jsapi");
            pay.setProduct("wechat_direct");
            return null;
        }).when(route).resolve(any(NormalPayParam.class));
        when(wx.resolve("M1", "C1", "wechat_jsapi", "wx-first", "wechat_direct"))
                .thenReturn(new WxAppView(AppScopeEnum.MERCHANT, 23L, "wx-first", "web_app", null, null));
        service.generateAuthUrl(param);

        var generated = ArgumentCaptor.forClass(GenerateAuthUrlParam.class);
        verify(auth).generateAuthUrl(generated.capture());
        assertEquals(23L, generated.getValue().getAppRefId());
        assertEquals(AppScopeEnum.MERCHANT.getCode(), generated.getValue().getAppScope());
    }

    @Test
    void missingRequestNeverInheritsTheSigner() {
        var order = new GatewayPayOrder();
        order.setChannelAppId("legacy");
        assertNull(order.getRequestChannelAppId());
        order.setRequestChannelAppId("");
        assertEquals("", order.getRequestChannelAppId());
    }

    @Test
    void payingWechatIsvAuthUsesLockedPlatformAndRejectsUnregisteredSubApp() {
        var assist = mock(GatewayPayAssistService.class);
        var auth = mock(UnifiedAuthService.class);
        var wx = mock(WxAppFacade.class);
        var service = new GatewayAuthService(assist, auth, null, null, null, wx, null, null);
        var order = new GatewayPayOrder();
        order.setOrderNo("G1");
        order.setMchNo("M1");
        order.setStatus(GatewayOrderStatusEnum.PAYING.getCode());
        order.setProduct("wechat_isv");
        order.setCapability("wechat_jsapi");
        order.setChannelMchNo("C1");
        order.setChannelAppId("sp");
        when(assist.getOrderAndCheck("G1")).thenReturn(order);
        var param = new GatewayAuthUrlParam();
        param.setOrderNo("G1");
        param.setAuthType("wechat");
        // 原单实际应用不能证明它是服务商应用，丢失签名身份时不允许重新解析。
        assertThrows(BizInfoException.class, () -> service.generateAuthUrl(param));
        order.setSubAppId("sp");
        assertThrows(BizInfoException.class, () -> service.generateAuthUrl(param));
        verifyNoInteractions(auth, wx);

        order.setSpAppId("sp");
        order.setSubAppId(null);
        var sp = new WxAppView(AppScopeEnum.PLATFORM, 11L, "sp", "web_app", null, null);
        when(wx.resolveSnapshotPayer("M1", "sp", null)).thenReturn(sp);
        service.generateAuthUrl(param);
        var generated = ArgumentCaptor.forClass(GenerateAuthUrlParam.class);
        verify(auth).generateAuthUrl(generated.capture());
        assertEquals(11L, generated.getValue().getAppRefId());
        assertEquals(AppScopeEnum.PLATFORM.getCode(), generated.getValue().getAppScope());

        order.setChannelAppId("unknown");
        order.setSubAppId("unknown");
        var unknown = new WxAppView(AppScopeEnum.MERCHANT, null, "unknown", null, null, null);
        when(wx.resolveSnapshotPayer("M1", "sp", "unknown")).thenReturn(unknown);
        assertThrows(DataNotExistException.class, () -> service.generateAuthUrl(param));
        verify(auth).generateAuthUrl(any());
    }
}
