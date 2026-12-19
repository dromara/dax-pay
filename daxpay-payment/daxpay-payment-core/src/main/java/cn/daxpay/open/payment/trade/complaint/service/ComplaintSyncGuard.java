package cn.daxpay.open.payment.trade.complaint.service;

import cn.daxpay.open.payment.trade.complaint.enums.ComplaintApiScopeEnum;
import cn.daxpay.open.platform.common.config.properties.PlatformConfigProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

/// # 投诉同步限流防护
///
/// 基于 Redis 提供四类商户维度防护(多实例共享):
/// - **due 键**: 记录商户下次可轮询时间, 已开启回调的商户按兜底间隔、未开启的按常规间隔;
/// - **冷却键**: 通道返回 429 后按连续失败次数做指数退避(带抖动), 冷却期内不再调用通道;
/// - **连续失败计数**: 成功调用后清零, 用于计算下一次冷却时长;
/// - **分钟级限流**: 按商户 + 接口 + 分钟计数, 防止多实例/手动与回调并发叠加超过官方限额。
///
/// 所有 Redis 操作均 fail-open: 读取失败按"未到期/未冷却/允许调用"处理并打 WARN,
/// 不因限流防护本身阻断投诉同步。
@Slf4j
@Service
@RequiredArgsConstructor
public class ComplaintSyncGuard {

    /// 商户同步到期键前缀
    private static final String KEY_DUE = "complaint:sync:due:";

    /// 商户接口冷却键前缀(后接 scope)
    private static final String KEY_COOLDOWN = "complaint:sync:cooldown:";

    /// 连续限流次数键前缀(后接 scope)
    private static final String KEY_ATTEMPTS = "complaint:sync:rl-attempts:";

    /// 分钟级限流键前缀(后接 scope)
    private static final String KEY_MINUTE = "complaint:sync:rl:";

    /// 一次性标记键前缀(临期提醒去重 / 回复幂等)
    private static final String KEY_ALERT = "complaint:alert:";

    /// 连续限流次数键有效期
    private static final Duration ATTEMPTS_TTL = Duration.ofHours(24);

    /// 分钟级限流键有效期(覆盖当前分钟即可)
    private static final Duration MINUTE_KEY_TTL = Duration.ofMinutes(2);

    /// 冷却最小保护值(避免抖动后过短)
    private static final long MIN_COOLDOWN_MILLIS = 1000L;

    /// 分钟键时间格式
    private static final DateTimeFormatter MINUTE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmm");

    private final StringRedisTemplate stringRedisTemplate;
    private final PlatformConfigProperties platformConfigProperties;

    /// 是否到达同步时间(due 键不存在即到期)
    public boolean isDue(String channelMchNo) {
        try {
            return !Boolean.TRUE.equals(stringRedisTemplate.hasKey(KEY_DUE + channelMchNo));
        } catch (Exception e) {
            log.warn("投诉同步 due 键读取失败, 按到期处理: channelMchNo={}", channelMchNo, e);
            return true;
        }
    }

    /// 标记商户本轮已同步: 写入 due 键, TTL 为间隔预留 30 秒余量, 避免 cron 抖动导致连续跳过
    public void markSynced(String channelMchNo, Duration interval) {
        try {
            Duration ttl = interval.minusSeconds(30);
            if (ttl.isNegative() || ttl.isZero()) {
                ttl = interval;
            }
            stringRedisTemplate.opsForValue().set(KEY_DUE + channelMchNo, "1", ttl);
        } catch (Exception e) {
            log.warn("投诉同步 due 键写入失败: channelMchNo={}, interval={}", channelMchNo, interval, e);
        }
    }

    /// 冷却剩余秒数(无冷却返回空)
    public Optional<Long> cooldownRemainingSeconds(ComplaintApiScopeEnum scope, String channelMchNo) {
        try {
            Long ttl = stringRedisTemplate.getExpire(this.cooldownKey(scope, channelMchNo), TimeUnit.SECONDS);
            return ttl != null && ttl > 0 ? Optional.of(ttl) : Optional.empty();
        } catch (Exception e) {
            log.warn("投诉限流冷却键读取失败, 按未冷却处理: scope={}, channelMchNo={}", scope, channelMchNo, e);
            return Optional.empty();
        }
    }

    /// 记录一次限流: 连续失败次数 +1, 按 2 的幂次计算冷却(封顶 + 抖动), 写冷却键并返回冷却时长
    public Duration recordRateLimit(ComplaintApiScopeEnum scope, String channelMchNo) {
        try {
            Long attempts = stringRedisTemplate.opsForValue().increment(this.attemptsKey(scope, channelMchNo));
            if (attempts != null && attempts == 1L) {
                stringRedisTemplate.expire(this.attemptsKey(scope, channelMchNo), ATTEMPTS_TTL);
            }
            // 连续次数封顶 10 次, 避免移位溢出
            long times = attempts == null ? 1L : Math.min(attempts, 10L);
            long base = platformConfigProperties.getComplaintRateLimitCooldownBase().toMillis();
            long max = platformConfigProperties.getComplaintRateLimitCooldownMax().toMillis();
            long cooldown = Math.min(base * (1L << (times - 1)), max);
            double jitter = platformConfigProperties.getComplaintRateLimitCooldownJitter();
            if (jitter > 0) {
                double factor = 1 + ThreadLocalRandom.current().nextDouble(-jitter, jitter);
                cooldown = (long) (cooldown * factor);
            }
            Duration duration = Duration.ofMillis(Math.max(cooldown, MIN_COOLDOWN_MILLIS));
            stringRedisTemplate.opsForValue().set(this.cooldownKey(scope, channelMchNo), "1", duration);
            return duration;
        } catch (Exception e) {
            log.warn("投诉限流冷却写入失败: scope={}, channelMchNo={}", scope, channelMchNo, e);
            return platformConfigProperties.getComplaintRateLimitCooldownBase();
        }
    }

    /// 调用成功后清除连续失败计数与冷却
    public void resetRateLimit(ComplaintApiScopeEnum scope, String channelMchNo) {
        try {
            stringRedisTemplate.delete(List.of(this.attemptsKey(scope, channelMchNo),
                    this.cooldownKey(scope, channelMchNo)));
        } catch (Exception e) {
            log.warn("投诉限流冷却清理失败: scope={}, channelMchNo={}", scope, channelMchNo, e);
        }
    }

    /// 分钟级集中限流: 返回 true 表示本次允许调用
    public boolean tryAcquire(ComplaintApiScopeEnum scope, String channelMchNo) {
        try {
            String key = KEY_MINUTE + scope.getCode() + ":" + channelMchNo + ":"
                    + MINUTE_FORMAT.format(LocalDateTime.now());
            Long count = stringRedisTemplate.opsForValue().increment(key);
            if (count != null && count == 1L) {
                stringRedisTemplate.expire(key, MINUTE_KEY_TTL);
            }
            return count == null || count <= this.minuteLimit(scope);
        } catch (Exception e) {
            log.warn("投诉分钟限流读取失败, 放行调用: scope={}, channelMchNo={}", scope, channelMchNo, e);
            return true;
        }
    }

    /// 分钟级上限(按接口类型取配置)
    private int minuteLimit(ComplaintApiScopeEnum scope) {
        return switch (scope) {
            case LIST -> platformConfigProperties.getComplaintListRateLimitPerMinute();
            case DETAIL -> platformConfigProperties.getComplaintDetailRateLimitPerMinute();
            case FEEDBACK -> platformConfigProperties.getComplaintFeedbackRateLimitPerMinute();
        };
    }

    /// 一次性提醒标记: 键不存在时写入并返回 true, 已存在返回 false
    ///
    /// 用于临期提醒去重(同一投诉的首响/完结临期各提醒一次); Redis 异常时返回 false,
    /// 宁可漏提醒也不在每轮扫描重复轰炸, 超时判定另有数据库标记兜底。
    public boolean markAlertOnce(String key, Duration ttl) {
        try {
            return Boolean.TRUE.equals(stringRedisTemplate.opsForValue()
                    .setIfAbsent(KEY_ALERT + key, "1", ttl));
        } catch (Exception e) {
            log.warn("投诉提醒去重键写入失败, 跳过本次提醒: key={}", key, e);
            return false;
        }
    }

    /// 业务幂等标记: 键不存在时写入并返回 true, 已存在返回 false
    ///
    /// 用于回复防连点(同内容 60 秒窗口); 与提醒标记相反, Redis 异常时返回 true(放行),
    /// 幂等只做冗余保护, 不应因缓存故障阻断正常业务。
    public boolean tryMarkOnce(String key, Duration ttl) {
        try {
            return Boolean.TRUE.equals(stringRedisTemplate.opsForValue()
                    .setIfAbsent(KEY_ALERT + key, "1", ttl));
        } catch (Exception e) {
            log.warn("投诉幂等键写入失败, 放行本次操作: key={}", key, e);
            return true;
        }
    }

    /// 通道已确认受理，将待核实标记缩短到普通回复防连点窗口。
    public void shortenOnce(String key, Duration ttl) {
        try {
            stringRedisTemplate.expire(KEY_ALERT + key, ttl);
        } catch (Exception e) {
            log.warn("投诉回复防重窗口更新失败，保留原标记", e);
        }
    }

    /// 释放一次性标记(业务失败时允许立即重试)
    public void clearOnce(String key) {
        try {
            stringRedisTemplate.delete(KEY_ALERT + key);
        } catch (Exception e) {
            log.warn("投诉一次性标记清理失败: key={}", key, e);
        }
    }

    /// 冷却键
    private String cooldownKey(ComplaintApiScopeEnum scope, String channelMchNo) {
        return KEY_COOLDOWN + scope.getCode() + ":" + channelMchNo;
    }

    /// 连续失败计数键
    private String attemptsKey(ComplaintApiScopeEnum scope, String channelMchNo) {
        return KEY_ATTEMPTS + scope.getCode() + ":" + channelMchNo;
    }
}
