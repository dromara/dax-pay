package cn.daxpay.open.channel.hmpay.service.payment;

import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HmpayRefundServiceTest {

    @Test
    void usesOriginalPaymentTimeInShanghai() {
        var trade = new PayTrade();
        trade.setCreateTime(OffsetDateTime.parse("2026-12-18T16:01:02Z"));
        var manager = new PayTradeManager() {
            @Override
            public Optional<PayTrade> findByTradeNoAndMch(String tradeNo, String mchNo) {
                return "PAY".equals(tradeNo) && "MCH".equals(mchNo) ? Optional.of(trade) : Optional.empty();
            }
        };
        var order = new RefundOrder();
        order.setTradeNo("PAY");
        order.setMchNo("MCH");
        order.setCreateTime(OffsetDateTime.parse("2026-12-20T17:00:00Z"));
        var service = new HmpayRefundService(manager, null);
        var req = service.buildRequest(order, null);
        assertEquals("20261219000102", req.getOrderCreateTime());

        order.setMchNo("OTHER");
        assertThrows(DataNotExistException.class, () -> service.buildRequest(order, null));
    }
}
