package cn.daxpay.open.payment.trade.runtime;

import cn.daxpay.open.platform.core.enums.pay.pay.CloseTypeEnum;
import cn.daxpay.open.platform.core.exception.business.UnsupportedAbilityException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TradeCapabilitiesTest {
    @Test
    void queriesAndRefundsAreIndependent() {
        assertThrows(UnsupportedAbilityException.class, () -> TradeCapabilities.requireRefund("long_pay"));
        for (String product : new String[]{"long_pay", "youzan_pay", "umf_pay"}) {
            assertTrue(TradeCapabilities.lacksPayQuery(product));
            assertTrue(TradeCapabilities.lacksRefundQuery(product));
        }
        TradeCapabilities.requireRefund("youzan_pay");
        for (String product : new String[]{"ysep_pay", "yseqt_pay", "fuyou_internet", "fuyou_h5", "sand_pay"}) {
            assertFalse(TradeCapabilities.lacksPayQuery(product));
            assertThrows(UnsupportedAbilityException.class, () -> TradeCapabilities.requireRefundQuery(product));
        }
        TradeCapabilities.requireRefundQuery("ums_app");
        TradeCapabilities.requireRefundQuery("ums_barcode");
    }

    @Test
    void localClosePreservesReasonAndLeavesOtherProductsUnchanged() {
        assertEquals(CloseTypeEnum.LOCAL_CANCEL, TradeCapabilities.recordType("youzan_pay", CloseTypeEnum.CANCEL));
        assertEquals(CloseTypeEnum.LOCAL_CLOSE, TradeCapabilities.recordType("llian_pay", CloseTypeEnum.CLOSE));
        assertEquals(CloseTypeEnum.LOCAL_TIMEOUT, TradeCapabilities.recordType("cpcn_pay", CloseTypeEnum.TIMEOUT));
        assertEquals(CloseTypeEnum.TIMEOUT, TradeCapabilities.recordType("ysep_pay", CloseTypeEnum.TIMEOUT));
        assertEquals(CloseTypeEnum.CANCEL, TradeCapabilities.recordType("wechat_pay", CloseTypeEnum.CANCEL));
    }
}
