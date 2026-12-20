package cn.daxpay.open.payment.trade.runtime.service.refund;

import cn.daxpay.open.payment.strategy.PaymentStrategyFactory;
import cn.daxpay.open.payment.strategy.refund.AbsSyncRefundStrategy;
import cn.daxpay.open.payment.trade.enums.RefundOrderStatusEnum;
import cn.daxpay.open.payment.trade.order.dao.RefundOrderManager;
import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import cn.daxpay.open.payment.trade.runtime.bo.RefundResultBo;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import cn.daxpay.open.platform.common.i18n.util.BizErrorMessageUtil;
import cn.daxpay.open.platform.common.redis.lock.LockExecutor;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RefundAmountGuardTest {

    private final RefundOrderManager manager = mock(RefundOrderManager.class);
    private final RefundSettleService writes = mock(RefundSettleService.class);
    private final LockExecutor locks = mock(LockExecutor.class);
    private final RefundSettleService settle = new RefundSettleService(manager, null, locks, null, null, null, writes);

    private RefundOrder pendingOrder() {
        var order = new RefundOrder().setTradeNo("T").setProduct("jee_pay").setAmount(100L)
                .setStatus(RefundOrderStatusEnum.PROGRESS.getCode());
        order.setId(1L);
        when(manager.findById(1L)).thenReturn(Optional.of(order));
        when(locks.execute(anyString(), any(), any()))
                .thenAnswer(call -> call.<Supplier<Boolean>>getArgument(1).get());
        return order;
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {90, 100, 110})
    void doNotSettleConflictingRefundAmount(Long amount) {
        var order = pendingOrder();
        var strategy = mock(AbsSyncRefundStrategy.class);
        when(strategy.doSync(order)).thenReturn(new RefundResultBo()
                .setStatus(RefundOrderStatusEnum.SUCCESS).setRefundAmount(amount).setOutRefundNo("CHANNEL"));
        try (var factory = mockStatic(PaymentStrategyFactory.class)) {
            factory.when(() -> PaymentStrategyFactory.createByProduct("jee_pay", AbsSyncRefundStrategy.class))
                    .thenReturn(strategy);
            var sync = new RefundSyncService(manager, settle);
            if (amount == null || amount == 100L) {
                assertSame(order, sync.sync(order));
                verify(writes).settleSuccessUnderLock(1L, null, "CHANNEL", null);
            } else {
                var error = assertThrows(BizInfoException.class, () -> sync.sync(order));
                assertEquals("error.payment.callback.payAmountMismatch", error.resolveMessageKey());
                verify(writes).applyProgressResult(eq(order), isNull(), isNull(), isNull(),
                        any(BizErrorMessageUtil.BizErrorDetail.class));
                verify(writes, never()).settleSuccessUnderLock(any(), any(), any(), any());
            }
        }
    }

    @Test
    void pendingAmountConflictOnlyClearsAfterExplicitMatchingSuccess() {
        var order = pendingOrder().setErrorKey("error.payment.callback.payAmountMismatch");
        var result = new RefundResultBo().setStatus(RefundOrderStatusEnum.CLOSE);
        assertThrows(BizInfoException.class, () -> settle.applyChannelResult(order, result));
        result.setStatus(RefundOrderStatusEnum.SUCCESS);
        assertThrows(BizInfoException.class, () -> settle.applyChannelResult(order, result));
        verifyNoInteractions(writes);
        result.setRefundAmount(100L);
        when(writes.settleSuccessUnderLock(1L, null, null, null)).thenReturn(true);
        assertTrue(settle.applyChannelResult(order, result));
    }

    @Test
    void previouslyBoundWechatRefundCannotBeUsedForAnotherOrder() {
        var order = pendingOrder().setChannel("wechat");
        var result = new RefundResultBo().setStatus(RefundOrderStatusEnum.CLOSE).setOutRefundNo("OCCUPIED");
        when(manager.existsOtherChannelRefund(order, "OCCUPIED")).thenReturn(true);
        var error = assertThrows(BizInfoException.class, () -> settle.applyChannelResult(order, result));
        assertEquals("pay.error.refund.channelReferenceMismatch", error.resolveMessageKey());
        verifyNoInteractions(writes);
    }
}
