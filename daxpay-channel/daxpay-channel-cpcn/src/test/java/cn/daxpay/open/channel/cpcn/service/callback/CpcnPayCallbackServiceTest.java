package cn.daxpay.open.channel.cpcn.service.callback;

import cn.daxpay.open.channel.cpcn.client.resp.CpcnCallbackParseResp;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class CpcnPayCallbackServiceTest {
    @Test
    void normalizeBeforeSettlement() {
        CpcnCallbackParseResp resp = new CpcnCallbackParseResp();
        resp.setTradeStatus("30");
        resp.setOutTradeNo("P123");
        resp.setAmount(101L);
        var data = CpcnPayCallbackService.buildCallbackData(resp);
        Assertions.assertEquals("success", data.getTradeStatus());
        Assertions.assertEquals("P123", data.getTradeNo());
        Assertions.assertEquals(101L, data.getAmount());
        resp.setTradeStatus("40");
        Assertions.assertEquals("fail", CpcnPayCallbackService.buildCallbackData(resp).getTradeStatus());
    }
}
