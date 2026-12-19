package cn.daxpay.open.channel.duolabao.service.callback;

import cn.daxpay.open.channel.duolabao.client.resp.DuolabaoCallbackParseResp;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class DuolabaoPayCallbackServiceTest {
    @Test
    void normalizeBeforeSettlement() {
        DuolabaoCallbackParseResp resp = new DuolabaoCallbackParseResp();
        resp.setTradeStatus("SUCCESS");
        resp.setOutTradeNo("P123");
        resp.setAmount(101L);
        var data = DuolabaoPayCallbackService.buildCallbackData(resp);
        Assertions.assertEquals("success", data.getTradeStatus());
        Assertions.assertEquals("P123", data.getTradeNo());
        Assertions.assertEquals(101L, data.getAmount());
        resp.setTradeStatus("FAIL");
        Assertions.assertNull(DuolabaoPayCallbackService.buildCallbackData(resp).getTradeStatus());
    }
}
