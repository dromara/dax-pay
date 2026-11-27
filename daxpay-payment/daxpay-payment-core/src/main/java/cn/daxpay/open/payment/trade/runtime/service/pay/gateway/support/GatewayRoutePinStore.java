package cn.daxpay.open.payment.trade.runtime.service.pay.gateway.support;

import cn.daxpay.open.payment.route.service.model.RouteSnapshot;
import cn.daxpay.open.platform.common.json.util.JacksonUtil;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Optional;

/// # 网关路由钉住存储
///
/// 授权/选路阶段解析出的通道商户与支付能力在此登记, 对应的下单入口优先复用同一份快照,
/// 消除「授权选到甲成员、下单重新选路落到乙成员」的分叉。快照通道商户不可用(停用/沙箱)时
/// 由路由的直接指定分支直接拒绝, 不静默换成员。
///
/// ## 键与字段
/// Redis Hash: `payment:gateway:route-pin:{业务单号}（网关订单号/码牌编码）`,
/// field 为支付项 ID(收银台)或支付方式编码(其余链路), value 为 [RouteSnapshot] 的 JSON。
///
/// ## 有效期
/// 按业务单过期时间的剩余时长加 30 分钟余量; 取不到过期时间时默认 2 小时。
///
/// ## 故障策略(fail-open)
/// Redis 读写异常一律不阻断支付: 写失败只 warn(退化为重新选路), 读失败按未命中处理。
@Slf4j
@Service
@RequiredArgsConstructor
public class GatewayRoutePinStore {

    /// 路由钉住缓存前缀(后接业务单号)
    public static final String ROUTE_PIN_KEY_PREFIX = "payment:gateway:route-pin:";

    /// 默认钉住有效期(覆盖订单有效期上限与授权到下单的常规窗口)
    public static final Duration DEFAULT_TTL = Duration.ofHours(2);

    /// 订单过期时间之外的余量
    public static final Duration EXPIRE_MARGIN = Duration.ofMinutes(30);

    private final StringRedisTemplate stringRedisTemplate;

    /// 登记路由快照
    ///
    /// @param orderNo  业务单号(网关订单号/码牌编码)
    /// @param field    钉住字段(收银台为支付项 ID, 其余为支付方式编码)
    /// @param snapshot 路由快照
    /// @param ttl      有效期, 空或非正数时用默认有效期
    public void put(String orderNo, String field, RouteSnapshot snapshot, Duration ttl) {
        if (StrUtil.isBlank(orderNo) || StrUtil.isBlank(field)
                || snapshot == null || StrUtil.isBlank(snapshot.channelMchNo())) {
            return;
        }
        Duration effectiveTtl = (ttl == null || ttl.isZero() || ttl.isNegative()) ? DEFAULT_TTL : ttl;
        try {
            String key = buildKey(orderNo);
            stringRedisTemplate.opsForHash().put(key, field, JacksonUtil.toJson(snapshot, false));
            // 整把 Hash 刷新有效期: 同一业务单的不同支付项共享同一份过期时间
            stringRedisTemplate.expire(key, effectiveTtl);
        }
        catch (RuntimeException e) {
            log.warn("路由钉住写入失败(退化为重新选路), orderNo={}, field={}, reason={}",
                    orderNo, field, e.getMessage());
        }
    }

    /// 读取路由快照, 未命中或读取失败返回空
    public Optional<RouteSnapshot> get(String orderNo, String field) {
        if (StrUtil.isBlank(orderNo) || StrUtil.isBlank(field)) {
            return Optional.empty();
        }
        try {
            Object value = stringRedisTemplate.opsForHash().get(buildKey(orderNo), field);
            if (value == null) {
                return Optional.empty();
            }
            RouteSnapshot snapshot = JacksonUtil.toBean(String.valueOf(value), RouteSnapshot.class);
            if (snapshot == null || StrUtil.isBlank(snapshot.channelMchNo())) {
                return Optional.empty();
            }
            return Optional.of(snapshot);
        }
        catch (RuntimeException e) {
            log.warn("路由钉住读取失败(按未命中处理), orderNo={}, field={}, reason={}",
                    orderNo, field, e.getMessage());
            return Optional.empty();
        }
    }

    /// 清除业务单的全部钉住(交易已落定后不再需要)
    public void delete(String orderNo) {
        if (StrUtil.isBlank(orderNo)) {
            return;
        }
        try {
            stringRedisTemplate.delete(buildKey(orderNo));
        }
        catch (RuntimeException e) {
            log.warn("路由钉住清除失败, orderNo={}, reason={}", orderNo, e.getMessage());
        }
    }

    /// 由订单过期时间推导钉住有效期: 剩余时长加 30 分钟余量, 取不到或已过期时用默认 2 小时
    ///
    /// 剩余时长按绝对时刻计算([Duration#between] 内部按 instant 比较), 与订单过期时间所带偏移无关。
    public static Duration resolveTtl(OffsetDateTime expiredTime) {
        if (expiredTime == null) {
            return DEFAULT_TTL;
        }
        Duration remaining = Duration.between(OffsetDateTime.now(), expiredTime);
        if (remaining.isZero() || remaining.isNegative()) {
            return DEFAULT_TTL;
        }
        return remaining.plus(EXPIRE_MARGIN);
    }

    /// 钉住 key: 前缀 + 业务单号
    private static String buildKey(String orderNo) {
        return ROUTE_PIN_KEY_PREFIX + orderNo;
    }
}
