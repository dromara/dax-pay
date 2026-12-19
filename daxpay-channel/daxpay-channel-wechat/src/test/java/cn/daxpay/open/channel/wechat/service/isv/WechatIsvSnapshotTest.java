package cn.daxpay.open.channel.wechat.service.isv;

import cn.daxpay.open.channel.wechat.dao.isv.WechatIsvChannelMerchantManager;
import cn.daxpay.open.channel.wechat.entity.isv.WechatIsvChannelMerchant;
import cn.daxpay.open.channel.wechat.entity.isv.WechatIsvKeyConfig;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class WechatIsvSnapshotTest {
    @Test
    void paymentAndReplayReadBothAppIdsWithoutCurrentBindings() {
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
        var assembler = new WechatIsvConfigAssembler(merchants, keys, null);
        var pinned = assembler.buildPayConfig("m", "c", "wechat_jsapi", null, false, "old-sp", "old-sub");
        assertEquals("old-sp", pinned.getWxAppId());
        assertEquals("old-sub", pinned.getSubAppId());
        var historical = assembler.buildConfig("m", "c", "wechat_jsapi", "old-sp", "old-sp", null);
        assertEquals("old-sp", historical.getWxAppId());
        assertNull(historical.getSubAppId());
    }
}
