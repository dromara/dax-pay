package cn.daxpay.open.payment.trade.runtime.service.close;

import cn.daxpay.open.payment.merchant.dao.channel.ChannelMerchantManager;
import cn.daxpay.open.payment.trade.abnormal.dao.AbnormalOrderManager;
import cn.daxpay.open.payment.trade.abnormal.entity.AbnormalOrder;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.strategy.pay.AbsPayCloseStrategy;
import cn.daxpay.open.payment.strategy.pay.PayStrategyContext;
import cn.daxpay.open.payment.trade.record.service.PayCloseRecordService;
import cn.daxpay.open.payment.trade.runtime.service.pay.common.PayUniHandleService;
import cn.daxpay.open.platform.core.enums.pay.pay.CloseTypeEnum;
import cn.daxpay.open.platform.core.exception.config.ConfigNotExistException;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CloseRetryServiceTest {
    final CloseRetryMapper mapper = mock(CloseRetryMapper.class);
    final AbnormalOrderManager abnormal = mock(AbnormalOrderManager.class);
    final ChannelMerchantManager merchants = mock(ChannelMerchantManager.class);
    final CloseRetryService service = new CloseRetryService(mapper, abnormal, merchants);
    final OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);

    @Test
    void configurationStopsRetriesButNetworkErrorsDoNot() {
        var row = new CloseRetry();
        row.setRetryStage(3);
        service.failed(trade(), row, new RuntimeException(new java.io.IOException()));
        verifyNoInteractions(mapper);
        service.failed(trade(), row, new RuntimeException(new ConfigNotExistException("missing")));
        verify(mapper).claim(row, 3, "paused_channel", null);
        row.setStatus("paused_channel");
        when(mapper.selectOne(any())).thenReturn(row);
        assertTrue(service.channelPaused(trade()));
    }

    @Test
    void onlyRemoteAttemptsCreateCloseRecords() {
        var records = mock(PayCloseRecordService.class);
        var handler = mock(PayUniHandleService.class);
        var executor = new TimeoutCloseExecutor(records, handler);
        var context = new PayStrategyContext().setTrade(trade());
        var strategy = mock(AbsPayCloseStrategy.class);
        doThrow(new IllegalStateException("prepare")).doNothing().when(strategy).doBeforeClose(context);
        assertThrows(IllegalStateException.class, () -> executor.execute(strategy, context, "B", "P", "C"));
        verifyNoInteractions(records);
        when(strategy.doClose(context, false)).thenReturn(CloseTypeEnum.CANCEL);
        var action = executor.execute(strategy, context, "B", "P", "C");
        verifyNoInteractions(records, handler);
        assertEquals(CloseTypeEnum.CANCEL, action);
        executor.complete(context.getTrade(), "B", "P", "C", action);
        var completed = inOrder(handler, records);
        completed.verify(handler).payClose(context.getTrade(), true);
        completed.verify(records).saveSuccess(argThat(r -> r.isClosed() && "T1".equals(r.getTradeNo())
                && "M1".equals(r.getMchNo()) && "cancel".equals(r.getCloseType())));
        when(strategy.doClose(context, false)).thenThrow(new IllegalStateException("close"));
        assertThrows(IllegalStateException.class, () -> executor.execute(strategy, context, "B", "P", "C"));
        verify(records).saveRecord(argThat(r -> !r.isClosed() && "B".equals(r.getBizTradeNo())));
    }

    @Test
    void localCloseConflictNeverCreatesSuccessfulRecord() {
        var records = mock(PayCloseRecordService.class);
        var handler = mock(PayUniHandleService.class);
        var executor = new TimeoutCloseExecutor(records, handler);
        var trade = trade();
        doThrow(new IllegalStateException()).when(handler).payTimeout(trade);
        var error = assertThrows(IllegalStateException.class,
                () -> executor.complete(trade, "B", "P", "C", CloseTypeEnum.TIMEOUT));
        verifyNoInteractions(records);
        executor.recordFailure(trade, "B", "P", "C", CloseTypeEnum.TIMEOUT, error);
        verify(records).saveRecord(argThat(record -> !record.isClosed()));
    }

    @Test
    void readOnlySummaryHidesTerminalAndDoesNotAdoptHistory() {
        var trade = trade().setStatus("success");
        assertNull(service.describe(trade));
        verifyNoInteractions(mapper);
        trade.setStatus("processing");
        var row = new CloseRetry();
        row.setStatus("paused_evidence");
        when(mapper.selectOne(any())).thenReturn(row);
        assertEquals("evidence", service.describe(trade).reason());
        row.setStatus("waiting");
        row.setNextRetryTime(now);
        assertEquals(now, service.describe(trade).nextRetryTime());
        row.setStatus("finished");
        assertNull(service.describe(trade));
        verify(mapper, never()).history(any(), any());
    }

    @Test
    void startsAtFiveMinutesAndEndsAtSevenDays() {
        assertEquals(0, CloseRetryPolicy.stage(now, now.plusSeconds(299)));
        assertEquals(1, CloseRetryPolicy.stage(now, now.plusMinutes(5)));
        assertEquals(17, CloseRetryPolicy.stage(now, now.plusDays(7).minusSeconds(1)));
        assertEquals(18, CloseRetryPolicy.stage(now, now.plusDays(7)));
        assertNull(CloseRetryPolicy.next(now, 18));
    }

    @Test
    void downtimeSkipsMissedRoundsAndSameStageDoesNotRepeat() {
        CloseRetry row = historical(90);
        when(mapper.claim(row, 4, "waiting", row.getFirstFailureTime().plusMinutes(120))).thenReturn(1);
        assertTrue(service.claim(row));
        assertEquals(4, row.getRetryStage());
        assertFalse(service.claim(row));
    }

    @Test
    void concurrentClaimCannotCallChannel() {
        assertFalse(service.claim(historical(10)));
    }

    @Test
    void expiredHistoryStaysPaused() {
        CloseRetry row = historical(10081);
        assertEquals("paused", row.getStatus());
        assertFalse(service.claim(row));
        assertNull(row.getNextRetryTime());
    }

    @Test
    void neverCloseWhenEvidencePendingOrMerchantMissing() {
        var trade = trade();
        assertTrue(service.blocked(trade, "C1"));
        when(abnormal.findPendingByTradeNo("T1")).thenReturn(Optional.of(new AbnormalOrder()));
        assertTrue(service.blocked(trade, "C1"));
        verify(merchants, times(1)).findByMchNoAndChannelMchNo("M1", "C1");
    }

    private PayTrade trade() {
        var trade = new PayTrade().setTradeNo("T1").setTradeType("normal");
        trade.setMchNo("M1");
        return trade;
    }

    private CloseRetry historical(int minutesAgo) {
        var first = now.minusMinutes(minutesAgo);
        when(mapper.history("T1", "M1")).thenReturn(new CloseRetryMapper.History(first, first));
        return service.loadOrAdopt(trade());
    }
}
