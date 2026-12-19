package cn.daxpay.open.payment.merchant.service.channel;

import cn.daxpay.open.payment.merchant.result.channel.ChannelMerchantResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ChannelMerchantVisibilityTest {

    @Test
    void hidePlatformFieldsWithoutLosingHealthOrReferencedCapabilities() {
        var original = List.of("subMchNo", "isvAppId", "authToken", "privateKey", "mchNo", "apiKey");
        for (String product : List.of("wechat_isv", "alipay_isv", "ada_pay", "hkrt_pay", "dougong_pay",
                "leshua_pay", "vbill_pay", "unknown", "wechat_pay", "alipay", "douyin_pay")) {
            var row = new ChannelMerchantResult().setProduct(product).setConfigStatus("alert")
                    .setMissingFields(original).setUnresolvedCapabilities(List.of("wechat_jsapi"));
            ChannelMerchantVisibility.forMerchant(row);
            var expected = switch (product) {
                case "wechat_isv" -> List.of("subMchNo");
                case "alipay_isv" -> List.of("authToken", "mchNo");
                case "wechat_pay", "alipay", "douyin_pay" -> original;
                default -> List.of();
            };
            assertEquals(expected, row.getMissingFields(), product);
            assertEquals("alert", row.getConfigStatus());
            assertEquals(List.of("wechat_jsapi"), row.getUnresolvedCapabilities());
        }
    }

    @Test
    void uncheckedAndOptionalCapabilitiesRemainDistinct() {
        var row = new ChannelMerchantResult();
        ChannelMerchantVisibility.forMerchant(row);
        assertNull(row.getConfigStatus());
        for (String status : List.of("hint", "pass")) {
            row.setConfigStatus(status);
            ChannelMerchantVisibility.forMerchant(row);
            assertEquals(status, row.getConfigStatus());
        }
    }
}
