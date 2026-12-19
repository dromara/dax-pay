package cn.daxpay.open.channel.alipay.service.direct;

import cn.daxpay.open.channel.alipay.dao.direct.AlipayDirectAppKeyConfigManager;
import cn.daxpay.open.channel.alipay.dao.direct.AlipayDirectAppManager;
import cn.daxpay.open.channel.alipay.entity.direct.AlipayDirectApp;
import cn.daxpay.open.channel.alipay.entity.direct.AlipayDirectAppKeyConfig;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import org.junit.jupiter.api.Test;

import java.io.Serializable;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AlipayDirectAppKeyConfigServiceTest {
    @Test
    void resolvedSignerUsesItsOwnKeysAndCreatesSandboxConfigOnlyWhenMissing() {
        var signer = new AlipayDirectApp().setChannelMchNo("c");
        signer.setId(9L);
        signer.setMchNo("m");
        var production = new AlipayDirectAppKeyConfig().setSandbox(false);
        var keys = new AlipayDirectAppKeyConfigManager() {
            AlipayDirectAppKeyConfig saved;

            @Override
            public Optional<AlipayDirectAppKeyConfig> findByAlipayDirectAppIdAndSandbox(Long id, boolean sandbox) {
                assertEquals(9L, id);
                return sandbox ? Optional.empty() : Optional.of(production);
            }

            @Override
            public int save(AlipayDirectAppKeyConfig config) {
                saved = config;
                return 1;
            }
        };
        var service = new AlipayDirectAppKeyConfigService(keys, null);
        assertSame(production, service.findForResolvedApp(signer, false));
        var sandbox = service.findForResolvedApp(signer, true);
        assertSame(sandbox, keys.saved);
        assertEquals(Boolean.TRUE, sandbox.getSandbox());
        assertEquals("c", sandbox.getChannelMchNo());
        assertEquals("m", sandbox.getMchNo());
        assertEquals(9L, sandbox.getAlipayDirectAppId());
    }

    @Test
    void lookupByIdStillRequiresAnExistingApplication() {
        var apps = new AlipayDirectAppManager() {
            @Override
            public Optional<AlipayDirectApp> findById(Serializable id) {
                return Optional.empty();
            }
        };
        var service = new AlipayDirectAppKeyConfigService(null, apps);
        assertThrows(DataNotExistException.class, () -> service.findByAlipayDirectAppId(9L, false));
    }
}
