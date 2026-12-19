package cn.daxpay.open.channel.union.service.payment.pay;

import cn.daxpay.open.channel.union.client.enums.UnionPayMethod;
import cn.daxpay.open.channel.union.client.req.UnionPayReq;
import cn.daxpay.open.channel.union.client.resp.UnionPayResp;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UnionPayServiceTest {

    @Test
    void onlyMatchingBarcodeSuccessWithQueryIdCompletes() {
        var req = new UnionPayReq();
        req.setOutTradeNo("T1");
        req.setMethod(UnionPayMethod.BARCODE);
        var resp = new UnionPayResp().setOutTradeNo("T1");
        assertFalse(UnionPayService.toPayResult(req, null).isComplete());
        assertFalse(UnionPayService.toPayResult(req, resp).isComplete());
        resp.setTradeStatus("SUCCESS");
        assertFalse(UnionPayService.toPayResult(req, resp).isComplete());
        resp.setQueryId("Q1").setTradeStatus("PROGRESS");
        assertFalse(UnionPayService.toPayResult(req, resp).isComplete());
        resp.setTradeStatus("SUCCESS");
        var completed = UnionPayService.toPayResult(req, resp);
        assertTrue(completed.isComplete());
        assertEquals("Q1", completed.getOutOrderNo());
        req.setOutTradeNo("T2");
        assertFalse(UnionPayService.toPayResult(req, resp).isComplete());
        req.setOutTradeNo("T1");
        for (var method : new UnionPayMethod[]{UnionPayMethod.QRCODE, UnionPayMethod.H5}) {
            req.setMethod(method);
            assertFalse(UnionPayService.toPayResult(req, resp).isComplete());
        }
    }
}
