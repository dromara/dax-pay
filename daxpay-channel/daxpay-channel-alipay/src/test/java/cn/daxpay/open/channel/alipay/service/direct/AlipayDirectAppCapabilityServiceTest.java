package cn.daxpay.open.channel.alipay.service.direct;

import cn.daxpay.open.channel.alipay.dao.direct.AlipayDirectAppCapabilityManager;
import cn.daxpay.open.channel.alipay.dao.direct.AlipayDirectAppManager;
import cn.daxpay.open.channel.alipay.entity.direct.AlipayDirectApp;
import cn.daxpay.open.channel.alipay.entity.direct.AlipayDirectAppCapability;
import org.junit.jupiter.api.Test;
import java.io.Serializable;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AlipayDirectAppCapabilityServiceTest {
    @Test
    void onlyUseExplicitBinding() {
        var app = new AlipayDirectApp();
        var bindings = new AlipayDirectAppCapabilityManager() {
            @Override
            public Optional<AlipayDirectAppCapability> findOne(String no, String capability) {
                return no.equals("bound") ? Optional.of(new AlipayDirectAppCapability().setAlipayDirectAppId(42L))
                        : Optional.empty();
            }
        };
        var apps = new AlipayDirectAppManager() {
            @Override
            public Optional<AlipayDirectApp> findById(Serializable id) {
                return Optional.of(app);
            }

            @Override
            public java.util.List<AlipayDirectApp> listByChannelMchNoAndAppType(String no, String appType) {
                throw new AssertionError("未绑定时不得按类型推导");
            }
        };
        var service = new AlipayDirectAppCapabilityService(null, bindings, apps);
        assertTrue(service.resolveApp("unbound", "alipay_qr").isEmpty());
        assertSame(app, service.resolveApp("bound", "alipay_qr").orElseThrow());
    }
}
