package cn.daxpay.open.platform.system.service.job;

import cn.daxpay.open.platform.common.redis.configuration.ShedLockConfiguration;
import cn.daxpay.open.platform.system.dao.job.SystemJobRunManager;
import cn.daxpay.open.platform.system.entity.job.SystemJobRun;
import net.javacrumbs.shedlock.core.LockProvider;
import net.javacrumbs.shedlock.spring.annotation.EnableSchedulerLock;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JobRunAspectTest {

    @Configuration(proxyBeanMethods = false)
    @EnableAspectJAutoProxy(proxyTargetClass = true)
    @EnableSchedulerLock(defaultLockAtMostFor = "5m", order = ShedLockConfiguration.LOCK_ORDER)
    @EnableScheduling
    static class TestConfig {}

    static class Probe {

        private int calls;
        private RuntimeException error;

        @Scheduled(fixedDelay = 300000, initialDelay = 3600000)
        @SchedulerLock(name = "lock:probe", lockAtMostFor = "4m")
        public String run() {
            calls++;
            if (error != null) {
                throw error;
            }
            return "business";
        }

        public int calls() {
            return calls;
        }

        public void failWith(RuntimeException ex) {
            error = ex;
        }
    }

    static class RecordingManager extends SystemJobRunManager {
        int starts;
        int finishes;
        SystemJobRun latest;
        boolean failStart;
        boolean failFinish;

        @Override
        public void recordStart(SystemJobRun run) {
            starts++;
            if (failStart) {
                throw new IllegalStateException();
            }
            run.setId(1L);
        }

        @Override
        public boolean recordFinish(SystemJobRun run) {
            finishes++;
            if (failFinish) {
                throw new IllegalStateException();
            }
            latest = run;
            return true;
        }
    }

    @Test
    void springLockAdvisorMustRunBeforeRecordingAndExposeResolvedSchedule() {
        var manager = new RecordingManager();
        var acquired = new AtomicBoolean();
        try (var context = new AnnotationConfigApplicationContext()) {
            context.registerBean(LockProvider.class, () -> lock -> acquired.get() ? Optional.of(() -> {}) : Optional.empty());
            context.registerBean(JobRunRecorder.class, () -> new JobRunRecorder(manager));
            context.register(TestConfig.class, JobRunAspect.class, JobCatalog.class, Probe.class);
            context.refresh();
            var definitions = context.getBean(JobCatalog.class).definitions();
            assertEquals(1, definitions.size());
            assertEquals("probe", definitions.getFirst().jobCode());
            assertEquals("fixedDelay=PT5M", definitions.getFirst().schedule());
            var job = context.getBean(Probe.class);
            assertNull(job.run());
            assertEquals(0, job.calls());
            assertEquals(0, manager.starts);

            acquired.set(true);
            assertEquals("business", job.run());
            assertEquals(1, manager.starts);
            assertEquals(1, manager.finishes);
            assertEquals("success", manager.latest.getStatus());

            var failure = new IllegalStateException("access_token=secret");
            job.failWith(failure);
            assertSame(failure, assertThrows(IllegalStateException.class, job::run));
            assertEquals(2, job.calls());
            assertEquals(2, manager.finishes);
            assertEquals("failed", manager.latest.getStatus());
            assertFalse(manager.latest.getErrorMsg().contains("secret"));
            assertEquals("failure:IllegalStateException", manager.latest.getErrorMsg());
        }
    }

    @Test
    void ledgerFailureNeverRetriesOrMasksBusinessResult() {
        var manager = new RecordingManager();
        var recorder = new JobRunRecorder(manager);
        var job = new Probe();
        manager.failStart = true;
        assertEquals("business", recorder.record("code", job::run));
        assertEquals(0, manager.finishes);
        manager.failStart = false;
        manager.failFinish = true;
        var failure = new IllegalStateException("original");
        job.failWith(failure);
        assertSame(failure, assertThrows(IllegalStateException.class, () -> recorder.recordLocked("code", job::run)));
        assertEquals(2, job.calls());
        assertEquals(1, manager.finishes);
    }
}
