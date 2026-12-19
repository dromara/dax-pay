package cn.daxpay.open.channel.adapay.service.direct;

import cn.daxpay.open.channel.adapay.client.credential.AdapaySdkCredential;
import cn.daxpay.open.channel.adapay.entity.direct.AdapayDirectKeyConfig;
import cn.daxpay.open.channel.adapay.strategy.pay.AdapayDirectPayStrategy;
import cn.daxpay.open.channel.adapay.strategy.product.AdapayDirectProductStrategy;
import cn.daxpay.open.payment.auth.core.AppScopeEnum;
import cn.daxpay.open.payment.merchant.dao.channel.ChannelMerchantManager;
import cn.daxpay.open.payment.merchant.entity.channel.ChannelMerchant;
import cn.daxpay.open.payment.strategy.pay.PayStrategyContext;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam;
import cn.daxpay.open.payment.wx.facade.WxAppFacade;
import cn.daxpay.open.payment.wx.facade.WxAppView;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AdapayDirectConfigAssemblerTest {

    private final AdapayDirectKeyConfigService keys = Mockito.mock(AdapayDirectKeyConfigService.class);
    private final ChannelMerchantManager merchants = Mockito.mock(ChannelMerchantManager.class);
    private final WxAppFacade apps = Mockito.mock(WxAppFacade.class);
    private final AdapayDirectConfigAssembler assembler = new AdapayDirectConfigAssembler(
            keys, merchants, apps, new AdapayDirectProductStrategy());

    @BeforeEach
    void setup() {
        Mockito.when(merchants.findByMchNoAndChannelMchNo("m", "c"))
                .thenReturn(Optional.of(new ChannelMerchant()));
        Mockito.when(keys.findByChannelMchNo("c")).thenReturn(new AdapayDirectKeyConfig()
                .setAdapayAppId("ada-app").setApiKey("key").setPrivateKey("private").setPublicKey("public"));
    }

    @Test
    void explicitOrSavedWechatAppSkipsResolutionAndKeepsAdapaySignature() {
        var context = prepare("wechat_jsapi", "wx-pinned");
        var credential = context.getChannelConfig(AdapaySdkCredential.class);
        assertEquals("wx-pinned", credential.getWxAppId());
        assertEquals("wx-pinned", context.getPayParam().getChannelAppId());
        assertEquals("ada-app", credential.getAdapayAppId());
        assertEquals("private", credential.getPrivateKey());
        Mockito.verifyNoInteractions(apps);
    }

    @Test
    void missingWechatAppUsesBindingAndWritesBackActualApp() {
        var view = new WxAppView(AppScopeEnum.MERCHANT, 1L, "wx-bound", null, null, null);
        Mockito.when(apps.resolveOptional("m", "c", "wechat_mini", null, ProductEnum.ADA_PAY.getCode()))
                .thenReturn(Optional.of(view));
        var context = prepare("wechat_mini", " ");
        assertEquals("wx-bound", context.getChannelConfig(AdapaySdkCredential.class).getWxAppId());
        assertEquals("wx-bound", context.getPayParam().getChannelAppId());
    }

    @Test
    void nonWechatAppIsNotUsedAsWechatAppOrOverwritten() {
        var context = prepare("alipay_jsapi", "ali-app");
        assertNull(context.getChannelConfig(AdapaySdkCredential.class).getWxAppId());
        assertEquals("ali-app", context.getPayParam().getChannelAppId());
        Mockito.verifyNoInteractions(apps);
    }

    @Test
    void nonPaymentCredentialOnlyNeedsAdapayKeys() {
        var credential = assembler.buildConfig("m", "c");
        assertEquals("ada-app", credential.getAdapayAppId());
        assertNull(credential.getWxAppId());
        Mockito.verifyNoInteractions(apps);
    }

    @Test
    void explicitWechatAppDoesNotBypassMerchantOwnershipCheck() {
        assertThrows(DataNotExistException.class,
                () -> assembler.buildConfig("other", "c", "wechat_mini", "wx-pinned"));
        Mockito.verifyNoInteractions(keys, apps);
    }

    private PayStrategyContext prepare(String capability, String appId) {
        var param = new NormalPayParam();
        param.setMchNo("m");
        param.setChannelMchNo("c");
        param.setCapability(capability);
        param.setChannelAppId(appId);
        var context = new PayStrategyContext().setPayParam(param);
        new AdapayDirectPayStrategy(null, assembler).doBeforePay(context);
        return context;
    }
}
