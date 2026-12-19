package cn.daxpay.open.channel.dougong;

import cn.daxpay.open.channel.dougong.check.DougongConfigChecker;
import cn.daxpay.open.channel.dougong.dao.isv.DougongIsvChannelMerchantManager;
import cn.daxpay.open.channel.dougong.dao.isv.DougongIsvKeyConfigManager;
import cn.daxpay.open.channel.dougong.entity.isv.DougongIsvChannelMerchant;
import cn.daxpay.open.channel.dougong.entity.isv.DougongIsvKeyConfig;
import cn.daxpay.open.payment.common.check.channel.ChannelMerchantRef;
import org.junit.jupiter.api.Test;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DougongKeyBindingCheckTest {

    @Test
    void ecnyAndDougongShareCredentialsAtProductAndMerchantLevel() {
        var config = new DougongIsvKeyConfig().setSysId("sys").setProductId("product")
                .setPrivateKey("private").setDgPublicKey("public");
        var manager = new DougongIsvKeyConfigManager() {
            @Override
            public Optional<DougongIsvKeyConfig> findByProduct(String product) {
                assertEquals("dougong_pay", product);
                return Optional.of(config);
            }
        };
        var bindings = new DougongIsvChannelMerchantManager() {
            @Override
            public List<DougongIsvChannelMerchant> listByChannelMchNos(Collection<String> channelMchNos) {
                return List.of(new DougongIsvChannelMerchant().setChannelMchNo("c").setMerchantNo("upstream"));
            }
        };
        var channel = new DougongChannelApp();
        var checker = new DougongConfigChecker(bindings, manager);
        var refs = List.of(new ChannelMerchantRef().setId(1L).setChannelMchNo("c").setProduct("huifu_ecny"));
        var ecny = channel.huifuEcnyKeyBindingChecker(manager);
        assertEquals("huifu_ecny", ecny.getProduct());
        assertTrue(channel.dougongKeyBindingChecker(manager).check().getFirst().isConfigured());
        assertTrue(ecny.check().getFirst().isConfigured());
        assertTrue(checker.batchCheck(refs).get(1L).isConfigured());
        config.setDgPublicKey(" ");
        assertFalse(ecny.check().getFirst().isConfigured());
        assertFalse(checker.batchCheck(refs).get(1L).isConfigured());
    }
}
