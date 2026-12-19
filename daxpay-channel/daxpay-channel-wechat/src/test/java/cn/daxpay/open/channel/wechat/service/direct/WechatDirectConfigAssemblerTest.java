package cn.daxpay.open.channel.wechat.service.direct;

import cn.daxpay.open.channel.wechat.client.credential.WechatSdkCredential;
import cn.daxpay.open.channel.wechat.dao.direct.WechatDirectChannelMerchantManager;
import cn.daxpay.open.channel.wechat.entity.direct.WechatDirectChannelMerchant;
import cn.daxpay.open.channel.wechat.entity.direct.WechatDirectKeyConfig;
import cn.daxpay.open.channel.wechat.strategy.direct.pay.WechatDirectPayStrategy;
import cn.daxpay.open.payment.auth.core.AppScopeEnum;
import cn.daxpay.open.payment.strategy.pay.PayStrategyContext;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam;
import cn.daxpay.open.payment.wx.dao.channel.WxChannelAppCapabilityManager;
import cn.daxpay.open.payment.wx.entity.channel.WxChannelAppCapability;
import cn.daxpay.open.payment.wx.facade.WxAppView;
import cn.daxpay.open.payment.wx.service.WxAppResolveService;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WechatDirectConfigAssemblerTest {

    private final WechatDirectChannelMerchantManager merchants = new WechatDirectChannelMerchantManager() {
        @Override
        public Optional<WechatDirectChannelMerchant> findByChannelMchNo(String channelMchNo) {
            assertEquals("channel", channelMchNo);
            return Optional.of(new WechatDirectChannelMerchant().setWxMchId("wx-merchant"));
        }
    };

    private final WechatDirectKeyConfigService keys = new WechatDirectKeyConfigService(null, null) {
        @Override
        public WechatDirectKeyConfig findByChannelMchNo(String channelMchNo) {
            assertEquals("channel", channelMchNo);
            return new WechatDirectKeyConfig().setCertSerialNo("serial");
        }
    };

    @Test
    void suppliedOrSavedAppIdNeedsNoAppLookup() {
        // 不提供应用解析器，确保显式指定和原单回放都不访问应用档案。
        var assembler = new WechatDirectConfigAssembler(merchants, keys, null);
        var credential = assembler.buildConfig("m", "channel", "wechat_jsapi", "wx-pinned");
        assertEquals("wx-pinned", credential.getWxAppId());
        assertEquals("wx-merchant", credential.getWxMchId());
        assertEquals("serial", credential.getCertSerialNo());
        var receiver = assembler.buildAllocReceiverConfig("m", "channel", "wx-receiver");
        assertEquals("wx-receiver", receiver.getWxAppId());
    }

    @Test
    void missingAppIdAndBindingStillRejectPayment() {
        var bindings = new WxChannelAppCapabilityManager() {
            @Override
            public Optional<WxChannelAppCapability> findByChannelMchNoAndCapability(
                    String channelMchNo, String capability) {
                return Optional.empty();
            }
        };
        var apps = new WxAppResolveService(null, null, bindings, null);
        var assembler = new WechatDirectConfigAssembler(merchants, keys, apps);
        assertThrows(BizInfoException.class, () -> assembler.buildConfig("m", "channel", "wechat_jsapi", null));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "  ")
    void blankAppIdResolvesBindingAndWritesItBack(String input) {
        var apps = new WxAppResolveService(null, null, null, null) {
            @Override
            public WxAppView resolve(String mchNo, String channelMchNo, String capability,
                                     String channelAppId, String product) {
                assertEquals("m", mchNo);
                assertEquals("channel", channelMchNo);
                assertEquals("wechat_jsapi", capability);
                assertNull(channelAppId);
                assertEquals(ProductEnum.WECHAT_PAY.getCode(), product);
                return new WxAppView(AppScopeEnum.MERCHANT, 1L, "wx-bound", null, null, null);
            }
        };
        var assembler = new WechatDirectConfigAssembler(merchants, keys, apps);
        var param = new NormalPayParam();
        param.setMchNo("m");
        param.setChannelMchNo("channel");
        param.setCapability("wechat_jsapi");
        param.setChannelAppId(input);
        var context = new PayStrategyContext().setPayParam(param);
        new WechatDirectPayStrategy(null, assembler).doBeforePay(context);
        assertEquals("wx-bound", context.getChannelConfig(WechatSdkCredential.class).getWxAppId());
        assertEquals("wx-bound", param.getChannelAppId());
    }
}
