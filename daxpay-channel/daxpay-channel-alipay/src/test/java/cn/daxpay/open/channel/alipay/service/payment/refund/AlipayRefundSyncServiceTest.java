package cn.daxpay.open.channel.alipay.service.payment.refund;

import cn.daxpay.open.channel.alipay.client.resp.AlipayRefundSyncResp;
import cn.daxpay.open.payment.trade.enums.RefundOrderStatusEnum;
import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AlipayRefundSyncServiceTest {
    private final RefundOrder order = new RefundOrder().setTradeNo("P").setOutOrderNo("A")
            .setRelationOrderNo("R1").setAmount(100L);

    @Test
    void firstQueryChecksRefundAndBothPaymentReferences() {
        var resp = new AlipayRefundSyncResp();
        resp.setRefundStatus("REFUND_SUCCESS");
        resp.setRefundAmount(100L);
        resp.setTradeNo("A");
        resp.setOutTradeNo("P");
        assertFalse(AlipayRefundSyncService.toSyncResult(order, null).isSyncSuccess());
        assertFalse(AlipayRefundSyncService.toSyncResult(order, resp).isSyncSuccess());
        resp.setOutRequestNo("R2");
        assertFalse(AlipayRefundSyncService.toSyncResult(order, resp).isSyncSuccess());
        resp.setOutRequestNo("R1");
        resp.setOutTradeNo("P2");
        assertFalse(AlipayRefundSyncService.toSyncResult(order, resp).isSyncSuccess());
        resp.setOutTradeNo("P");
        resp.setTradeNo("A2");
        assertFalse(AlipayRefundSyncService.toSyncResult(order, resp).isSyncSuccess());
        resp.setTradeNo("A");
        var result = AlipayRefundSyncService.toSyncResult(order, resp);
        assertTrue(result.isSyncSuccess());
        assertEquals(RefundOrderStatusEnum.SUCCESS, result.getStatus());
        assertEquals("R1", result.getOutRefundNo());
        resp.setRefundStatus(null);
        assertEquals(RefundOrderStatusEnum.PROGRESS, AlipayRefundSyncService.toSyncResult(order, resp).getStatus());
        resp.setSubCode("QUERY_FAILED");
        assertFalse(AlipayRefundSyncService.toSyncResult(order, resp).isSyncSuccess());
    }
}
