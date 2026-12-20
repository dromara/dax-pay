package cn.daxpay.open.payment.trade.notice.service;

import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.common.lock.TradeLockKeys;
import cn.daxpay.open.payment.common.notify.NotifyMessageFacade;
import cn.daxpay.open.payment.trade.enums.GatewayOrderStatusEnum;
import cn.daxpay.open.payment.trade.notice.dao.MchNoticeRecordManager;
import cn.daxpay.open.payment.trade.notice.dao.MchNoticeTaskManager;
import cn.daxpay.open.payment.trade.notice.entity.MchNoticeRecord;
import cn.daxpay.open.payment.trade.notice.entity.MchNoticeTask;
import cn.daxpay.open.payment.trade.notice.payload.NoticeEnvelope;
import cn.daxpay.open.payment.trade.notice.payload.NoticePayloadBuilder;
import cn.daxpay.open.payment.trade.notice.transport.NoticeSendResult;
import cn.daxpay.open.payment.trade.notice.transport.NoticeTransportSender;
import cn.daxpay.open.payment.trade.order.dao.GatewayPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.NormalPayOrderManager;
import cn.daxpay.open.payment.trade.order.entity.GatewayPayOrder;
import cn.daxpay.open.platform.common.redis.lock.LockExecutor;
import cn.daxpay.open.platform.core.enums.pay.notice.NoticeEventEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/// # 通知发送引擎并发锁与乐观锁单测
///
/// 覆盖按 taskId 抢锁失败跳过、以及乐观锁更新未命中(updateById==0)时不重复排期延时重试。
@ExtendWith(MockitoExtension.class)
class NoticeSendEngineTest {

    @Mock
    private MchNoticeTaskManager taskManager;
    @Mock
    private MchNoticeRecordManager recordManager;
    @Mock
    private NoticeRetryPolicy retryPolicy;
    @Mock
    private NoticeTaskScheduleService scheduleService;
    @Mock
    private PaymentContext paymentContext;
    @Mock
    private NotifyMessageFacade notifyMessageFacade;
    @Mock
    private LockExecutor lockExecutor;
    @Mock
    private NormalPayOrderManager normalOrders;
    @Mock
    private GatewayPayOrderManager gatewayOrders;
    @Mock
    private NoticePayloadBuilder payloadBuilder;
    @Mock
    private NoticeTransportSender transportSender;

    private NoticeSendEngine engine;

    @BeforeEach
    void setUp() {
        when(payloadBuilder.format()).thenReturn("system");
        when(transportSender.transport()).thenReturn("http");
        engine = new NoticeSendEngine(
                taskManager,
                recordManager,
                retryPolicy,
                scheduleService,
                paymentContext,
                notifyMessageFacade,
                lockExecutor,
                normalOrders,
                gatewayOrders,
                List.of(payloadBuilder),
                List.of(transportSender)
        );
    }

    private MchNoticeTask prepareTask() {
        MchNoticeTask task = new MchNoticeTask().setFormat("system").setTransport("http")
                .setSendCount(0).setDelayCount(0);
        task.setId(88L);
        task.setMchNo("M100");
        when(lockExecutor.tryRun(eq(TradeLockKeys.noticeTask(88L)),
                eq(TradeLockKeys.LONG_EXPIRE), eq(TradeLockKeys.SHORT_WAIT), any(Runnable.class)))
                .thenAnswer(inv -> {
                    inv.<Runnable>getArgument(3).run();
                    return true;
                });
        when(taskManager.findById(88L)).thenReturn(Optional.of(task));
        return task;
    }

    private void failDelivery(MchNoticeTask task) {
        when(payloadBuilder.build(task)).thenReturn(new NoticeEnvelope());
        when(transportSender.send(eq(task), any(NoticeEnvelope.class)))
                .thenReturn(new NoticeSendResult().setSuccess(false).setErrorMsg("500"));
        when(taskManager.updateById(task)).thenReturn(1);
    }

    @Test
    void successfulRetryClearsPreviousFailure() {
        var last = OffsetDateTime.now(ZoneOffset.UTC).minusMinutes(10);
        var task = prepareTask().setErrorMsg("500").setSendCount(1).setDelayCount(1)
                .setLatestTime(last).setNextTime(last.plusMinutes(1));
        when(payloadBuilder.build(task)).thenReturn(new NoticeEnvelope());
        when(transportSender.send(eq(task), any(NoticeEnvelope.class)))
                .thenReturn(new NoticeSendResult().setSuccess(true));
        when(taskManager.updateById(task)).thenReturn(1);

        engine.send(88L, true);

        verify(taskManager).updateById(task);
        assertTrue(task.isSuccess());
        assertNull(task.getErrorMsg());
        assertNull(task.getNextTime());
        verifyNoInteractions(scheduleService);
    }

    @Test
    void duplicateMessageCannotAdvanceFutureRetry() {
        var task = prepareTask();
        failDelivery(task);
        when(retryPolicy.canRetry(0)).thenReturn(true);
        when(retryPolicy.nextDelaySeconds(1)).thenReturn(15);
        engine.send(88L, true);
        engine.send(88L, true);
        assertEquals(1, task.getSendCount());
        assertEquals(1, task.getDelayCount());
        verify(transportSender).send(eq(task), any());
        verify(scheduleService).scheduleRetry(task, 15);
    }

    @Test
    void dueFinalRetryExhaustsOnlyOnce() {
        var last = OffsetDateTime.now(ZoneOffset.UTC).minusHours(7);
        var task = prepareTask().setDelayCount(16).setSendCount(16)
                .setLatestTime(last).setNextTime(last.plusHours(6));
        failDelivery(task);
        engine.send(88L, true);
        engine.send(88L, true);
        assertEquals(17, task.getSendCount());
        assertNull(task.getNextTime());
        verify(notifyMessageFacade).notify(any());
        verifyNoInteractions(scheduleService);
    }

    @Test
    void oldExecutedScheduleAndSuccessAreSkipped() {
        var last = OffsetDateTime.now(ZoneOffset.UTC).minusMinutes(1);
        var task = prepareTask().setDelayCount(16).setSendCount(17).setLatestTime(last).setNextTime(last);
        engine.send(88L, true);
        task.setNextTime(last.minusMinutes(1));
        engine.send(88L, true);
        task.setSuccess(true).setNextTime(last.plusSeconds(1));
        engine.send(88L, true);
        verify(transportSender, never()).send(any(), any());
        verifyNoInteractions(recordManager, scheduleService, notifyMessageFacade);
    }

    @Test
    void failedManualResendOfSuccessDoesNotRestartAutomation() {
        var task = prepareTask().setSuccess(true).setSendCount(1);
        failDelivery(task);
        engine.sendManual(88L);
        engine.send(88L, true);
        assertFalse(task.isSuccess());
        assertNull(task.getNextTime());
        assertEquals(2, task.getSendCount());
        verifyNoInteractions(scheduleService, notifyMessageFacade);
    }

    @Test
    void failedManualResendPreservesFutureAndOverdueRetries() {
        var future = OffsetDateTime.now(ZoneOffset.UTC).plusHours(1);
        var task = prepareTask().setDelayCount(5).setSendCount(5)
                .setLatestTime(future.minusHours(2)).setNextTime(future);
        failDelivery(task);
        engine.sendManual(88L);
        assertEquals(future, task.getNextTime());
        verifyNoInteractions(scheduleService);
        task.setLatestTime(future.minusHours(3)).setNextTime(future.minusHours(2));
        when(retryPolicy.nextDelaySeconds(1)).thenReturn(15);
        engine.sendManual(88L);
        assertTrue(task.getNextTime().isAfter(task.getLatestTime()));
        assertEquals(5, task.getDelayCount());
        verify(scheduleService).scheduleRetry(task, 15);
        verifyNoInteractions(notifyMessageFacade);
    }

    @Test
    void failedManualResendRestoresAutomaticAttemptThatBecameDueDuringSend() {
        var startedAt = OffsetDateTime.parse("2026-12-19T00:00:00Z");
        var failedAt = startedAt.plusSeconds(2);
        var task = prepareTask().setDelayCount(5).setSendCount(5)
                .setLatestTime(startedAt.minusMinutes(1)).setNextTime(startedAt.plusSeconds(1));
        failDelivery(task);
        when(retryPolicy.nextDelaySeconds(1)).thenReturn(15);

        try (var time = mockStatic(OffsetDateTime.class, CALLS_REAL_METHODS)) {
            time.when(() -> OffsetDateTime.now(ZoneOffset.UTC)).thenReturn(startedAt, failedAt);
            engine.sendManual(88L);
            // 已到期的自动消息可能争锁跳过，只保留一次有效的补偿排期。
            engine.send(88L, true);
        }

        assertEquals(failedAt.plusSeconds(15), task.getNextTime());
        assertEquals(5, task.getDelayCount());
        verify(transportSender).send(eq(task), any());
        verify(scheduleService).scheduleRetry(task, 15);
    }

    @Test
    @DisplayName("抢锁失败时直接跳过发送, 不查库不投递")
    void sendShouldSkipWhenLockNotAcquired() {
        when(lockExecutor.tryRun(eq(TradeLockKeys.noticeTask(55L)),
                eq(TradeLockKeys.LONG_EXPIRE), eq(TradeLockKeys.SHORT_WAIT), any(Runnable.class)))
                .thenReturn(false);

        engine.send(55L, true);
        assertThrows(BizInfoException.class, () -> engine.sendManual(55L));

        verifyNoInteractions(taskManager, scheduleService);
        verify(transportSender, never()).send(any(), any());
    }

    @Test
    void paidGatewayOrderStopsOldNegativeNoticeWithoutSending() {
        var task = prepareTask().setEvent(NoticeEventEnum.PAY_CLOSE.getCode())
                .setAppId("A100").setBizId(123L).setBizNo("P100");
        var order = new GatewayPayOrder().setAppId("A100").setStatus(GatewayOrderStatusEnum.PAID.getCode());
        order.setId(123L);
        when(gatewayOrders.findByOrderNoAndMch("P100", "M100")).thenReturn(Optional.of(order));
        when(taskManager.updateById(task)).thenReturn(1);

        engine.send(88L, true);
        engine.send(88L, true);
        assertThrows(BizInfoException.class, () -> engine.sendManual(88L));

        assertFalse(task.isSuccess());
        assertEquals(0, task.getSendCount());
        assertNull(task.getLatestTime());
        assertNull(task.getNextTime());
        assertEquals(MchNoticeTask.SUPERSEDED_BY_PAYMENT_SUCCESS, task.getErrorMsg());
        verify(taskManager).updateById(task);
        verify(transportSender, never()).send(any(), any());
        verifyNoInteractions(recordManager, scheduleService);
    }

    @Test
    @DisplayName("乐观锁更新未命中(updateById=0)时不投递延时重试")
    void failUpdateShouldNotScheduleRetryWhenOptimisticLockMissed() {
        MchNoticeTask task = new MchNoticeTask()
                .setFormat("system")
                .setTransport("http")
                .setSendCount(0)
                .setDelayCount(0)
                .setSuccess(false);
        task.setId(66L);
        task.setMchNo("M100");

        when(lockExecutor.tryRun(eq(TradeLockKeys.noticeTask(66L)),
                eq(TradeLockKeys.LONG_EXPIRE), eq(TradeLockKeys.SHORT_WAIT), any(Runnable.class)))
                .thenAnswer(inv -> {
                    inv.<Runnable>getArgument(3).run();
                    return true;
                });
        when(taskManager.findById(66L)).thenReturn(Optional.of(task));
        when(payloadBuilder.build(task)).thenReturn(new NoticeEnvelope());
        when(transportSender.send(eq(task), any(NoticeEnvelope.class)))
                .thenReturn(new NoticeSendResult().setSuccess(false).setErrorMsg("500"));
        when(retryPolicy.canRetry(0)).thenReturn(true);
        when(retryPolicy.nextDelaySeconds(1)).thenReturn(15);
        when(taskManager.updateById(task)).thenReturn(0);

        engine.send(66L, true);

        verify(recordManager).save(any(MchNoticeRecord.class));
        verify(scheduleService, never()).scheduleRetry(any(), eq(15));
    }

    @Test
    @DisplayName("乐观锁更新命中(updateById=1)时正常投递延时重试")
    void failUpdateShouldScheduleRetryWhenOptimisticLockMatched() {
        MchNoticeTask task = new MchNoticeTask()
                .setFormat("system")
                .setTransport("http")
                .setSendCount(0)
                .setDelayCount(0)
                .setSuccess(false);
        task.setId(67L);
        task.setMchNo("M100");

        when(lockExecutor.tryRun(eq(TradeLockKeys.noticeTask(67L)),
                eq(TradeLockKeys.LONG_EXPIRE), eq(TradeLockKeys.SHORT_WAIT), any(Runnable.class)))
                .thenAnswer(inv -> {
                    inv.<Runnable>getArgument(3).run();
                    return true;
                });
        when(taskManager.findById(67L)).thenReturn(Optional.of(task));
        when(payloadBuilder.build(task)).thenReturn(new NoticeEnvelope());
        when(transportSender.send(eq(task), any(NoticeEnvelope.class)))
                .thenReturn(new NoticeSendResult().setSuccess(false).setErrorMsg("500"));
        when(retryPolicy.canRetry(0)).thenReturn(true);
        when(retryPolicy.nextDelaySeconds(1)).thenReturn(15);
        when(taskManager.updateById(task)).thenReturn(1);

        engine.send(67L, true);

        verify(recordManager).save(any(MchNoticeRecord.class));
        verify(scheduleService).scheduleRetry(task, 15);
    }
}
