package cn.daxpay.open.payment.trade.runtime.service.pay.gateway;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GatewayOpenIdAuthStoreTest {
    @Test
    @SuppressWarnings("unchecked")
    void sourceExpiresAndFailuresCannotInventBuyerApp() {
        var template = Mockito.mock(StringRedisTemplate.class);
        ValueOperations<String, String> ops = Mockito.mock(ValueOperations.class);
        Mockito.when(template.opsForValue()).thenReturn(ops);
        var store = new GatewayOpenIdAuthStore(template);
        var key = "payment:cashier:alipay:mini-app:user";
        store.rememberAlipayMiniApp("user", "mini");
        Mockito.verify(ops).set(key, "mini", Duration.ofHours(2));
        Mockito.when(ops.get(key)).thenReturn("mini", null);
        assertEquals("mini", store.findAlipayMiniApp("user").orElseThrow());
        assertTrue(store.findAlipayMiniApp("user").isEmpty());
        Mockito.when(template.opsForValue()).thenThrow(new IllegalStateException());
        store.rememberAlipayMiniApp("user", "mini");
        assertTrue(store.findAlipayMiniApp("user").isEmpty());
    }
}
