package cn.daxpay.open.payment.common.result;

import cn.daxpay.open.platform.core.exception.ChannelResultUnknownException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class DaxResultTest {
    @Test
    void onlyUnknownResultDefersSettlement() {
        new DaxResult<>(0, "ok").throwIfChannelResultUnknown();
        new DaxResult<>(10003, "rejected").throwIfChannelResultUnknown();
        var result = new DaxResult<>(10009, "timeout");
        var ex = Assertions.assertThrows(ChannelResultUnknownException.class, result::throwIfChannelResultUnknown);
        Assertions.assertEquals("timeout", ex.getCause().getMessage());
    }
}
