package cn.daxpay.open.payment.douyin.service;

import cn.daxpay.open.payment.douyin.dao.channel.DyChannelAppCapabilityManager;
import cn.daxpay.open.payment.douyin.dao.merchant.DyMchAppManager;
import cn.daxpay.open.payment.douyin.dao.platform.DyPlatformAppManager;
import cn.daxpay.open.payment.douyin.entity.merchant.DyMchApp;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;

class DyAppResolveServiceBindingTest {
    private final DyMchAppManager apps = mock(DyMchAppManager.class);
    private final DyPlatformAppManager platform = mock(DyPlatformAppManager.class);
    private final DyChannelAppCapabilityManager bindings = mock(DyChannelAppCapabilityManager.class);
    private final DyAppResolveService service = new DyAppResolveService(platform, apps, bindings);

    @Test
    void unboundPaymentDoesNotPickFirstWebsite() {
        assertThrows(BizInfoException.class, () -> service.resolvePaymentWebApp("M", "C", "douyin_jsapi", null));
        verifyNoInteractions(apps, platform);
    }

    @Test
    void directPaymentAcceptsExplicitAppWithoutRelaxingWebsiteAuth() {
        var app = service.resolveDirectPayment("M", "C", "douyin_jsapi", "external");
        assertEquals("external", app.douyinAppId());
        assertNull(app.id());
        assertNull(app.appSecret());
        verifyNoInteractions(apps, platform, bindings);
        assertThrows(BizInfoException.class, () -> service.resolvePaymentWebApp("M", "C", "douyin_jsapi", "external"));
        verifyNoInteractions(platform, bindings);
    }

    @Test
    void explicitWebsiteMustMatchMerchantAndAppType() {
        var app = new DyMchApp();
        app.setId(31L);
        app.setAppType("web_app");
        when(apps.findByMchNoAndDouyinAppId("M", "A")).thenReturn(Optional.of(app));
        assertEquals(31L, service.resolvePaymentWebApp("M", "C", "douyin_jsapi", "A").id());
        app.setAppType("mini_program");
        assertThrows(BizInfoException.class, () -> service.resolvePaymentWebApp("M", "C", "douyin_jsapi", "A"));
        verifyNoInteractions(platform, bindings);
    }
}
