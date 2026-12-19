package cn.daxpay.open.platform.system.service.config.ai;

import cn.daxpay.open.platform.system.entity.config.platform.ai.PlatformAiConfig;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlatformAiConfigServiceTest {
    @Test
    void requiresExplicitEnablement() {
        var service = new PlatformAiConfigService(null);
        var config = new PlatformAiConfig();
        assertFalse(service.isEnabled(config));
        assertFalse(service.isEnabled(config.setEnabled(false)));
        assertTrue(service.isEnabled(config.setEnabled(true)));
    }
}
