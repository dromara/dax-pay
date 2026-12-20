package cn.daxpay.open.payment.trade.runtime.service.refund;

import cn.daxpay.open.payment.common.context.MerchantContextLoader;
import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.common.lock.TradeLockKeys;
import cn.daxpay.open.payment.merchant.service.channel.UnsettledBusinessGuard;
import cn.daxpay.open.payment.trade.alloc.runtime.service.AllocFinishService;
import cn.daxpay.open.payment.trade.enums.RefundOrderStatusEnum;
import cn.daxpay.open.payment.trade.flow.service.FundFlowService;
import cn.daxpay.open.payment.trade.notice.service.TradeNoticeBridge;
import cn.daxpay.open.platform.core.enums.pay.notice.NoticeEventEnum;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.dao.PayTradeMapper;
import cn.daxpay.open.payment.trade.order.dao.RefundOrderManager;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import cn.daxpay.open.payment.trade.runtime.bo.RefundResultBo;
import cn.daxpay.open.payment.trade.runtime.param.RefundParam;
import cn.daxpay.open.payment.trade.runtime.service.lookup.PayTradeLookupService;
import cn.daxpay.open.platform.capability.sensitiveword.service.SensitiveWordCheckService;
import cn.daxpay.open.platform.common.redis.lock.LockExecutor;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.DangerSqlException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Optional;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RefundSafetyTest {
    private final PayTradeMapper mapper = mock(PayTradeMapper.class);
    private final PayTradeManager trades = spy(new PayTradeManager() {
        {
            baseMapper = mapper;
        }
    });
    private final RefundOrderManager orders = mock(RefundOrderManager.class);
    private final RefundSettleService settlement = new RefundSettleService(orders, trades, null, null, null, null, null);
    private final AllocFinishService finish = mock(AllocFinishService.class);
    private final PayTradeLookupService lookup = mock(PayTradeLookupService.class);
    private final LockExecutor locks = mock(LockExecutor.class);

    private RefundService service(RefundSettleService settle) {
        var context = mock(PaymentContext.class);
        when(context.getMchNo()).thenReturn("M");
        when(locks.execute(eq(TradeLockKeys.refundTrade("T")), anyLong(), anyLong(), any(), any()))
                .thenAnswer(invocation -> invocation.<Supplier<RefundOrder>>getArgument(3).get());
        return new RefundService(mock(UnsettledBusinessGuard.class), trades, null, null, lookup, orders, settle,
                locks, mock(MerchantContextLoader.class), context, mock(SensitiveWordCheckService.class),
                null, finish, null);
    }

    private RefundOrder request(long balance) {
        var trade = new PayTrade().setTradeNo("T").setStatus("success").setRefundableBalance(balance)
                .setAllocStatus("allocated").setAllocatedAmount(4000L);
        trade.setId(1L);
        when(lookup.resolveTrade("M", "T", null, null)).thenReturn(trade);
        var param = new RefundParam();
        param.setTradeNo("T");
        param.setAmount(4000L);
        param.setBizRefundNo("B");
        return service(settlement).refund(param);
    }

    @ParameterizedTest
    @ValueSource(longs = {0, 10000})
    void replayAfterFirstLookupReturnsPendingOrderBeforeBalanceOrAllocation(long balance) {
        var existing = new RefundOrder().setTradeNo("T").setAmount(4000L).setStatus("progress");
        when(orders.findByBizRefundNoAndMch("B", "M")).thenReturn(Optional.empty()).thenReturn(Optional.of(existing));
        assertSame(existing, request(balance));
        var sequence = inOrder(orders, locks);
        sequence.verify(orders).findByBizRefundNoAndMch("B", "M");
        sequence.verify(locks).execute(anyString(), anyLong(), anyLong(), any(), any());
        sequence.verify(orders).findByBizRefundNoAndMch("B", "M");
        verifyNoInteractions(mapper, finish);
    }

    @Test
    void replayWithDifferentAmountIsRejectedEvenWhenBalanceIsExhausted() {
        var existing = new RefundOrder().setTradeNo("T").setAmount(5000L).setStatus("progress");
        when(orders.findByBizRefundNoAndMch("B", "M")).thenReturn(Optional.empty()).thenReturn(Optional.of(existing));
        var error = assertThrows(BizInfoException.class, () -> request(0));
        assertEquals("pay.error.refund.amountMismatch", error.resolveMessageKey());
        verifyNoInteractions(mapper, finish);
    }

    @Test
    void replayByBusinessOrderNumberResolvesOriginalTrade() {
        var existing = new RefundOrder().setTradeNo("OLD").setAmount(4000L).setStatus("progress");
        when(orders.findByBizRefundNoAndMch("B", "M")).thenReturn(Optional.of(existing));
        when(lookup.resolveTrade("M", null, "BUSINESS", null)).thenReturn(new PayTrade().setTradeNo("NEW"));
        var param = new RefundParam();
        param.setBizOrderNo("BUSINESS");
        param.setBizRefundNo("B");
        param.setAmount(4000L);
        var error = assertThrows(BizInfoException.class, () -> service(settlement).refund(param));
        assertEquals("pay.error.refund.payOrderMismatch", error.resolveMessageKey());
        verifyNoInteractions(mapper, finish);
    }

    @Test
    void insufficientBalanceAfterLockPreventsAllocationFinish() {
        var latest = new PayTrade().setTradeNo("T").setStatus("success").setRefundableBalance(3000L)
                .setAllocStatus("allocated").setAllocatedAmount(4000L);
        when(mapper.selectById(1L)).thenReturn(latest);
        var error = assertThrows(BizInfoException.class, () -> request(10000));
        assertEquals("pay.error.refund.amountExceed", error.resolveMessageKey());
        verifyNoInteractions(finish);
        verify(mapper, never()).updateById(any(PayTrade.class));
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void refundReferencesSurviveCallbackBeforeOrAfterQuery(boolean callbackFirst) {
        var notices = mock(TradeNoticeBridge.class);
        var flows = mock(FundFlowService.class);
        var service = new RefundSettleService(orders, trades, null, null, notices, flows, null);
        var order = new RefundOrder().setRefundNo("R001").setRelationOrderNo("LOCAL001").setStatus("progress");
        order.setId(1L);
        when(orders.findById(1L)).thenReturn(Optional.of(order));
        when(orders.casUpdateStatus(order, java.util.Set.of("progress"))).thenReturn(true);

        if (!callbackFirst) {
            service.applyProgressResult(order, null, "WX001", null, (String) null);
        }
        assertTrue(service.settleSuccessUnderLock(1L, null, "WX001", null));
        service.applyProgressResult(order, null, null, null, (String) null);
        assertFalse(service.settleSuccessUnderLock(1L, null, "WX001", null));

        assertEquals("success", order.getStatus());
        assertEquals("WX001", order.getOutRefundNo());
        assertEquals("LOCAL001", order.getRelationOrderNo());
        verify(flows).saveRefundFlow(order);
        verify(notices).dispatchRefund(order, NoticeEventEnum.REFUND_SUCCESS);
    }

    @Test
    void failedReservationStopsBeforeInsert() {
        assertEquals(TradeLockKeys.refundTrade("T"), TradeLockKeys.allocTradeByPayTradeNo("T"));
        var trade = new PayTrade().setRefundableBalance(500L);
        when(mapper.updateById(trade)).thenReturn(0);
        assertThrows(DangerSqlException.class, () -> service(settlement)
                .reserveAndCreateRefundOrder(trade, 200L, null, null));
        verify(mapper).updateById(trade);
        verifyNoInteractions(orders);
    }

    @Test
    void failedRestoreAbortsSettlement() {
        var order = new RefundOrder().setTradeNo("T").setStatus("progress").setAmount(200L);
        var trade = new PayTrade().setRefundableBalance(300L);
        when(orders.findById(1L)).thenReturn(Optional.of(order));
        when(orders.casUpdateStatus(eq(order), any())).thenReturn(true);
        doReturn(Optional.of(trade)).when(trades).findByTradeNo("T");
        when(mapper.updateById(trade)).thenReturn(0);
        assertThrows(DangerSqlException.class, () -> settlement
                .settleFailOrCloseUnderLock(1L, true, null, null, null, (String) null));
        verify(mapper).updateById(trade);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {80, 100, 120})
    void amountGuardForImmediateAndManualSuccess(Long amount) {
        var order = new RefundOrder().setAmount(100L).setStatus("progress");
        order.setId(1L);
        var result = new RefundResultBo().setStatus(RefundOrderStatusEnum.SUCCESS)
                .setRefundAmount(amount).setOutRefundNo("R").setRelationOrderNo("C");
        var settle = mock(RefundSettleService.class);
        var sync = spy(new RefundSyncService(orders, settle));
        doReturn(result).when(sync).queryChannel(order);
        service(settle).applyRefundResult(order, result);
        verify(settle).applyChannelResultUnderLock(order, result);
        if (amount == null || amount == 100L) {
            assertSame(result, sync.queryForManualClose(order));
        } else {
            assertThrows(BizInfoException.class, () -> sync.queryForManualClose(order));
            verify(settle).applyChannelResult(order, result);
        }
        verifyNoMoreInteractions(settle);
    }

    @ParameterizedTest
    @EnumSource(RefundOrderStatusEnum.class)
    void manualCloseRequiresConfirmedOutcome(RefundOrderStatusEnum status) {
        var sync = spy(new RefundSyncService(orders, settlement));
        var order = new RefundOrder();
        var result = new RefundResultBo().setStatus(status);
        doReturn(result).when(sync).queryChannel(order);
        if (status == RefundOrderStatusEnum.PROGRESS) {
            assertThrows(BizInfoException.class, () -> sync.queryForManualClose(order));
        } else {
            assertSame(result, sync.queryForManualClose(order));
        }
        result.setSyncSuccess(false);
        assertThrows(BizInfoException.class, () -> sync.queryForManualClose(order));
    }
}
