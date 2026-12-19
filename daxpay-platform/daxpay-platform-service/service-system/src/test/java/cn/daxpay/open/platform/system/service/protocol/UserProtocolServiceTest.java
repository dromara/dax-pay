package cn.daxpay.open.platform.system.service.protocol;

import cn.daxpay.open.platform.system.entity.config.platform.infra.PlatformWebsiteConfig;
import cn.daxpay.open.platform.system.service.config.infra.PlatformWebsiteConfigService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class UserProtocolServiceTest {

    @Test
    void keepsLiteralTitlesWithoutLoadingWebsite() {
        var service = new UserProtocolService(null, null, null, null);
        assertEquals("自定义协议", service.resolveTitle("自定义协议"));
        assertNull(service.resolveTitle(null));
    }

    @Test
    void expandsOnlySystemNameAndAllowsMissingBrand() {
        var config = new PlatformWebsiteConfig();
        var website = new PlatformWebsiteConfigService(null) {
            @Override
            public PlatformWebsiteConfig getWebsiteConfig() {
                return config;
            }
        };
        var service = new UserProtocolService(null, null, null, website);
        assertEquals("隐私政策", service.resolveTitle("${systemName} 隐私政策"));
        config.setSystemName("  钱途$1  ");
        assertEquals("钱途$1 用户协议", service.resolveTitle("${systemName} 用户协议"));
        assertEquals("钱途$1 ${other}", service.resolveTitle("${systemName} ${other}"));
    }
}
