package cn.daxpay.open.payment.trade.notice.service;

import cn.daxpay.open.payment.common.json.UnipayJson;
import cn.daxpay.open.payment.trade.notice.command.NoticeDispatchCommand;
import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import cn.daxpay.open.platform.core.enums.pay.notice.NoticeEventEnum;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class TradeNoticeBridgeTest {

    @ParameterizedTest
    @CsvSource({"REFUND_SUCCESS, success", "REFUND_FAIL, fail", "REFUND_CLOSE, close"})
    void refundSnapshotExcludesInternalFields(NoticeEventEnum event, String status) {
        var dispatcher = mock(NoticeDispatcher.class);
        var mapper = new ObjectMapper();
        var bridge = new TradeNoticeBridge(dispatcher, null, null, null, new UnipayJson(mapper));
        var order = new RefundOrder().setRefundNo("R001").setTradeNo("T001").setStatus(status)
                .setAmount(1234L).setChannelAppId("internal").setClientIp("192.0.2.1");

        bridge.dispatchRefund(order, event);

        var capture = ArgumentCaptor.forClass(NoticeDispatchCommand.class);
        verify(dispatcher).dispatch(capture.capture());
        assertEquals(event.getCode(), capture.getValue().getEvent());
        var snapshot = mapper.readTree(capture.getValue().getContentOrRef());
        assertEquals("R001", snapshot.get("refundNo").asString());
        assertEquals("T001", snapshot.get("tradeNo").asString());
        assertEquals(status, snapshot.get("status").asString());
        assertEquals(1234L, snapshot.get("amount").asLong());
        assertFalse(snapshot.has("channelAppId"));
        assertFalse(snapshot.has("clientIp"));
        assertFalse(snapshot.has("source"));
        assertFalse(snapshot.has("mchName"));
    }
}
