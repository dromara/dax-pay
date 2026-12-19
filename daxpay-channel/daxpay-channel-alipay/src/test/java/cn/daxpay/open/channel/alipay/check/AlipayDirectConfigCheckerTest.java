package cn.daxpay.open.channel.alipay.check;

import cn.daxpay.open.channel.alipay.dao.direct.AlipayDirectAppCapabilityManager;
import cn.daxpay.open.channel.alipay.dao.direct.AlipayDirectAppKeyConfigManager;
import cn.daxpay.open.channel.alipay.dao.direct.AlipayDirectAppManager;
import cn.daxpay.open.channel.alipay.dao.direct.AlipayDirectChannelMerchantManager;
import cn.daxpay.open.channel.alipay.entity.direct.AlipayDirectApp;
import cn.daxpay.open.channel.alipay.entity.direct.AlipayDirectAppCapability;
import cn.daxpay.open.channel.alipay.entity.direct.AlipayDirectAppKeyConfig;
import cn.daxpay.open.channel.alipay.entity.direct.AlipayDirectChannelMerchant;
import cn.daxpay.open.payment.common.check.channel.ChannelMerchantRef;
import org.junit.jupiter.api.Test;

import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AlipayDirectConfigCheckerTest {

    @Test
    void checksBoundKeysIndependentlyAndUsesEachMerchantsEnvironment() {
        var merchants = new AlipayDirectChannelMerchantManager() {
            @Override
            public List<AlipayDirectChannelMerchant> listByChannelMchNos(Collection<String> nos) {
                return nos.stream().map(no -> new AlipayDirectChannelMerchant().setChannelMchNo(no)
                        .setAlipayUserId("pid")).toList();
            }
        };
        var apps = new AlipayDirectAppManager() {
            @Override
            public List<AlipayDirectApp> listByChannelMchNos(Collection<String> nos) {
                return List.of(app(1L, "prod"), app(2L, "prod"), app(3L, "sandbox"));
            }
        };
        var keys = new AlipayDirectAppKeyConfigManager() {
            @Override
            public List<AlipayDirectAppKeyConfig> listByAppIdsAndSandbox(Collection<Long> ids, boolean sandbox) {
                if (sandbox) {
                    assertEquals(List.of(3L), ids);
                    return List.of(key(3L));
                }
                assertEquals(List.of(1L, 2L), ids);
                return List.of(key(1L), key(2L).setPrivateKey(null));
            }
        };
        var bindings = new AlipayDirectAppCapabilityManager() {
            @Override
            public List<AlipayDirectAppCapability> listByChannelMchNos(Collection<String> nos) {
                return List.of(binding("prod", 1L, "alipay_pc"), binding("prod", 2L, "alipay_qr"),
                        binding("sandbox", 3L, "alipay_qr"));
            }
        };
        var checker = new AlipayDirectConfigChecker(merchants, apps, keys, bindings);
        var results = checker.batchCheck(List.of(
                new ChannelMerchantRef().setId(10L).setMchNo("M").setChannelMchNo("prod"),
                new ChannelMerchantRef().setId(11L).setMchNo("M").setChannelMchNo("sandbox").setSandbox(true)));
        var prod = results.get(10L);
        assertFalse(prod.isConfigured());
        assertEquals(List.of("privateKey"), prod.getMissingFields());
        assertEquals(List.of("alipay_pc"), prod.getUsableCapabilities());
        assertTrue(results.get(11L).isConfigured());
    }

    private static AlipayDirectApp app(long id, String no) {
        var app = new AlipayDirectApp().setChannelMchNo(no).setAppType("web_app").setAliAppId("app" + id);
        app.setId(id);
        app.setMchNo("M");
        return app;
    }

    private static AlipayDirectAppKeyConfig key(long id) {
        return new AlipayDirectAppKeyConfig().setAlipayDirectAppId(id)
                .setAlipayPublicKey("public").setPrivateKey("private");
    }

    private static AlipayDirectAppCapability binding(String no, long id, String capability) {
        return new AlipayDirectAppCapability().setChannelMchNo(no).setAlipayDirectAppId(id).setCapability(capability);
    }
}
