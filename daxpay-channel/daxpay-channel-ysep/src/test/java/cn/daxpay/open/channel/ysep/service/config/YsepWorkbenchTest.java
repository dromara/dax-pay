package cn.daxpay.open.channel.ysep.service.config;

import cn.daxpay.open.channel.ysep.check.YsepCapabilityResolver;
import cn.daxpay.open.channel.ysep.check.YsepConfigChecker;
import cn.daxpay.open.channel.ysep.convert.YsepKeyConfigConvert;
import cn.daxpay.open.channel.ysep.dao.YsepKeyConfigManager;
import cn.daxpay.open.channel.ysep.entity.YsepKeyConfig;
import cn.daxpay.open.channel.ysep.param.YsepKeyConfigParam;
import cn.daxpay.open.channel.ysep.param.YsepMerchantParam;
import cn.daxpay.open.channel.ysep.strategy.merchant.YseqtChannelMerchantCleanupStrategy;
import cn.daxpay.open.channel.ysep.strategy.product.YsepPayProductStrategy;
import cn.daxpay.open.payment.common.check.channel.ChannelMerchantRef;
import cn.daxpay.open.payment.merchant.dao.channel.ChannelMerchantManager;
import cn.daxpay.open.payment.merchant.entity.channel.ChannelMerchant;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam;
import cn.daxpay.open.payment.wx.entity.channel.WxChannelAppCapability;
import cn.daxpay.open.payment.wx.entity.merchant.WxMchApp;
import cn.daxpay.open.payment.wx.facade.WxAppFacade;
import cn.daxpay.open.payment.wx.facade.WxAppView;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class YsepWorkbenchTest {

    private static YsepMerchantParam identity(String product, String businessCode) {
        return new YsepMerchantParam("m", null, "店铺", product, " sponsor ", "payee", businessCode);
    }

    @Test
    void onlyStandardProductUsesBusinessCode() {
        var config = new YsepKeyConfig();
        assertThrows(BizInfoException.class, () -> YsepMerchantService.setIdentity(config, identity("ysep_pay", " ")));
        assertThrows(BizInfoException.class, () -> YsepMerchantService.setIdentity(config, identity("wechat_pay", "01")));
        YsepMerchantService.setIdentity(config, identity("ysep_pay", "01"));
        assertEquals("01", config.getBusinessCode());
        assertEquals("sponsor", config.getSponsorMchNo());
        YsepMerchantService.setIdentity(config, identity("yseqt_pay", "01"));
        assertNull(config.getBusinessCode());
    }

    @Test
    void credentialsDoNotChangeIdentityOrOverwriteOmittedSecrets() {
        var key = new YsepKeyConfig().setChannelMchNo("c").setSponsorMchNo("a").setPayeeMchNo("b")
                .setProduct("ysep_pay").setBusinessCode("01").setMerchantCertPassword("old");
        var input = new YsepKeyConfigParam().setChannelMchNo("other").setMerchantCertPfx("new");
        YsepKeyConfigConvert.CONVERT.copy(input, key);
        assertEquals("c", key.getChannelMchNo());
        assertEquals("a", key.getSponsorMchNo());
        assertEquals("b", key.getPayeeMchNo());
        assertEquals("01", key.getBusinessCode());
        assertEquals("ysep_pay", key.getProduct());
        assertEquals("old", key.getMerchantCertPassword());
        assertEquals("new", key.getMerchantCertPfx());
        key.setYsepayPublicCert("invalid");
        assertThrows(BizInfoException.class, () -> YsepCertificateValidator.validate(key));
    }

    @Test
    void tenantAndProductMustMatchBeforeUsingCredentials() {
        var merchant = new ChannelMerchant();
        merchant.setMchNo("m");
        merchant.setProduct("yseqt_pay");
        merchant.setChannelMchNo("c");
        var merchants = new ChannelMerchantManager() {
            @Override
            public Optional<ChannelMerchant> findByChannelMchNo(String no) {
                return Optional.of(merchant);
            }
        };
        var config = new YsepKeyConfig().setProduct("yseqt_pay").setChannelMchNo("c");
        config.setMchNo("m");
        var keys = new YsepKeyConfigManager() {
            @Override
            public Optional<YsepKeyConfig> findByChannelMchNo(String no) {
                return Optional.of(config);
            }
        };
        var service = new YsepKeyConfigService(keys, merchants);
        assertEquals(config, service.findOwned("m", "c"));
        assertThrows(BizInfoException.class, () -> service.findOwned("other", "c"));
        assertThrows(BizInfoException.class, () -> service.getByChannelMchNoForPay("m", "c", ProductEnum.YSEP_PAY));
        config.setProduct("ysep_pay");
        assertThrows(BizInfoException.class, () -> service.findOwned("m", "c"));
    }

    @Test
    void checkReportsMissingIdentityAndDoesNotLeakOtherMerchant() {
        var key = new YsepKeyConfig().setChannelMchNo("c").setProduct("yseqt_pay")
                .setMerchantCertPfx("pfx").setMerchantCertPassword("password").setYsepayPublicCert("cer")
                .setSponsorMchNo("sp").setPayeeMchNo("payee");
        key.setMchNo("m");
        var manager = new YsepKeyConfigManager() {
            @Override
            public List<YsepKeyConfig> listByChannelMchNos(Collection<String> channelMchNos) {
                return List.of(key);
            }
        };
        var checker = new YsepConfigChecker(manager, new YsepCapabilityResolver(null, null, null, null, null) {
            @Override
            public Map<Long, List<String>> resolve(List<ChannelMerchantRef> refs) {
                return Map.of(1L, List.of("wechat_jsapi"));
            }
        });
        var valid = new ChannelMerchantRef().setId(1L).setChannelMchNo("c").setMchNo("m").setProduct("yseqt_pay");
        var other = new ChannelMerchantRef().setId(2L).setChannelMchNo("c").setMchNo("b").setProduct("yseqt_pay");
        var missing = new ChannelMerchantRef().setId(3L).setChannelMchNo("new").setMchNo("m").setProduct("ysep_pay");
        var result = checker.batchCheck(List.of(valid, other, missing));
        assertTrue(result.get(1L).isConfigured());
        assertEquals(List.of("wechat_jsapi"), result.get(1L).getUsableCapabilities());
        assertEquals("payee", result.get(1L).getUpstreamMchNo());
        assertFalse(result.get(2L).isConfigured());
        assertNull(result.get(2L).getUpstreamMchNo());
        assertTrue(result.get(3L).getMissingFields().contains("businessCode"));
        assertEquals(ProductEnum.YSEQT_PAY, new YseqtChannelMerchantCleanupStrategy(manager).getProduct());
    }

    @Test
    void validMerchantBindingComplementsProductDefaults() {
        var strategy = new YsepPayProductStrategy();
        var ref = new ChannelMerchantRef().setMchNo("m");
        var binding = new WxChannelAppCapability().setWxAppRefId(1L).setCapability("wechat_mini");
        binding.setMchNo("m");
        var app = new WxMchApp();
        app.setMchNo("m");
        app.setAppType("mini_program");
        app.setWxAppId("wx");
        var defaults = Set.of("wechat_jsapi");
        assertFalse(YsepCapabilityResolver.available(strategy, ref, defaults, List.of(), Map.of()).contains("wechat_mini"));
        var merged = YsepCapabilityResolver.available(strategy, ref, defaults, List.of(binding), Map.of(1L, app));
        assertTrue(merged.containsAll(List.of("wechat_jsapi", "wechat_mini", "alipay_qr")));
        app.setMchNo("other");
        assertFalse(YsepCapabilityResolver.available(strategy, ref, Set.of("wechat_mini"),
                List.of(binding), Map.of(1L, app)).contains("wechat_mini"));
    }

    @Test
    void wechatDefaultsStayWithinSelectedProduct() {
        var facade = (WxAppFacade) Proxy.newProxyInstance(WxAppFacade.class.getClassLoader(),
                new Class<?>[]{WxAppFacade.class}, (proxy, method, args) -> {
                    assertEquals("resolve", method.getName());
                    return new WxAppView(null, null, "wx-" + args[4], null, null, null);
                });
        var assembler = new YsepConfigAssembler(null, facade, new YsepPayProductStrategy());
        for (ProductEnum product : List.of(ProductEnum.YSEP_PAY, ProductEnum.YSEQT_PAY)) {
            for (String cap : List.of("wechat_jsapi", "wechat_mini", "wechat_qr")) {
                var param = new NormalPayParam();
                param.setCapability(cap);
                assembler.resolveWxAppIfRequired(param, product);
                assertEquals(cap.equals("wechat_qr") ? null : "wx-" + product.getCode(), param.getChannelAppId());
            }
        }
    }
}
