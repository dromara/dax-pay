package cn.daxpay.open.payment.trade.runtime.service.pay.common;

import cn.daxpay.open.payment.trade.enums.GatewayOrderStatusEnum;
import cn.daxpay.open.payment.trade.enums.NormalPayOrderStatusEnum;
import cn.daxpay.open.payment.trade.enums.PayFundStatusEnum;
import cn.daxpay.open.payment.trade.enums.PayTradeTypeEnum;
import cn.daxpay.open.payment.trade.notice.service.TradeNoticeBridge;
import cn.daxpay.open.payment.trade.order.dao.GatewayPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.NormalPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.entity.GatewayPayOrder;
import cn.daxpay.open.payment.trade.order.entity.NormalPayOrder;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.runtime.bo.PayTradeResultBo;
import cn.daxpay.open.payment.trade.runtime.service.pay.gateway.GatewayPayHandleService;
import cn.daxpay.open.payment.trade.runtime.service.pay.gateway.support.GatewayRoutePinStore;
import cn.daxpay.open.payment.trade.runtime.service.pay.normal.NormalPayAssistService;
import cn.daxpay.open.payment.trade.runtime.service.pay.normal.NormalPayService;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class PayResponseRaceTest {
    private final PayTradeManager trades = mock(PayTradeManager.class);
    private final NormalPayOrderManager normal = mock(NormalPayOrderManager.class);
    private final GatewayPayOrderManager gateway = mock(GatewayPayOrderManager.class);
    private final TradeNoticeBridge notices = mock(TradeNoticeBridge.class);
    private final PayUniHandleService handler = new PayUniHandleService(trades, normal, gateway,
            null, notices, null, null, null, null);

    private PayTrade trade(PayTradeTypeEnum type, PayFundStatusEnum status) {
        var trade = new PayTrade().setTradeNo("T1").setContainerId(1L).setTradeType(type.getCode())
                .setAmount(100L).setStatus(status.getCode());
        trade.setId(2L);
        return trade;
    }

    @Test
    void normalResponseUsesSuccessAlreadyCommittedByCallback() {
        var assist = new NormalPayAssistService(null, normal, trades, null, null, null, null, null);
        var service = new NormalPayService(assist, null, handler, null, null, null, null, null, null, normal, null);
        var order = new NormalPayOrder().setOrderNo("ORD1").setStatus(NormalPayOrderStatusEnum.PAID.getCode());
        when(normal.findById(1L)).thenReturn(Optional.of(order));
        when(trades.findById(2L)).thenReturn(Optional.of(trade(PayTradeTypeEnum.NORMAL, PayFundStatusEnum.SUCCESS)));
        var response = service.paySuccess(trade(PayTradeTypeEnum.NORMAL, PayFundStatusEnum.PROCESSING),
                new PayTradeResultBo().setComplete(false)).getResult();
        assertEquals("success", response.getStatus());
        assertEquals("success", response.getFundStatus());
        verify(normal, never()).updateById(any());
        verifyNoInteractions(notices);
    }

    @Test
    void gatewayResponseCannotClaimSuccessWhenTimeoutWon() {
        var service = new GatewayPayHandleService(null, gateway, trades, null, null, null, handler,
                null, null, null, null, null, mock(GatewayRoutePinStore.class), null);
        var order = new GatewayPayOrder().setOrderNo("ORD1").setStatus(GatewayOrderStatusEnum.EXPIRED.getCode());
        order.setId(1L);
        when(gateway.findById(1L)).thenReturn(Optional.of(order));
        when(trades.findById(2L)).thenReturn(Optional.of(trade(PayTradeTypeEnum.GATEWAY, PayFundStatusEnum.CLOSE)));
        var response = service.paySuccess(order, trade(PayTradeTypeEnum.GATEWAY, PayFundStatusEnum.PROCESSING),
                new PayTradeResultBo().setComplete(true));
        assertEquals("timeout", response.getStatus());
        assertEquals("close", response.getFundStatus());
        verify(gateway, never()).updateById(any());
        verifyNoInteractions(notices);
    }

    @Test
    void missingTradeAfterConflictCannotReturnLocalSnapshot() {
        var trade = trade(PayTradeTypeEnum.NORMAL, PayFundStatusEnum.PROCESSING);
        assertThrows(BizInfoException.class, () -> handler.payAfterHandel(trade, new PayTradeResultBo()));
        verify(trades).findById(2L);
    }

    @Test
    void uncontestedPaymentDoesNotRequireExtraTradeLookup() {
        var trade = trade(PayTradeTypeEnum.NORMAL, PayFundStatusEnum.PROCESSING);
        when(trades.casUpdateStatus(any(), any())).thenReturn(true);
        assertSame(trade, handler.payAfterHandel(trade, new PayTradeResultBo()));
        verify(trades, never()).findById(any());
    }
}
