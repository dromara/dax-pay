package cn.daxpay.open.payment.trade.alloc.runtime.service;

import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.strategy.alloc.AbsAllocStrategy;
import cn.daxpay.open.payment.strategy.alloc.AllocStrategyContext;
import cn.daxpay.open.payment.strategy.alloc.AllocStrategyFactory;
import cn.daxpay.open.payment.trade.alloc.bo.AllocResultBo;
import cn.daxpay.open.payment.trade.alloc.dao.AllocOrderManager;
import cn.daxpay.open.payment.trade.alloc.entity.AllocOrder;
import cn.daxpay.open.payment.trade.record.dao.PaySyncRecordManager;
import cn.daxpay.open.payment.trade.record.entity.PaySyncRecord;
import cn.daxpay.open.platform.common.redis.lock.LockExecutor;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.ChannelResultUnknownException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AllocSyncServiceTest {

    private final AllocAssistService assist = mock(AllocAssistService.class);
    private final AllocOrderManager orders = mock(AllocOrderManager.class);
    private final PaySyncRecordManager records = mock(PaySyncRecordManager.class);
    private final LockExecutor locks = mock(LockExecutor.class);
    private final PaymentContext paymentContext = mock(PaymentContext.class);
    private final AbsAllocStrategy strategy = mock(AbsAllocStrategy.class);
    private final AllocSyncService service = new AllocSyncService(assist, orders, records, locks, paymentContext);
    private final AllocOrder order = new AllocOrder().setAllocNo("A100").setChannel("mock")
            .setAllocType("alloc").setStatus("processing");
    private final AllocStrategyContext context = new AllocStrategyContext().setAllocOrder(order);

    @BeforeEach
    void setUp() {
        order.setId(123L);
        order.setMchNo("M100");
        doAnswer(invocation -> {
            invocation.<Runnable>getArgument(3).run();
            return null;
        }).when(locks).run(anyString(), anyLong(), anyLong(), any(Runnable.class), any());
        when(orders.findById(123L)).thenReturn(Optional.of(order));
        when(assist.loadContext(order)).thenReturn(Optional.of(context));
    }

    @Test
    void autoSyncReportsChannelFailureAfterSavingRecord() {
        when(orders.findByAllocNoNotTenant("A100")).thenReturn(Optional.of(order));
        doAnswer(invocation -> {
            invocation.<Runnable>getArgument(0).run();
            return null;
        }).when(paymentContext).runAs(any(Runnable.class));
        when(strategy.doSync(context)).thenReturn(new AllocResultBo().setSyncSuccess(false)
                .setSyncErrorMsg("timeout"));

        try (var factory = mockStatic(AllocStrategyFactory.class)) {
            factory.when(() -> AllocStrategyFactory.create("mock")).thenReturn(strategy);
            assertThrows(BizInfoException.class, () -> service.autoSync("A100"));
        }

        PaySyncRecord record = record();
        assertFalse(record.isAdjust());
        assertEquals("timeout", record.getErrorMsg());
        assertEquals("processing", order.getStatus());
    }

    @Test
    void completedChannelResultWithLostCasDoesNotCountAsAdjustment() {
        var details = List.of(new AllocResultBo.DetailResult().setReceiverAccount("receiver").setResult("success"));
        when(orders.findByAllocNo("A100")).thenReturn(Optional.of(order));
        when(strategy.doSync(context)).thenReturn(new AllocResultBo().setDetails(details).setOutAllocNo("OUT"));

        try (var factory = mockStatic(AllocStrategyFactory.class)) {
            factory.when(() -> AllocStrategyFactory.create("mock")).thenReturn(strategy);
            service.sync("A100");
        }

        verify(assist).success(order, details);
        verify(assist, never()).processing(any(), any());
        PaySyncRecord record = record();
        assertFalse(record.isAdjust());
        assertNull(record.getErrorMsg());
        assertNull(order.getOutAllocNo());
    }

    @Test
    void conflictingChannelNumberStopsBeforeAnySettlement() {
        order.setOutAllocNo("OUT1");
        when(orders.findByAllocNo("A100")).thenReturn(Optional.of(order));
        when(strategy.doSync(context)).thenReturn(new AllocResultBo().setOutAllocNo("OUT2"));

        try (var factory = mockStatic(AllocStrategyFactory.class)) {
            factory.when(() -> AllocStrategyFactory.create("mock")).thenReturn(strategy);
            assertThrows(ChannelResultUnknownException.class, () -> service.sync("A100"));
        }

        verify(assist, never()).success(any(), any());
        verify(assist, never()).processing(any(), any());
        assertFalse(record().isAdjust());
        assertEquals("OUT1", order.getOutAllocNo());
    }

    @Test
    void invalidTerminalDetailsDoNotBindANewChannelNumber() {
        var details = List.of(new AllocResultBo.DetailResult().setReceiverAccount("receiver")
                .setResult("success").setAmount(1L));
        when(orders.findByAllocNo("A100")).thenReturn(Optional.of(order));
        when(strategy.doSync(context)).thenReturn(new AllocResultBo().setDetails(details).setOutAllocNo("OUT"));
        when(assist.success(order, details)).thenAnswer(invocation -> {
            assertEquals("OUT", order.getOutAllocNo());
            throw new ChannelResultUnknownException("pay.error.channelResultUnknown");
        });

        try (var factory = mockStatic(AllocStrategyFactory.class)) {
            factory.when(() -> AllocStrategyFactory.create("mock")).thenReturn(strategy);
            assertThrows(ChannelResultUnknownException.class, () -> service.sync("A100"));
        }

        verify(assist, never()).processing(any(), any());
        assertNull(order.getOutAllocNo());
        assertNull(record().getOutTradeNo());
    }

    private PaySyncRecord record() {
        var captor = ArgumentCaptor.forClass(PaySyncRecord.class);
        verify(records).save(captor.capture());
        return captor.getValue();
    }
}
