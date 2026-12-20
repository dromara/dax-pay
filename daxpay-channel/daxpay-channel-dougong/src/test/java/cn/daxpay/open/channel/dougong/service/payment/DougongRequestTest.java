package cn.daxpay.open.channel.dougong.service.payment;

import cn.daxpay.open.channel.dougong.client.DougongChannelClient;
import cn.daxpay.open.channel.dougong.client.req.DougongRefundSyncReq;
import cn.daxpay.open.channel.dougong.client.req.DougongSyncReq;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.time.OffsetDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DougongRequestTest {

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
        var service = new DougongRefundService(manager, null, null);
        var req = service.buildRequest(order, null);
        assertEquals("20261219", req.getOrgReqDate());
        assertEquals("20261221", req.getReqDate());

        order.setMchNo("OTHER");
        assertThrows(DataNotExistException.class, () -> service.buildRequest(order, null));
    }

    @Test
    void passesOriginalRequestNumbersWhenGatewayNumbersAreMissing() {
        var client = (DougongChannelClient) Proxy.newProxyInstance(
                DougongChannelClient.class.getClassLoader(), new Class<?>[]{DougongChannelClient.class},
                (proxy, method, args) -> {
                    if (args[0] instanceof DougongSyncReq req) {
                        assertEquals("PAY", req.getOrgReqSeqId());
                        assertEquals("20261219", req.getOrgReqDate());
                    } else {
                        var req = (DougongRefundSyncReq) args[0];
                        assertEquals("REFUND", req.getOrgReqSeqId());
                        assertEquals("20261221", req.getOrgReqDate());
                    }
                    return new DaxResult<>(1, "test");
                });
        var trade = new PayTrade();
        trade.setTradeNo("PAY");
        trade.setCreateTime(OffsetDateTime.parse("2026-12-18T16:01:02Z"));
        new DougongSyncService(client).sync(trade, null);

        var order = new RefundOrder();
        order.setTradeNo("PAY");
        order.setRelationOrderNo("REFUND");
        order.setCreateTime(OffsetDateTime.parse("2026-12-20T17:00:00Z"));
        new DougongRefundSyncService(client).sync(order, null);
    }
}
