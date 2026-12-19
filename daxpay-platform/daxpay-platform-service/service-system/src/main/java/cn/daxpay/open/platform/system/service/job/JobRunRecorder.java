package cn.daxpay.open.platform.system.service.job;

import cn.daxpay.open.platform.system.dao.job.SystemJobRunManager;
import cn.daxpay.open.platform.system.entity.job.SystemJobRun;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.net.SocketTimeoutException;
import java.sql.SQLException;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.concurrent.TimeoutException;

/// # 只观察实际执行。无论起止记录是否成功，任务仍仅调用一次并保留原始返回值或异常。
@Slf4j
@Service
@RequiredArgsConstructor
public class JobRunRecorder {

    private final SystemJobRunManager manager;

    @FunctionalInterface
    public interface Action<T extends Throwable> {
        Object run() throws T;
    }

    public <T extends Throwable> Object record(String code, Action<T> action) throws T {
        SystemJobRun run = start(code);
        long begin = System.nanoTime();
        Throwable failure = null;
        try {
            return action.run();
        } catch (Throwable ex) {
            failure = ex;
            throw ex;
        } finally {
            finish(code, run, begin, failure);
        }
    }

    /// 供显式抢锁的定时任务在获锁回调中使用。
    public void recordLocked(String code, Runnable task) {
        record(code, () -> {
            task.run();
            return null;
        });
    }

    private SystemJobRun start(String code) {
        try {
            String node = ManagementFactory.getRuntimeMXBean().getName();
            var run = new SystemJobRun().setJobCode(code).setNode(node.substring(0, Math.min(node.length(), 128)))
                    .setStatus("running").setStartTime(OffsetDateTime.now(ZoneOffset.UTC));
            manager.recordStart(run);
            return run;
        } catch (Exception ex) {
            log.warn("任务起始台账写入失败，仍将执行任务: code={}, type={}", code, ex.getClass().getSimpleName());
            return null;
        }
    }

    private void finish(String code, SystemJobRun run, long begin, Throwable failure) {
        try {
            String reason = failure == null ? null : safeReason(failure);
            if (failure != null) {
                log.warn("定时任务执行失败: code={}, runId={}, reason={}", code, run == null ? null : run.getId(), reason);
            }
            if (run != null) {
                run.setStatus(failure == null ? "success" : "failed").setErrorMsg(reason)
                        .setEndTime(OffsetDateTime.now(ZoneOffset.UTC))
                        .setDurationMs(Duration.ofNanos(System.nanoTime() - begin).toMillis());
                manager.recordFinish(run);
            }
        } catch (Exception ex) {
            log.warn("任务完成台账写入失败: code={}, type={}", code, ex.getClass().getSimpleName());
        }
    }

    /// 异常消息可能含签名、请求参数或完整 SQL。只保留分类与类名，原因链限制深度。
    static String safeReason(Throwable error) {
        for (int i = 0; i < 8 && error.getCause() != null; i++) {
            error = error.getCause();
        }
        String category = switch (error) {
            case SocketTimeoutException ignored -> "timeout";
            case TimeoutException ignored -> "timeout";
            case SQLException ignored -> "database";
            case IOException ignored -> "io";
            case IllegalArgumentException ignored -> "argument";
            case SecurityException ignored -> "security";
            default -> "failure";
        };
        String type = error.getClass().getSimpleName();
        return type.matches("[a-zA-Z0-9_$]{1,120}") ? category + ":" + type : category;
    }
}
