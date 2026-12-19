package cn.daxpay.open.channel.xingyi.service.callback;

import cn.daxpay.open.channel.xingyi.client.resp.XingyiCallbackParseResp;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class XingyiPayCallbackServiceTest {
    @Test
    void normalizeBeforeSettlement() {
        XingyiCallbackParseResp resp = new XingyiCallbackParseResp();
        resp.setTradeStatus("SUCCESS");
        resp.setOutTradeNo("P123");
        resp.setAmount(101L);
        var data = XingyiPayCallbackService.buildCallbackData(resp);
        Assertions.assertEquals("success", data.getTradeStatus());
        Assertions.assertEquals("P123", data.getTradeNo());
        Assertions.assertEquals(101L, data.getAmount());
        resp.setTradeStatus("FAIL");
        Assertions.assertNull(XingyiPayCallbackService.buildCallbackData(resp).getTradeStatus());
    }
}
