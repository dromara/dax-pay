package cn.daxpay.open.channel.alipay.code;

import cn.daxpay.open.channel.alipay.param.isv.AlipayIsvQrProductCodeUpdateParam;
import cn.daxpay.open.channel.alipay.service.isv.AlipayIsvChannelMerchantService;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AlipayQrProductCodeTest {

    @Test
    void omittedAndClearedProductKeepTheDefaultPrecreateBehavior() {
        assertTrue(AlipayQrProductCode.isValid(null));
        assertNull(AlipayQrProductCode.normalize(null));
        for (String blank : new String[]{"", "  "}) {
            assertTrue(AlipayQrProductCode.isValid(blank));
            assertNull(AlipayQrProductCode.normalize(blank));
        }
        assertTrue(AlipayQrProductCode.isValid("QR_CODE_OFFLINE"));
        assertEquals("QR_CODE_OFFLINE", AlipayQrProductCode.normalize("QR_CODE_OFFLINE"));
    }

    @Test
    void unsupportedProductIsRejectedBeforeWritingMerchantConfig() {
        var service = new AlipayIsvChannelMerchantService(null, null, null, null);
        for (String code : new String[]{"QUICK_WAP_WAY", "qr_code_offline", "QR_CODE_OFFLINE "}) {
            assertFalse(AlipayQrProductCode.isValid(code));
            var request = new AlipayIsvQrProductCodeUpdateParam("C1", code);
            var error = assertThrows(BizInfoException.class, () -> service.updateQrProductCode(request));
            assertEquals("error.channel.alipay.invalidQrProductCode", error.getMessage());
        }
    }
}
