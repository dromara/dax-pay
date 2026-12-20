package cn.daxpay.open.payment.wx.service;

import cn.daxpay.open.payment.auth.core.AppScopeEnum;
import cn.daxpay.open.payment.wx.dao.channel.WxChannelAppCapabilityManager;
import cn.daxpay.open.payment.wx.dao.merchant.WxMchAppManager;
import cn.daxpay.open.payment.wx.dao.platform.WxPlatformAppCapabilityManager;
import cn.daxpay.open.payment.wx.dao.platform.WxPlatformAppManager;
import cn.daxpay.open.payment.wx.entity.channel.WxChannelAppCapability;
import cn.daxpay.open.payment.wx.entity.merchant.WxMchApp;
import cn.daxpay.open.payment.wx.entity.platform.WxPlatformApp;
import cn.daxpay.open.payment.wx.entity.platform.WxPlatformAppCapability;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WxAppResolveServiceTest {

    private final WxChannelAppCapabilityManager bindings = Mockito.mock(WxChannelAppCapabilityManager.class);
    private final WxPlatformAppCapabilityManager defaults = Mockito.mock(WxPlatformAppCapabilityManager.class);
    private final WxPlatformAppManager apps = Mockito.mock(WxPlatformAppManager.class);
    private final WxMchAppManager merchants = Mockito.mock(WxMchAppManager.class);
    private final WxAppResolveService service = new WxAppResolveService(apps, merchants,
            bindings, defaults);

    @Test
    void snapshotRetainsOriginalRoleEvenForSameAppId() {
        var sp = new WxPlatformApp().setWxAppId("same");
        sp.setId(1L);
        var sub = new cn.daxpay.open.payment.wx.entity.merchant.WxMchApp();
        sub.setWxAppId("same");
        sub.setId(2L);
        Mockito.when(apps.findByWxAppId("same")).thenReturn(Optional.of(sp));
        Mockito.when(merchants.findByMchNoAndWxAppId("m", "same")).thenReturn(Optional.of(sub));
        assertEquals(1L, service.resolveSnapshotPayer("m", "same", null).id());
        assertEquals(2L, service.resolveSnapshotPayer("m", "same", "same").id());
        Mockito.verifyNoInteractions(bindings, defaults);
    }

    @Test
    void singleAndIsvUseProductDefaultWhenMerchantBindingIsMissing() {
        var app = new WxPlatformApp().setWxAppId("wx-default");
        app.setId(1L);
        Mockito.when(defaults.findByProductAndCapability("wechat_isv", "jsapi"))
                .thenReturn(Optional.of(new WxPlatformAppCapability().setWxPlatformAppId(1L)));
        Mockito.when(apps.findById(1L)).thenReturn(Optional.of(app));

        var single = service.resolve("m", "c", "jsapi", null, "wechat_isv");
        var pair = service.resolveIsvPair("m", "c", "jsapi", null, "wechat_isv");
        assertEquals("wx-default", single.wxAppId());
        assertEquals("wx-default", pair.platform().wxAppId());
        assertNull(pair.merchant());
        Mockito.verify(bindings, Mockito.times(2)).findByChannelMchNoAndCapability("c", "jsapi");
        Mockito.verifyNoMoreInteractions(bindings);
    }

    @Test
    void sameReferenceIdUsesMerchantBindingAndSeparateProductDefault() {
        var sp = new WxPlatformApp().setWxAppId("sp");
        sp.setId(1L);
        var sub = new WxMchApp().setWxAppId("sub");
        sub.setId(1L);
        sub.setMchNo("m");
        Mockito.when(bindings.findByChannelMchNoAndCapability("c", "wechat_jsapi"))
                .thenReturn(Optional.of(new WxChannelAppCapability().setWxAppRefId(1L)));
        Mockito.when(defaults.findByProductAndCapability("wechat_isv", "wechat_jsapi"))
                .thenReturn(Optional.of(new WxPlatformAppCapability().setWxPlatformAppId(1L)));
        Mockito.when(apps.findById(1L)).thenReturn(Optional.of(sp));
        Mockito.when(merchants.findById(1L)).thenReturn(Optional.of(sub));
        var pair = service.resolveIsvPair("m", "c", "wechat_jsapi", null, "wechat_isv");
        assertEquals("sp", pair.platform().wxAppId());
        assertEquals("sub", pair.merchant().wxAppId());
        assertEquals(AppScopeEnum.MERCHANT, service.resolve("m", "c", "wechat_jsapi", null, "wechat_pay").scope());
    }

    @Test
    void directPaymentNeverInheritsPlatformApp() {
        assertTrue(service.resolveOptional("m", "c", "jsapi", null, ProductEnum.WECHAT_PAY.getCode()).isEmpty());
        Mockito.verifyNoInteractions(defaults, apps);
    }

    @Test
    void newPaymentCanResolveOnlyThePlatformWithoutLoadingAnySubApp() {
        Mockito.when(defaults.findByProductAndCapability("wechat_isv", "wechat_jsapi"))
                .thenReturn(Optional.of(new WxPlatformAppCapability().setWxPlatformAppId(1L)));
        Mockito.when(apps.findById(1L)).thenReturn(Optional.of(new WxPlatformApp().setWxAppId("sp")));
        var pair = service.resolvePaymentPair("m", null, "wechat_jsapi", null);
        assertEquals("sp", pair.platform().wxAppId());
        assertNull(pair.merchant());
        Mockito.verifyNoInteractions(bindings, merchants);
    }

    @Test
    void explicitPlatformNeverInheritsSubBinding() {
        var app = new WxPlatformApp().setWxAppId("sp");
        app.setId(1L);
        Mockito.when(defaults.findByProductAndCapability("wechat_isv", "jsapi"))
                .thenReturn(Optional.of(new WxPlatformAppCapability().setWxPlatformAppId(1L)));
        Mockito.when(apps.findById(1L)).thenReturn(Optional.of(app));
        var current = service.resolvePaymentPair("m", "c", "jsapi", "sp");
        assertEquals("sp", current.platform().wxAppId());
        assertNull(current.merchant());

        Mockito.verifyNoInteractions(bindings, merchants);
    }

    @Test
    void removedSnapshotPayerNeverFallsBackToNewBindingsOrAnotherRole() {
        assertThrows(DataNotExistException.class, () -> service.resolveSnapshotPayer("m", "old-sp", null));
        assertThrows(DataNotExistException.class, () -> service.resolveSnapshotPayer("m", "old-sp", "old-sub"));
        Mockito.verify(apps).findByWxAppId("old-sp");
        Mockito.verify(merchants).findByMchNoAndWxAppId("m", "old-sub");
        Mockito.verifyNoMoreInteractions(apps, merchants);
        Mockito.verifyNoInteractions(bindings, defaults);
    }

    @Test
    void unregisteredSubAppCanPayButCannotReplacePlatform() {
        var app = new WxPlatformApp().setWxAppId("sp");
        app.setId(1L);
        Mockito.when(defaults.findByProductAndCapability("wechat_isv", "jsapi"))
                .thenReturn(Optional.of(new WxPlatformAppCapability().setWxPlatformAppId(1L)));
        Mockito.when(apps.findById(1L)).thenReturn(Optional.of(app));
        var pair = service.resolvePaymentPair("m", "c", "jsapi", "sub");
        assertEquals("sp", pair.platform().wxAppId());
        assertEquals("sub", pair.merchant().wxAppId());
        assertNull(pair.merchant().id());
        Mockito.verifyNoInteractions(bindings);
    }
}
