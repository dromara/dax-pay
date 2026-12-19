package cn.daxpay.open.payment.trade.runtime.service.close;

import java.time.OffsetDateTime;

/// 首次失败后的绝对分钟数。停机恢复时只认领最近的一个到期点。
final class CloseRetryPolicy {
    private static final int[] MINUTES = {
            5, 15, 30, 60, 120, 240, 480, 720, 1080, 1440,
            2160, 2880, 3600, 4320, 5760, 7200, 8640, 10080
    };

    static int stage(OffsetDateTime first, OffsetDateTime now) {
        int index = 0;
        while (index < MINUTES.length && !now.isBefore(first.plusMinutes(MINUTES[index]))) {
            index++;
        }
        return index;
    }

    static OffsetDateTime next(OffsetDateTime first, int stage) {
        return stage >= MINUTES.length ? null : first.plusMinutes(MINUTES[stage]);
    }

    static boolean due(CloseRetry row, OffsetDateTime now) {
        return "waiting".equals(row.getStatus()) && row.getNextRetryTime() != null
                && !row.getNextRetryTime().isAfter(now)
                && stage(row.getFirstFailureTime(), now) > row.getRetryStage();
    }
}
