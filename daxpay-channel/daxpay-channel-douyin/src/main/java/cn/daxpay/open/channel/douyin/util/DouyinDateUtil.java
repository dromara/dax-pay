package cn.daxpay.open.channel.douyin.util;

import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/// # 抖音通道日期工具(主应用侧)
///
/// 抖音接口返回的时间字段存在多种形态:
/// - RFC3339 带时区偏移: `2026-07-06T11:15:48+08:00` / `2026-07-06T03:15:48Z`
/// - 东八区无时区字面量: `2026-07-06T11:15:48` / `2026-07-06 11:15:48`
/// - 紧凑格式: `20260706111548`
///
/// 无时区字面量一律按东八区(+08:00)解释, 统一返回带偏移的 [OffsetDateTime];
/// 解析失败记 warn 并返回 null, 不抛异常打断回调/同步主链路。
/// 禁止对无时区字面量直接 [OffsetDateTime#parse](强制要求偏移量, 必抛异常)。
@Slf4j
public final class DouyinDateUtil {

    /// 东八区偏移(业务时区基线)
    private static final ZoneOffset CST = ZoneOffset.ofHours(8);

    /// 紧凑时间格式(yyyyMMddHHmmss, 无时区字面量)
    private static final DateTimeFormatter COMPACT_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private DouyinDateUtil() {
    }

    /// 解析抖音时间字符串为带偏移的 [OffsetDateTime], 解析失败返回 null(不中断业务)
    public static OffsetDateTime parseChannelTime(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        // 空格分隔的报文体统一成 ISO 的 T 分隔, 便于复用标准解析
        String normalized = text.trim().replace(' ', 'T');
        // 1. 优先按 RFC3339(带时区偏移)直接解析
        try {
            return OffsetDateTime.parse(normalized);
        } catch (DateTimeParseException ignored) {
            // 无时区偏移时走东八区字面量兜底
        }
        // 2. 无时区字面量: 先按本地时间接住再附加东八区偏移
        try {
            return LocalDateTime.parse(normalized).atOffset(CST);
        } catch (DateTimeParseException ignored) {
            // 继续回退紧凑格式
        }
        // 3. 紧凑格式 yyyyMMddHHmmss(无时区, 按东八区解释)
        try {
            return LocalDateTime.parse(normalized, COMPACT_FORMATTER).atOffset(CST);
        } catch (DateTimeParseException e) {
            log.warn("抖音通道时间解析失败, 忽略该时间字段: text={}", text);
            return null;
        }
    }
}
