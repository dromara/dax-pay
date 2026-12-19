package cn.daxpay.open.payment.trade.runtime.service.pay.gateway;

import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;

/// 只记录支付宝收银台认证时实际使用的小程序 AppId，不能用请求自报的应用作为其他订单的认证来源。
@Slf4j
@Service
@RequiredArgsConstructor
public class GatewayOpenIdAuthStore {

    private static final String PREFIX = "payment:cashier:alipay:mini-app:";
    private static final Duration TIMEOUT = Duration.ofHours(2);

    private final StringRedisTemplate redis;

    public void rememberAlipayMiniApp(String openId, String appId) {
        if (StrUtil.hasBlank(openId, appId)) {
            return;
        }
        try {
            redis.opsForValue().set(PREFIX + openId, appId, TIMEOUT);
        } catch (RuntimeException e) {
            // 认证已经成功，缓存异常不阻断获取用户标识
            log.warn("支付宝收银台小程序认证来源写入失败: {}", e.getClass().getSimpleName());
        }
    }

    public Optional<String> findAlipayMiniApp(String openId) {
        if (StrUtil.isBlank(openId)) {
            return Optional.empty();
        }
        try {
            return Optional.ofNullable(redis.opsForValue().get(PREFIX + openId)).filter(StrUtil::isNotBlank);
        } catch (RuntimeException e) {
            log.warn("支付宝收银台小程序认证来源读取失败: {}", e.getClass().getSimpleName());
            return Optional.empty();
        }
    }
}
