package cn.daxpay.open.channel.lakala;

import cn.daxpay.open.channel.lakala.dao.isv.LakalaIsvKeyConfigManager;
import cn.daxpay.open.channel.lakala.entity.isv.LakalaIsvKeyConfig;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LakalaKeyBindingCheckTest {

    @Test
    void mossUsesItsOwnProductAndDoesNotRequirePlatformKeyOrSerialNumber() {
        var config = new LakalaIsvKeyConfig().setLklAppId("app").setPrivateKey("private");
        var manager = new LakalaIsvKeyConfigManager() {
            @Override
            public Optional<LakalaIsvKeyConfig> findByProductAndSandbox(String product, boolean sandbox) {
                return sandbox == "lakala_moss".equals(product) ? Optional.of(config) : Optional.empty();
            }
        };
        var channel = new LakalaChannelApp();
        var moss = channel.lakalaMossKeyBindingChecker(manager);
        var standard = channel.lakalaKeyBindingChecker(manager);
        assertFalse(moss.check().getFirst().isConfigured());
        assertTrue(moss.check(true).getFirst().isConfigured());
        assertFalse(standard.check().getFirst().isConfigured());
        config.setPublicKey("public").setMchSerialNo(" ");
        assertFalse(standard.check().getFirst().isConfigured());
        config.setMchSerialNo("serial");
        assertTrue(standard.check().getFirst().isConfigured());
        assertFalse(standard.check(true).getFirst().isConfigured());
    }
}
