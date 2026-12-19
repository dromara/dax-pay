package cn.daxpay.open.payment.trade.inspection;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.junit.jupiter.api.Test;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TradeInspectionJobTest {

    @Test
    void runsOneSnapshotAndPropagatesQueryFailureToJobMonitor() throws Exception {
        var method = TradeInspectionJob.class.getMethod("inspect");
        assertEquals("lock:tradeInspection", method.getAnnotation(SchedulerLock.class).name());
        assertNotNull(method.getAnnotation(Scheduled.class));
        var mapper = mock(TradeInspectionMapper.class);
        var job = new TradeInspectionJob(mapper);
        when(mapper.inspect()).thenReturn(List.of(new TradeInspectionMapper.Finding("pendingOwner", 1),
                new TradeInspectionMapper.Finding("recentPayFlow", 0))).thenThrow(new IllegalStateException());
        assertDoesNotThrow(job::inspect);
        assertThrows(IllegalStateException.class, job::inspect);
        verify(mapper, times(2)).inspect();
    }
}
