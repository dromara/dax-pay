package cn.daxpay.open.platform.system.result.job;

import java.time.OffsetDateTime;

/// # 单次运行记录
public record JobRunResult(Long id, String jobCode, String jobName, String node, String status,
                           OffsetDateTime startTime, OffsetDateTime endTime, Long durationMs, String errorMsg) {}
