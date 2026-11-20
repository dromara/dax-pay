package cn.daxpay.open.plugin.ai.tool;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/// # AI 工具输出共享格式化
///
/// 全部工具组共用的文本格式化口径: 金额分转元、时间转东八区展示、空值兜底,
/// 保证不同工具返回给模型的文本风格一致。
public final class ToolFormatSupport {

    /// 展示时区(GMT+8, 对外信息固定东八区)
    private static final ZoneOffset DISPLAY_OFFSET = ZoneOffset.ofHours(8);

    /// 展示时间格式
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private ToolFormatSupport() {
    }

    /// 金额分转元(保留两位小数, 空值记 0.00)
    public static String yuan(Long fen) {
        if (Objects.isNull(fen)) {
            return "0.00";
        }
        return BigDecimal.valueOf(fen)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
                .toPlainString();
    }

    /// 百分比展示(保留 1 位小数, 空值记 0.0)
    public static String percent(Double rate) {
        if (Objects.isNull(rate)) {
            return "0.0";
        }
        return BigDecimal.valueOf(rate).setScale(1, RoundingMode.HALF_UP).toPlainString();
    }

    /// 空值兜底(空串转 -)
    public static String text(String value) {
        return Objects.isNull(value) || value.isBlank() ? "-" : value;
    }

    /// 时间转东八区展示格式
    public static String time(OffsetDateTime time) {
        if (Objects.isNull(time)) {
            return "-";
        }
        return time.withOffsetSameInstant(DISPLAY_OFFSET).format(TIME_FORMATTER);
    }

    /// 日期字面量直通(yyyy-MM-dd, 空值转 -)
    public static String date(String date) {
        return text(date);
    }

    /// 计数空值兜底
    public static long nvl(Long value) {
        return Objects.isNull(value) ? 0L : value;
    }

    /// 布尔空值兜底
    public static String bool(Boolean value) {
        if (Objects.isNull(value)) {
            return "-";
        }
        return value ? "是" : "否";
    }
}
