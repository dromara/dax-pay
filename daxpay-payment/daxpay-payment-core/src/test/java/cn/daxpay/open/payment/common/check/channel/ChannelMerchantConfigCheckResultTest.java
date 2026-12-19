package cn.daxpay.open.payment.common.check.channel;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ChannelMerchantConfigCheckResultTest {
    @Test
    void flagsOnlyReferencedAndRequiredButUnboundCapabilities() {
        var check = ChannelMerchantConfigCheckResult.configured();
        var used = Set.of("wechat_jsapi", "wechat_barcode", "wechat_mini");
        var required = Set.of("wechat_jsapi", "wechat_mini", "wechat_app");
        assertEquals(List.of(), check.unresolved(used, required));
        check.setUsableCapabilities(List.of("wechat_mini"));
        assertEquals(List.of("wechat_jsapi"), check.unresolved(used, required));
        assertEquals(List.of(), check.unresolved(null, required));
        assertEquals(List.of(), check.unresolved(used, null));
    }
}
