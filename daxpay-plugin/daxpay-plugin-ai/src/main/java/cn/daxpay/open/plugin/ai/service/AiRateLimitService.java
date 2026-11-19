package cn.daxpay.open.plugin.ai.service;

import cn.daxpay.open.platform.core.exception.BizException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/// # AI 对话限流服务
///
/// 按用户维度做分钟级频率限制, 同步与流式端点共用同一计数.
/// 计数脚本(INCR + 首次设 TTL)逻辑与设备域 `PeriodCounterService` 一致;
/// 因 common-redis 暂无通用计数器基建, 插件内自持一份, 后续上移后删除.
@Component
@RequiredArgsConstructor
public class AiRateLimitService {

    /// 每分钟每用户最大对话次数(D 块常量, P1 迁平台配置)
    private static final int LIMIT_PER_MINUTE = 20;

    /// 计数 key 的分钟窗格式
    private static final DateTimeFormatter MINUTE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmm");

    /// 计数 key 兜底 TTL(秒), 覆盖窗口后自动清理
    private static final String TTL_SECONDS = "120";

    /// 自增 + 首次创建设置 TTL 的原子脚本
    private static final RedisScript<Long> INCR_SCRIPT =
            RedisScript.of(new ClassPathResource("lua/ai_rate_limit.lua"), Long.class);

    private final StringRedisTemplate stringRedisTemplate;

    /// 校验当前用户是否超出频率限制, 超限抛业务异常
    ///
    /// 须在请求线程调用(取 userId 与抛异常都要走全局异常处理).
    public void check(Long userId) {
        String window = MINUTE_FORMATTER.format(LocalDateTime.now());
        String key = "daxpay:ai:chat:" + window + ":user:" + userId;
        Long count = stringRedisTemplate.execute(INCR_SCRIPT, List.of(key), "1", TTL_SECONDS);
        if (count != null && count > LIMIT_PER_MINUTE) {
            // AI 助手: 调用过于频繁, 请稍后再试
            throw new BizException("error.system.ai.rateLimited");
        }
    }
}
