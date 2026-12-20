package cn.daxpay.open.channel.hmpay.service.payment;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/// 杉德纯日期时间格式(yyyyMMddHHmmss)，统一按东八区生成通道请求和原单定位字段。
final class HmpayRequestDate {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss")
            .withZone(ZoneOffset.ofHours(8));

    private HmpayRequestDate() {
    }

    /// OffsetDateTime → yyyyMMddHHmmss(东八区)
    static String format(OffsetDateTime time) {
        return time == null ? null : FORMAT.format(time);
    }
}
