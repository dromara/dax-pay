package cn.daxpay.open.platform.capability.audit.log.service.log;

import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.function.ToIntBiFunction;

/// 审计日志至少保留 60 天，每次请求用同一 UTC 截止时间分批清理。
final class AuditLogCleanup {

    private static final int MIN_DAYS = 60;
    private static final int BATCH_SIZE = 5000;

    private AuditLogCleanup() {
    }

    static void deleteByDay(int days, ToIntBiFunction<OffsetDateTime, Integer> deleteBatch) {
        if (days < MIN_DAYS) {
            // 审计日志保留天数不能少于下限
            throw new BizInfoException(CommonCode.FAIL_CODE, "log.minRetentionDays", MIN_DAYS);
        }
        var cutoff = OffsetDateTime.now(ZoneOffset.UTC).minusDays(days);
        int deleted;
        do {
            deleted = deleteBatch.applyAsInt(cutoff, BATCH_SIZE);
        } while (deleted == BATCH_SIZE);
    }
}
