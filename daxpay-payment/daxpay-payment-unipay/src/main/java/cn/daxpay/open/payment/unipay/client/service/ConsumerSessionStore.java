package cn.daxpay.open.payment.unipay.client.service;

import cn.daxpay.open.platform.common.json.util.JacksonUtil;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Objects;

/// # 消费端会话存储
///
/// 收银台小程序认证([cn.daxpay.open.payment.trade.runtime.service.pay.gateway.CashierAuthService])成功后,
/// 由服务端发放消费端会话令牌(Redis), 消费端后续查询接口只认 `Authorization: Bearer <token>`,
/// 服务端据此取回 `(appId, channel, openId)` 身份三元组, 前端不再裸传身份参数,
/// 从根本上消除伪造他人 openId 查询的可能。
///
/// 会话以随机 UUID 为 key 后缀存入 Redis, 每次校验成功滑动续期, 过期后消费端需重新走
/// `/client/consumer/auth` 授权换新令牌。本机制与后台登录的 Sa-Token(`Accesstoken`)体系完全独立。
/// 日志一律不打印令牌值, 避免令牌泄漏到日志采集链路。
@Slf4j
@Service
@RequiredArgsConstructor
public class ConsumerSessionStore {

    /// 消费端会话缓存前缀
    public static final String CONSUMER_SESSION_KEY_PREFIX = "payment:consumer-session:";

    /// 会话有效期(每次校验成功后滑动续期)
    public static final Duration SESSION_TIMEOUT = Duration.ofMinutes(30);

    /// Bearer 令牌前缀(解析时大小写不敏感)
    private static final String BEARER_PREFIX = "Bearer ";

    private final RedisTemplate<String, Object> redisTemplate;

    /// 消费端会话内容: 身份三元组
    ///
    /// 序列化格式为 JSON, 字段名即对外契约; 不存放任何凭据/密钥。
    /// 平台档认证无商户应用维度, `appId` 允许为空。
    public record ConsumerSession(String appId, String channel, String openId) {
    }

    /// 创建会话并返回令牌(令牌为随机 UUID, 与身份无关联)
    public String create(String appId, String channel, String openId) {
        String token = IdUtil.fastSimpleUUID();
        redisTemplate.opsForValue().set(
                CONSUMER_SESSION_KEY_PREFIX + token,
                new ConsumerSession(appId, channel, openId),
                SESSION_TIMEOUT);
        // 日志不打印令牌值, 仅记录身份维度便于排查
        log.debug("消费端会话已创建: channel={}, appId={}", channel, appId);
        return token;
    }

    /// 根据令牌加载会话, 空令牌/不存在/已过期返回 null; 有效会话滑动续期
    public ConsumerSession load(String token) {
        if (StrUtil.isBlank(token)) {
            return null;
        }
        String key = CONSUMER_SESSION_KEY_PREFIX + token;
        var cached = redisTemplate.opsForValue().get(key);
        if (Objects.isNull(cached)) {
            return null;
        }
        ConsumerSession session = JacksonUtil.convert(cached, ConsumerSession.class);
        // 滑动续期: 每次校验成功后重置有效期
        redisTemplate.expire(key, SESSION_TIMEOUT);
        return session;
    }

    /// 解析 `Authorization: Bearer <token>` 并加载会话, 失败抛认证异常
    ///
    /// 令牌缺失/格式不合法/无效/过期统一按认证失败报错(业务码 10401), 由消费端重新走授权接口。
    public ConsumerSession requireSession(String authorization) {
        String token = this.parseBearer(authorization);
        ConsumerSession session = this.load(token);
        if (session == null) {
            // 消费端: 会话已过期, 请重新授权
            throw new BizInfoException(CommonErrorCode.AUTHENTICATION_FAIL, "error.auth.consumerSessionExpired");
        }
        return session;
    }

    /// 移除会话(消费端主动退出授权时调用)
    public void remove(String token) {
        if (StrUtil.isBlank(token)) {
            return;
        }
        redisTemplate.delete(CONSUMER_SESSION_KEY_PREFIX + token);
        log.debug("消费端会话已移除");
    }

    /// 从 Authorization 头解析 Bearer 令牌, 前缀大小写不敏感, 不匹配返回 null
    private String parseBearer(String authorization) {
        if (StrUtil.isBlank(authorization)) {
            return null;
        }
        String header = authorization.trim();
        // 前缀大小写不敏感(regionMatches 的 ignoreCase=true)
        if (header.length() > BEARER_PREFIX.length()
                && header.regionMatches(true, 0, BEARER_PREFIX, 0, BEARER_PREFIX.length())) {
            return header.substring(BEARER_PREFIX.length()).trim();
        }
        return null;
    }
}
