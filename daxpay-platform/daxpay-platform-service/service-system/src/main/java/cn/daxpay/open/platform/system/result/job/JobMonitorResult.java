package cn.daxpay.open.platform.system.result.job;

import java.time.OffsetDateTime;

/// # 任务运行概况。告警类型为 failed、timeout 或 overdue，无告警时为空。
public record JobMonitorResult(String jobCode, String jobName, String schedule, String lockAtMostFor,
                               JobRunResult latest, OffsetDateTime lastSuccessTime, boolean alert, String alertType) {}
