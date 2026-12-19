package cn.daxpay.open.channel.ums.check;

import cn.daxpay.open.channel.ums.dao.direct.UmsDirectKeyConfigManager;
import cn.daxpay.open.channel.ums.entity.direct.UmsDirectKeyConfig;
import cn.daxpay.open.payment.common.check.channel.ChannelMerchantRef;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UmsConfigCheckerTest {
    @Test
    void onlyBarcodeCanOmitCallbackKey() {
        var key = new UmsDirectKeyConfig();
        key.setChannelMchNo("ch");
        key.setMerchantNo("mid");
        key.setTerminalNo("tid");
        key.setUmsAppId("id");
        key.setAppKey("app");
        var manager = new UmsDirectKeyConfigManager() {
            @Override
            public List<UmsDirectKeyConfig> listByChannelMchNosAndSandbox(java.util.Collection<String> ids, boolean sandbox) {
                return List.of(key);
            }
        };
        var checker = new UmsConfigChecker(manager);
        var ref = new ChannelMerchantRef().setId(1L).setChannelMchNo("ch").setProduct("ums_barcode");
        assertTrue(checker.batchCheck(List.of(ref)).get(1L).isConfigured());
        ref.setProduct("ums_app");
        assertFalse(checker.batchCheck(List.of(ref)).get(1L).isConfigured());
        key.setSecretKey("secret");
        assertTrue(checker.batchCheck(List.of(ref)).get(1L).isConfigured());
        key.setAppKey("");
        ref.setProduct("ums_barcode");
        assertFalse(checker.batchCheck(List.of(ref)).get(1L).isConfigured());
    }
}
