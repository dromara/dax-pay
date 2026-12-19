package cn.daxpay.open.payment.trade.record.service;

import cn.daxpay.open.payment.trade.alloc.dao.AllocOrderManager;
import cn.daxpay.open.payment.trade.alloc.entity.AllocOrder;
import cn.daxpay.open.payment.trade.notice.result.MchNoticeTaskResult;
import cn.daxpay.open.payment.trade.order.dao.GatewayPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.NormalPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.dao.RefundOrderManager;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import cn.daxpay.open.payment.trade.record.result.PayCallbackRecordResult;
import cn.daxpay.open.payment.trade.transfer.dao.TransferTradeManager;
import cn.daxpay.open.payment.trade.transfer.entity.TransferTrade;
import cn.daxpay.open.payment.trade.order.entity.NormalPayOrder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TradeBizLocatorTest {

    @Mock PayTradeManager payTrades;
    @Mock NormalPayOrderManager normalOrders;
    @Mock GatewayPayOrderManager gatewayOrders;
    @Mock RefundOrderManager refunds;
    @Mock TransferTradeManager transfers;
    @Mock AllocOrderManager allocations;
    @InjectMocks TradeBizLocator locator;

    @Test
    void callbacksMatchByTypeMerchantAndOwnNumber() {
        var pay = new PayTrade().setTradeNo("X").setTradeType("normal").setContainerId(12L);
        pay.setMchNo("M");
        var order = new NormalPayOrder();
        order.setMchNo("M");
        order.setId(12L);
        var refund = new RefundOrder().setRefundNo("X");
        refund.setMchNo("M");
        refund.setId(34L);
        var transfer = new TransferTrade().setTradeNo("X");
        transfer.setMchNo("M");
        transfer.setId(56L);
        var alloc = new AllocOrder().setAllocNo("X");
        alloc.setMchNo("M");
        alloc.setId(78L);
        when(payTrades.findByTradeNos(Set.of("X"))).thenReturn(List.of(pay));
        when(normalOrders.findAllByIds(Set.of(12L))).thenReturn(List.of(order));
        when(refunds.findAllByFields(any(), eq(Set.of("X")))).thenReturn(List.of(refund));
        when(transfers.findAllByFields(any(), eq(Set.of("X")))).thenReturn(List.of(transfer));
        when(allocations.findAllByFields(any(), eq(Set.of("X")))).thenReturn(List.of(alloc));
        var rows = List.of(callback("pay"), callback("refund"), callback("transfer"), callback("alloc"), callback("refund"));
        rows.getLast().setMchNo("other");
        locator.fillCallbacks(rows);
        assertEquals("normal", rows.getFirst().getBizType());
        assertEquals(List.of(12L, 34L, 56L, 78L), rows.stream().limit(4).map(PayCallbackRecordResult::getBizId).toList());
        assertNull(rows.getLast().getBizId());
    }

    @Test
    void noticeRequiresMatchingOriginalOrderAndMerchant() {
        var order = new NormalPayOrder().setOrderNo("N");
        order.setMchNo("M");
        order.setId(12L);
        when(normalOrders.findAllByIds(Set.of(12L, 33L))).thenReturn(List.of(order));
        var rows = List.of(notice(12L), notice(33L), notice(12L), notice(12L));
        rows.get(2).setMchNo("other");
        rows.get(3).setBizNo("missing");
        locator.fillNotices(rows);
        assertEquals("normal", rows.getFirst().getBizType());
        rows.stream().skip(1).forEach(r -> assertNull(r.getBizType()));
    }

    private MchNoticeTaskResult notice(Long id) {
        var row = new MchNoticeTaskResult().setEvent("pay.success").setBizNo("N").setBizId(id);
        row.setMchNo("M");
        return row;
    }

    private PayCallbackRecordResult callback(String type) {
        var row = new PayCallbackRecordResult().setTradeNo("X").setCallbackType(type);
        row.setMchNo("M");
        return row;
    }
}
