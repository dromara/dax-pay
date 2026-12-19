package cn.daxpay.open.channel.wechat.service.isv;

import cn.daxpay.open.channel.wechat.dao.isv.WechatIsvChannelMerchantManager;
import cn.daxpay.open.channel.wechat.entity.isv.WechatIsvChannelMerchant;
import cn.daxpay.open.channel.wechat.entity.isv.WechatIsvKeyConfig;
import cn.daxpay.open.payment.auth.core.AppScopeEnum;
import cn.daxpay.open.payment.wx.facade.WxAppFacade;
import cn.daxpay.open.payment.wx.facade.WxAppView;
import cn.daxpay.open.payment.wx.facade.WxIsvAppPair;
import cn.daxpay.open.payment.wx.service.WxAppResolveService;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class WechatIsvSnapshotTest {
    private WechatIsvConfigAssembler assembler(WxAppFacade apps) {
        var merchants = new WechatIsvChannelMerchantManager() {
            @Override
            public Optional<WechatIsvChannelMerchant> findByChannelMchNo(String channelMchNo) {
                return Optional.of(new WechatIsvChannelMerchant());
            }
        };
        var keys = new WechatIsvKeyConfigService(null) {
            @Override
            public WechatIsvKeyConfig getByProductForPay(String product) {
                return new WechatIsvKeyConfig();
            }
        };
        return new WechatIsvConfigAssembler(merchants, keys, apps);
    }

    @Test
    void receiverChecksPlatformAndUsesOnlyTheBoundSubApp() {
        var assembler = assembler(new WxAppResolveService(null, null, null, null) {
            @Override
            public WxIsvAppPair resolveIsvPair(String mchNo, String channelMchNo, String capability,
                                               String channelAppId, String product) {
                assertEquals("sp", channelAppId);
                return new WxIsvAppPair(new WxAppView(AppScopeEnum.PLATFORM, 1L, "sp", null, null, null), null);
            }
        });
        var receiver = assembler.buildAllocReceiverConfig("m", "c", "sp", "wx-receiver");
        assertEquals("sp", receiver.getWxAppId());
        assertEquals("wx-receiver", receiver.getSubAppId());
        assertNull(assembler.buildAllocReceiverConfig("m", "c", "sp", "  ").getSubAppId());
    }

    @Test
    void newPaymentOnlyResolvesPlatformWhenAnAppIsProvided() {
        var assembler = assembler(new WxAppResolveService(null, null, null, null) {
            @Override
            public WxIsvAppPair resolvePaymentPair(String mchNo, String channelMchNo, String capability,
                                                   String channelAppId, boolean replay) {
                assertEquals("wechat_jsapi", capability);
                assertNull(channelAppId);
                var sp = new WxAppView(AppScopeEnum.PLATFORM, 1L, "sp", null, null, null);
                var sub = channelMchNo == null ? null : new WxAppView(AppScopeEnum.MERCHANT, 2L, "bound", null, null, null);
                return new WxIsvAppPair(sp, sub);
            }
        });
        var explicit = assembler.buildPayConfig("m", "c", "wechat_jsapi", "explicit", false);
        assertEquals("sp", explicit.getWxAppId());
        assertEquals("explicit", explicit.getSubAppId());
        assertNull(assembler.buildPayConfig("m", "c", "wechat_jsapi", "sp", false).getSubAppId());
        assertEquals("bound", assembler.buildPayConfig("m", "c", "wechat_jsapi", null, false).getSubAppId());
    }

    @Test
    void paymentAndReplayReadBothAppIdsWithoutCurrentBindings() {
        var assembler = assembler(null);
        var pinned = assembler.buildPayConfig("m", "c", "wechat_jsapi", null, false, "old-sp", "old-sub");
        assertEquals("old-sp", pinned.getWxAppId());
        assertEquals("old-sub", pinned.getSubAppId());
        var historical = assembler.buildConfig("m", "c", "wechat_jsapi", "old-sp", "old-sp", null);
        assertEquals("old-sp", historical.getWxAppId());
        assertNull(historical.getSubAppId());
    }
}
