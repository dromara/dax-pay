package cn.daxpay.open.channel.dougong.service.payment;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/// 汇付纯日期格式(yyyyMMdd)，统一按东八区生成通道请求和原单定位字段。
final class DougongRequestDate {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd")
            .withZone(ZoneOffset.ofHours(8));

    private DougongRequestDate() {
    }

    /// OffsetDateTime → yyyyMMdd(东八区)
    static String format(OffsetDateTime time) {
        return time == null ? null : FORMAT.format(time);
    }
}
