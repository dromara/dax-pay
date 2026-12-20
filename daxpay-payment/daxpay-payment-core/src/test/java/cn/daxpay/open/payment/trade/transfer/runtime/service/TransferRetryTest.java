package cn.daxpay.open.payment.trade.transfer.runtime.service;

import cn.daxpay.open.payment.merchant.service.channel.UnsettledBusinessGuard;

import cn.daxpay.open.payment.common.context.MerchantContextLoader;
import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.strategy.transfer.TransferStrategyFactory;
import cn.daxpay.open.payment.trade.enums.PayFundStatusEnum;
import cn.daxpay.open.payment.trade.transfer.dao.TransferTradeManager;
import cn.daxpay.open.payment.trade.transfer.dao.WechatTransferOrderManager;
import cn.daxpay.open.payment.trade.transfer.entity.TransferTrade;
import cn.daxpay.open.payment.trade.transfer.entity.WechatTransferOrder;
import cn.daxpay.open.payment.trade.transfer.param.TransferParam;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import cn.daxpay.open.payment.common.lock.TradeLockKeys;
import cn.daxpay.open.platform.common.redis.lock.LockExecutor;
import java.util.function.Supplier;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TransferRetryTest {

    private final TransferTradeManager trades = mock(TransferTradeManager.class);
    private final WechatTransferOrderManager orders = mock(WechatTransferOrderManager.class);
    private final TransferAssistService assist = new TransferAssistService(mock(UnsettledBusinessGuard.class), orders, null, null, trades, null);
    private final Set<String> failed = Set.of(PayFundStatusEnum.FAIL.getCode());
    private final TransferTrade trade = new TransferTrade().setContainerId(1L).setStatus(PayFundStatusEnum.FAIL.getCode());
    private final WechatTransferOrder order = new WechatTransferOrder().setStatus(PayFundStatusEnum.FAIL.getCode())
            .setAmount(100L).setPayeeOpenid("openid").setChannelMchNo("C1");

    private void assertRetryRejected() {
        var context = mock(PaymentContext.class);
        var loader = mock(MerchantContextLoader.class);
        var self = new TransferStartService(assist, loader, context, null, null, null);
        trade.setId(2L);
        var locks = mock(LockExecutor.class);
        when(locks.execute(eq(TradeLockKeys.transferTrade(2L)), eq(TradeLockKeys.LONG_EXPIRE),
                eq(TradeLockKeys.LONG_WAIT), any(), any()))
                .thenAnswer(call -> call.<Supplier<String>>getArgument(3).get());
        var service = new TransferStartService(assist, loader, context, locks, null, self);
        var param = new TransferParam().setMchNo("M1").setBizTransferNo("B1").setChannelMchNo("C1")
                .setAmount(100L).setPayeeAccount("openid").setPayeeType("openid");
        order.setId(1L);
        when(context.getMchNo()).thenReturn("M1");
        when(orders.findByBizTransferNo("B1", "M1")).thenReturn(Optional.of(order));
        try (var factory = mockStatic(TransferStrategyFactory.class)) {
            var error = assertThrows(BizInfoException.class, () -> service.startHandle("wechat", param));
            assertEquals("pay.error.transfer.noDuplicate", error.getMessageKey());
            factory.verifyNoInteractions();
        }
        verify(trades).casUpdateStatus(trade, failed);
    }

    /// 凭证竞争失败、凭证成功但容器竞争失败，两条分支都应停止发起。
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void conflictPreventsChannelCall(boolean tradeUpdated) {
        when(orders.findById(1L)).thenReturn(Optional.of(order));
        when(trades.findByContainerId(1L, "wechat")).thenReturn(Optional.of(trade));
        when(trades.casUpdateStatus(trade, failed)).thenReturn(tradeUpdated);
        when(orders.casUpdateStatus(order, failed)).thenReturn(false);

        assertRetryRejected();

        verify(orders, times(tradeUpdated ? 1 : 0)).casUpdateStatus(order, failed);
    }

    /// 回调可能在重置提交后、读取凭证与容器之间到达，任一终态都要拦截。
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void callbackAfterResetPreventsChannelCall(boolean tradeFinished) {
        var completedTrade = new TransferTrade().setStatus(PayFundStatusEnum.SUCCESS.getCode());
        var completedOrder = new WechatTransferOrder().setStatus(PayFundStatusEnum.SUCCESS.getCode());
        when(trades.findByContainerId(1L, "wechat")).thenReturn(Optional.of(trade))
                .thenReturn(Optional.of(trade)).thenReturn(Optional.of(tradeFinished ? completedTrade : trade));
        when(orders.findById(1L)).thenReturn(Optional.of(order))
                .thenReturn(Optional.of(order)).thenReturn(Optional.of(tradeFinished ? order : completedOrder));
        when(trades.casUpdateStatus(trade, failed)).thenReturn(true);
        when(orders.casUpdateStatus(order, failed)).thenReturn(true);

        assertRetryRejected();

        verify(orders).casUpdateStatus(order, failed);
        verify(trades, times(3)).findByContainerId(1L, "wechat");
    }

    @Test
    void resetRequiresBothUpdates() {
        when(orders.findById(1L)).thenReturn(Optional.of(order));
        when(trades.casUpdateStatus(trade, failed)).thenReturn(true);
        when(orders.casUpdateStatus(order, failed)).thenReturn(true);

        assist.resetForRetry("wechat", trade);

        assertEquals(PayFundStatusEnum.PROCESSING.getCode(), trade.getStatus());
        assertEquals(PayFundStatusEnum.PROCESSING.getCode(), order.getStatus());
        verify(orders).casUpdateStatus(order, failed);
    }
}
