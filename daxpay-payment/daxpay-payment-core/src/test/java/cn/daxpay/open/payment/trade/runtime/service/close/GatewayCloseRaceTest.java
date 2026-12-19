package cn.daxpay.open.payment.trade.runtime.service.close;

import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.common.lock.TradeLockKeys;
import cn.daxpay.open.payment.merchant.service.channel.UnsettledBusinessGuard;
import cn.daxpay.open.payment.trade.enums.GatewayOrderStatusEnum;
import cn.daxpay.open.payment.trade.enums.PayFundStatusEnum;
import cn.daxpay.open.payment.trade.enums.PayTradeTypeEnum;
import cn.daxpay.open.payment.trade.order.dao.GatewayPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.entity.GatewayPayOrder;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.runtime.service.pay.common.PayUniHandleService;
import cn.daxpay.open.payment.trade.runtime.service.pay.gateway.GatewayPayAssistService;
import cn.daxpay.open.payment.trade.runtime.service.pay.gateway.GatewayPayHandleService;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam;
import cn.daxpay.open.platform.common.redis.lock.LockExecutor;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import com.baomidou.lock.LockInfo;
import com.baomidou.lock.LockTemplate;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class GatewayCloseRaceTest {
    private final GatewayPayOrderManager orders = mock(GatewayPayOrderManager.class);
    private final PayTradeManager trades = mock(PayTradeManager.class);
    private final LockTemplate locks = mock(LockTemplate.class);
    private final LockInfo acquired = mock(LockInfo.class);
    private final LockExecutor executor = new LockExecutor(locks);
    private final PaymentContext context = new PaymentContext();
    private final PayUniHandleService handler = new PayUniHandleService(trades, null, orders, null, null,
            null, null, null, null);
    private final PayCloseService close = new PayCloseService(trades, null, orders, null, handler,
            null, executor, context, null, null, null);
    private final GatewayTimeoutService timeout = new GatewayTimeoutService(orders, trades, close, handler, executor, context);
    private final String gateway = PayTradeTypeEnum.GATEWAY.getCode();
    private final String key = TradeLockKeys.gatewayPay("ORD1");

    private GatewayPayOrder order(GatewayOrderStatusEnum status) {
        var order = new GatewayPayOrder().setOrderNo("ORD1").setStatus(status.getCode());
        order.setId(1L);
        order.setMchNo("M1");
        return order;
    }

    @Test
    void manualCloseChecksStatusAgainUnderPaymentLock() {
        when(orders.findById(1L)).thenReturn(Optional.of(order(GatewayOrderStatusEnum.WAIT_PAY)))
                .thenReturn(Optional.of(order(GatewayOrderStatusEnum.PAID)));
        when(locks.lock(key, TradeLockKeys.LONG_EXPIRE, TradeLockKeys.LONG_WAIT)).thenReturn(acquired);
        assertThrows(BizInfoException.class, () -> close.closeByContainer(1L, gateway, false));
        var flow = inOrder(orders, locks);
        flow.verify(orders).findById(1L);
        flow.verify(locks).lock(key, TradeLockKeys.LONG_EXPIRE, TradeLockKeys.LONG_WAIT);
        flow.verify(orders).findById(1L);
        verify(orders, never()).updateById(any());
        verifyNoInteractions(trades);
    }

    @Test
    void timeoutSkipsBusyPayment() {
        when(orders.findByOrderNoNotTenant("ORD1")).thenReturn(Optional.of(order(GatewayOrderStatusEnum.WAIT_PAY)));
        timeout.closeForTimeout("ORD1");
        verify(locks).lock(key, TradeLockKeys.LONG_EXPIRE, TradeLockKeys.SHORT_WAIT);
        verify(orders, never()).updateById(any());
        verifyNoInteractions(trades);
    }

    @Test
    void bothTimeoutEntrancesLockGatewayBeforeTradeOnlyOnce() {
        var order = order(GatewayOrderStatusEnum.PAYING);
        var trade = new PayTrade().setTradeNo("T1").setTradeType(gateway).setContainerId(1L)
                .setStatus(PayFundStatusEnum.PROCESSING.getCode());
        trade.setId(2L);
        trade.setMchNo("M1");
        when(orders.findByOrderNoNotTenant("ORD1")).thenReturn(Optional.of(order));
        when(orders.findByIdNotTenant(1L)).thenReturn(Optional.of(order));
        when(trades.findByContainerId(1L, gateway)).thenReturn(Optional.of(trade));
        when(trades.findByTradeNoNotTenant("T1")).thenReturn(Optional.of(trade));
        when(locks.lock(key, TradeLockKeys.LONG_EXPIRE, TradeLockKeys.SHORT_WAIT)).thenReturn(acquired);
        // 交易锁被占用，本轮交给后续同步。
        timeout.closeForTimeout("ORD1");
        close.closeForTimeout("T1");
        var flow = inOrder(locks);
        for (int i = 0; i < 2; i++) {
            flow.verify(locks).lock(key, TradeLockKeys.LONG_EXPIRE, TradeLockKeys.SHORT_WAIT);
            flow.verify(locks).lock(TradeLockKeys.trade(2L), TradeLockKeys.LONG_EXPIRE, TradeLockKeys.SHORT_WAIT);
        }
        verify(orders, never()).updateById(any());
    }

    @Test
    void noTradeCloseCannotReportSuccessOnVersionConflict() {
        assertThrows(BizInfoException.class, () -> handler.gatewayOrderClose(order(GatewayOrderStatusEnum.WAIT_PAY)));
        assertThrows(BizInfoException.class, () -> handler.gatewayOrderTimeout(order(GatewayOrderStatusEnum.WAIT_PAY)));
    }

    @Test
    void firstPaymentAbortsCreationOnVersionConflict() {
        var pay = new GatewayPayHandleService(mock(UnsettledBusinessGuard.class), orders, trades, null,
                null, null, handler, mock(GatewayPayAssistService.class, CALLS_REAL_METHODS),
                executor, null, null, null, null, null);
        var param = new NormalPayParam();
        param.setProduct("wechat_isv");
        param.setMethod("wechat_jsapi");
        var order = order(GatewayOrderStatusEnum.WAIT_PAY).setAmount(100L);
        when(trades.save(any(PayTrade.class))).thenReturn(1);
        when(orders.findById(1L)).thenReturn(Optional.of(order(GatewayOrderStatusEnum.CLOSED)));
        var failure = assertThrows(BizInfoException.class, () -> pay.createTrade(order, param, null, null));
        assertEquals("pay.error.pay.failedOrClosed", failure.getMessageKey());
        verify(trades).save(any(PayTrade.class));
        verify(orders).updateById(order);
    }
}
