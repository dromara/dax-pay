package cn.daxpay.open.payment.trade.alloc.auto.job;

import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.trade.alloc.auto.dao.AllocAutoTaskManager;
import cn.daxpay.open.payment.trade.alloc.auto.entity.AllocAutoTask;
import cn.daxpay.open.payment.trade.alloc.auto.enums.AllocAutoTaskStatusEnum;
import cn.daxpay.open.payment.trade.alloc.auto.mq.AllocAutoProducer;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class AllocAutoTaskJobTest {

    private final PaymentContext context = new PaymentContext();
    private final AllocAutoTaskManager tasks = mock(AllocAutoTaskManager.class);
    private final AllocAutoProducer producer = mock(AllocAutoProducer.class);
    private final AllocAutoTaskJob job = new AllocAutoTaskJob(tasks, null, producer, null, context);

    @Test
    void bindsEachMerchantAndResendsOnlyAfterRollback() {
        when(tasks.findStaleProcessing(any(), anyInt())).thenReturn(List.of(
                task(1L, "M1", 0), task(2L, "M2", 5), task(3L, "M3", 2)));
        when(tasks.rollbackToPending(eq(1L), any(), eq(1), isNull())).thenAnswer(inv -> {
            assertEquals("M1", context.getMchNo());
            return true;
        });
        when(tasks.casToFinish(eq(2L), eq(AllocAutoTaskStatusEnum.SKIPPED), isNull(), anyString()))
                .thenAnswer(inv -> {
                    assertEquals("M2", context.getMchNo());
                    return true;
                });
        when(tasks.rollbackToPending(eq(3L), any(), eq(3), isNull())).thenAnswer(inv -> {
            assertEquals("M3", context.getMchNo());
            return false;
        });

        job.resendAndRollback();

        verify(tasks).casToFinish(eq(2L), eq(AllocAutoTaskStatusEnum.SKIPPED), isNull(), anyString());
        verify(tasks).rollbackToPending(eq(3L), any(), eq(3), isNull());
        verify(producer).sendDelay("T1", 0);
        verifyNoMoreInteractions(producer);
        assertFalse(context.isOpen());
    }

    @Test
    void skipsMissingMerchantAndReleasesContextAfterException() {
        when(tasks.findStaleProcessing(any(), anyInt())).thenReturn(List.of(
                task(1L, " ", 0), task(2L, "M2", 0), task(3L, "M3", 0)));
        when(tasks.rollbackToPending(eq(2L), any(), eq(1), isNull())).thenThrow(new IllegalStateException());
        when(tasks.rollbackToPending(eq(3L), any(), eq(1), isNull())).thenReturn(true);

        job.resendAndRollback();

        verify(tasks, never()).rollbackToPending(eq(1L), any(), anyInt(), any());
        verify(tasks).rollbackToPending(eq(2L), any(), eq(1), isNull());
        verify(producer).sendDelay("T3", 0);
        verifyNoMoreInteractions(producer);
        assertFalse(context.isOpen());
    }

    private AllocAutoTask task(Long id, String mchNo, int count) {
        var task = new AllocAutoTask().setTradeNo("T" + id).setExecCount(count);
        task.setId(id);
        task.setMchNo(mchNo);
        return task;
    }
}
