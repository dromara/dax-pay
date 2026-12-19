package cn.daxpay.open.platform.system.service.job;

import cn.daxpay.open.platform.system.entity.job.SystemJobRun;
import org.junit.jupiter.api.Test;

import java.net.SocketTimeoutException;
import java.time.Duration;
import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

class JobHealthTest {

    private final OffsetDateTime now = OffsetDateTime.parse("2026-12-19T10:00:00Z");
    private final JobCatalog.Definition pay = new JobCatalog.Definition("pay", "0 */1 * * * ?", "50s");
    private final Duration threshold = pay.overdueThreshold(now);

    @Test
    void globalRecoveryAndCurrentHealthCheckDoNotRaiseFalseAlerts() {
        var old = now.minusDays(5);
        var success = new SystemJobRun().setStartTime(old).setStatus("success");
        var check = new JobCatalog.Definition(JobHealthTask.HEALTH_CODE, "45 */5 * * * ?", "4m");
        assertEquals(Duration.ofMinutes(30), threshold);
        assertEquals(Duration.ofDays(3),
                new JobCatalog.Definition("daily", "0 30 2 * * ?", "30m").overdueThreshold(now));
        assertNull(JobMonitorService.alertType(check, success, old, threshold, null, now));
        assertNull(JobMonitorService.alertType(pay, success, old, threshold, now.minusMinutes(29), now));
        assertEquals("overdue", JobMonitorService.alertType(pay, success, old, threshold, now.minusMinutes(31), now));
        assertNull(JobMonitorService.alertType(pay, null, null, null, null, now));
        assertNull(JobMonitorService.alertType(pay, success, null, null, null, now));
    }

    @Test
    void gracePeriodDoesNotHideTimedOutOrFailedJobs() {
        var running = new SystemJobRun().setStatus("running").setStartTime(now.minusSeconds(170));
        assertNull(JobMonitorService.alertType(pay, running, now.minusDays(1), threshold, null, now));
        running.setStartTime(now.minusSeconds(171));
        assertEquals("timeout", JobMonitorService.alertType(pay, running, null, null, now, now));
        running.setStatus("failed");
        assertEquals("failed", JobMonitorService.alertType(pay, running, null, null, now, now));
    }

    @Test
    void onlyReportsKnownErrorCategoriesAndSafeExceptionTypes() {
        String value = JobRunRecorder.safeReason(new RuntimeException("phone=secret", new SocketTimeoutException("password=secret")));
        assertEquals("timeout:SocketTimeoutException", value);
        var row = new SystemJobRun().setStatus("failed").setErrorMsg("unknown:password=secret");
        assertFalse(JobMonitorService.reason(row).contains("secret"));
    }
}
