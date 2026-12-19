package cn.daxpay.open.platform.system.service.job;

import cn.daxpay.open.platform.system.dao.job.SystemJobRunManager;
import cn.daxpay.open.platform.system.dao.job.SystemJobRunMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;

/// # 台账巡检及历史清理。告警只走日志与只读查询。
@Slf4j
@Component
@RequiredArgsConstructor
public class JobHealthTask {

    static final String HEALTH_CODE = "jobHealthCheck";

    private final JobCatalog catalog;
    private final JobMonitorService monitor;
    private final SystemJobRunMapper mapper;
    private final SystemJobRunManager manager;

    @Scheduled(cron = "45 */5 * * * ?")
    @SchedulerLock(name = "lock:" + HEALTH_CODE, lockAtMostFor = "4m", lockAtLeastFor = "30s")
    public void check() {
        var now = OffsetDateTime.now(ZoneOffset.UTC);
        var jobs = catalog.definitions();
        var leases = new HashMap<String, Duration>();
        jobs.forEach(job -> leases.put(job.jobCode(), job.lease()));
        for (var run : mapper.runningBefore(now.minusMinutes(2))) {
            // 已下线的任务缺少当前租期，保守等一天后再收尾。
            var lease = leases.getOrDefault(run.getJobCode(), Duration.ofDays(1));
            if (JobMonitorService.timedOut(run, lease, now)) {
                run.setStatus("timeout").setEndTime(now).setErrorMsg("expired")
                        .setDurationMs(Duration.between(run.getStartTime(), now).toMillis());
                if (manager.recordFinish(run)) {
                    log.warn("定时任务执行超时: code={}, runId={}, node={}", run.getJobCode(), run.getId(), run.getNode());
                }
            }
        }
        for (var job : monitor.list(jobs, now)) {
            if ("overdue".equals(job.alertType())) {
                log.warn("定时任务长期未成功: code={}, lastSuccess={}", job.jobCode(), job.lastSuccessTime());
            }
        }
    }

    /// 每日分批清理超过 30 天的已结束记录，限制单次工作量。
    @Scheduled(cron = "25 35 3 * * ?")
    @SchedulerLock(name = "lock:jobRunCleanup", lockAtMostFor = "15m", lockAtLeastFor = "1m")
    public void cleanup() {
        var before = OffsetDateTime.now(ZoneOffset.UTC).minusDays(30);
        for (int batch = 0; batch < 100; batch++) {
            if (mapper.deleteBatch(before) < 1000) {
                break;
            }
        }
    }
}
