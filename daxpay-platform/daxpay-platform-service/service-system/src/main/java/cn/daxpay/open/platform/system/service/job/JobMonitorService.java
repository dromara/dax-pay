package cn.daxpay.open.platform.system.service.job;

import cn.daxpay.open.platform.common.i18n.util.I18nUtil;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import cn.daxpay.open.platform.system.dao.job.SystemJobRunManager;
import cn.daxpay.open.platform.system.dao.job.SystemJobRunMapper;
import cn.daxpay.open.platform.system.entity.job.SystemJobRun;
import cn.daxpay.open.platform.system.param.job.JobRunQuery;
import cn.daxpay.open.platform.system.result.job.JobMonitorResult;
import cn.daxpay.open.platform.system.result.job.JobRunResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/// # 只读任务概况和执行历史
@Service
@RequiredArgsConstructor
public class JobMonitorService {

    private static final long RECOVERY_GAP_MINUTES = 30;
    private static final Set<String> ERROR_TYPES = Set.of("timeout", "database", "io", "security", "argument", "failure");

    private final JobCatalog catalog;
    private final SystemJobRunMapper mapper;
    private final SystemJobRunManager manager;

    public PageResult<JobRunResult> page(PageParam page, JobRunQuery query) {
        page.setCurrent(Math.max(page.getCurrent(), 1));
        page.setSize(Math.clamp(page.getSize(), 1, 200));
        var found = manager.page(page, query);
        return new PageResult<JobRunResult>().setRecords(found.getRecords().stream().map(this::result).toList())
                .setCurrent(found.getCurrent()).setSize(found.getSize()).setTotal(found.getTotal());
    }

    public List<JobMonitorResult> list() {
        return list(catalog.definitions(), OffsetDateTime.now(ZoneOffset.UTC));
    }

    List<JobMonitorResult> list(List<JobCatalog.Definition> definitions, OffsetDateTime now) {
        Map<String, SystemJobRun> latest = new HashMap<>();
        mapper.latest().forEach(run -> latest.put(run.getJobCode(), run));
        Map<String, OffsetDateTime> success = new HashMap<>();
        mapper.lastSuccess().forEach(run -> success.put(run.getJobCode(), run.getEndTime()));
        Map<String, Duration> thresholds = new HashMap<>();
        Duration lookback = Duration.ZERO;
        for (var job : definitions) {
            var last = success.get(job.jobCode());
            if (last != null) {
                Duration threshold = job.overdueThreshold(now);
                thresholds.put(job.jobCode(), threshold);
                if (last.plus(threshold).isBefore(now) && threshold.compareTo(lookback) > 0) {
                    lookback = threshold;
                }
            }
        }
        // 全局停机后从首条真实执行重新计时；向前多取一个中断窗口，不能把查询边界当作停机。
        OffsetDateTime recovery = lookback.isZero() ? null : mapper.latestRecovery(
                now.minus(lookback).minusMinutes(RECOVERY_GAP_MINUTES), now, RECOVERY_GAP_MINUTES);
        return definitions.stream().map(job -> {
            String code = job.jobCode();
            var run = latest.get(code);
            var last = success.get(code);
            String alert = alertType(job, run, last, thresholds.get(code), recovery, now);
            return new JobMonitorResult(code, name(code), job.schedule(), job.lockAtMostFor(),
                    run == null ? null : result(run), last, alert != null, alert);
        }).toList();
    }

    static String alertType(JobCatalog.Definition job, SystemJobRun run, OffsetDateTime success, Duration threshold,
                            OffsetDateTime recovery, OffsetDateTime now) {
        if (run == null) {
            return null;
        }
        if ("running".equals(run.getStatus())) {
            // 本次尚未结束，不能据此判定最近一次成功已过期。
            return timedOut(run, job.lease(), now) ? "timeout" : null;
        }
        if ("failed".equals(run.getStatus()) || "timeout".equals(run.getStatus())) {
            return run.getStatus();
        }
        // 巡检执行结束后才写入本次成功，禁止对自身做逾期检查。
        if (JobHealthTask.HEALTH_CODE.equals(job.jobCode()) || success == null || threshold == null) {
            return null;
        }
        return success.plus(threshold).isBefore(now)
                && (recovery == null || recovery.plus(threshold).isBefore(now)) ? "overdue" : null;
    }

    static boolean timedOut(SystemJobRun run, Duration lease, OffsetDateTime now) {
        return run.getStartTime().plus(lease).plusMinutes(2).isBefore(now);
    }

    private JobRunResult result(SystemJobRun run) {
        return new JobRunResult(run.getId(), run.getJobCode(), name(run.getJobCode()), run.getNode(), run.getStatus(),
                run.getStartTime(), run.getEndTime(), run.getDurationMs(), reason(run));
    }

    private String name(String code) {
        // 语言包按任务编码维护；新增或已下线任务没有译名时保留编码。
        String key = "job.name." + code.replace(':', '.');
        String label = I18nUtil.get(key);
        return key.equals(label) ? code : label;
    }

    static String reason(SystemJobRun run) {
        if ("timeout".equals(run.getStatus())) {
            // 执行超过锁租期与宽限期
            return I18nUtil.get("job.error.expired");
        }
        if (!"failed".equals(run.getStatus())) {
            return null;
        }
        String value = run.getErrorMsg();
        String[] parts = value == null ? new String[0] : value.split(":", 2);
        // 不直接返回历史错误原文。仅允许约定的错误分类和异常类名。
        String type = parts.length > 0 && ERROR_TYPES.contains(parts[0]) ? parts[0] : "failure";
        String label = I18nUtil.get("job.error." + type);
        return parts.length == 2 && type.equals(parts[0]) && parts[1].matches("[a-zA-Z0-9_$]{1,120}")
                ? label + " (" + parts[1] + ")" : label;
    }
}
