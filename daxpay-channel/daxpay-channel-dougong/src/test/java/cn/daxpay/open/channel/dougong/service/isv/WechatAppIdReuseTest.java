package cn.daxpay.open.channel.dougong.service.isv;

import cn.daxpay.open.channel.dougong.strategy.product.DougongProductStrategy;
import cn.daxpay.open.payment.merchant.dao.channel.ChannelMerchantManager;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam;
import cn.daxpay.open.payment.wx.facade.WxAppFacade;
import cn.daxpay.open.payment.wx.facade.WxAppView;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WechatAppIdReuseTest {
    private final ChannelMerchantManager merchants = Mockito.mock(ChannelMerchantManager.class);
    private final WxAppFacade apps = Mockito.mock(WxAppFacade.class);
    private final DougongIsvConfigAssembler assembler = new DougongIsvConfigAssembler(
            null, null, merchants, apps, new DougongProductStrategy());

    @Test
    void suppliedAppIdSkipsApplicationAndMerchantLookup() {
        var param = new NormalPayParam();
        param.setCapability("wechat_mini");
        param.setChannelAppId("wx-supplied");
        assembler.resolveWxAppIfRequired(param);
        assertEquals("wx-supplied", param.getChannelAppId());
        Mockito.verifyNoInteractions(merchants, apps);
    }

    @Test
    void blankAppIdStillUsesTheConfiguredBinding() {
        var param = new NormalPayParam();
        param.setMchNo("m");
        param.setChannelMchNo("c");
        param.setCapability("wechat_jsapi");
        param.setChannelAppId("  ");
        Mockito.when(apps.resolveOptional("m", "c", "wechat_jsapi", null, "dougong_pay"))
                .thenReturn(Optional.of(new WxAppView(null, 1L, "wx-bound", null, null, null)));
        assembler.resolveWxAppIfRequired(param);
        assertEquals("wx-bound", param.getChannelAppId());
    }
}
