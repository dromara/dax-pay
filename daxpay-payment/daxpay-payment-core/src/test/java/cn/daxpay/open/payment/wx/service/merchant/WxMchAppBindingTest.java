package cn.daxpay.open.payment.wx.service.merchant;

import cn.daxpay.open.payment.auth.core.AppScopeEnum;
import cn.daxpay.open.payment.wx.dao.channel.WxChannelAppCapabilityManager;
import cn.daxpay.open.payment.wx.dao.merchant.WxMchAppManager;
import cn.daxpay.open.payment.wx.entity.merchant.WxMchApp;
import cn.daxpay.open.payment.wx.enums.WxAppTypeEnum;
import cn.daxpay.open.payment.wx.param.merchant.WxMchAppParam;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WxMchAppBindingTest {
    @Test
    void cashierUsesMiniProgram() {
        assertEquals(java.util.List.of("mini_program"), WxAppTypeEnum.resolveCompatibleAppTypes("wechat_cashier"));
    }

    @Test
    void changingTypeRequiresUnbindingFirst() {
        var apps = Mockito.mock(WxMchAppManager.class);
        var bindings = Mockito.mock(WxChannelAppCapabilityManager.class);
        var service = new WxMchAppService(apps, bindings, null);
        var app = new WxMchApp();
        app.setId(1L);
        app.setMchNo("m1");
        app.setAppType("official_account");
        Mockito.when(apps.findById(1L)).thenReturn(Optional.of(app));
        String scope = AppScopeEnum.MERCHANT.getCode();
        Mockito.when(bindings.existsByScopeAndRefId(scope, 1L)).thenReturn(true);
        var param = new WxMchAppParam();
        param.setId(1L);
        param.setWxAppId("wx1");
        param.setAppType("mini_program");
        assertThrows(BizInfoException.class, () -> service.update(param));
        assertEquals("official_account", app.getAppType());
        Mockito.verify(bindings, Mockito.never()).deleteByScopeAndRefId(scope, 1L);
    }
}
