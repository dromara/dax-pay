package cn.daxpay.open.platform.iam.service.social;

import cn.daxpay.open.platform.core.exception.operation.OperationFailException;
import cn.daxpay.open.platform.iam.dao.social.SocialLoginConfigManager;
import cn.daxpay.open.platform.iam.entity.social.SocialLoginConfig;
import cn.daxpay.open.platform.iam.param.social.SocialLoginConfigParam;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SocialLoginConfigServiceTest {
    private final SocialLoginConfigManager manager = mock(SocialLoginConfigManager.class);
    private final SocialLoginConfigService service = new SocialLoginConfigService(manager);

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void updatesStandardPlatformWithoutResubmittingSecret(boolean enabled) {
        var config = new SocialLoginConfig().setSource("github").setConfigured(true).setEnabled(!enabled)
                .setClientId("id").setClientSecret("stored");
        when(manager.findBySource("github")).thenReturn(Optional.of(config));
        service.update(new SocialLoginConfigParam().setSource("github").setClientId("id").setEnabled(enabled));
        verify(manager).updateById(config);
        assertEquals(enabled, config.getEnabled());
        assertTrue(config.isConfigured());
        // 按 NOT_NULL 更新，未提交的密钥不参与数据库写入。
        assertNull(config.getClientSecret());
    }

    @Test
    void cannotEnableStandardPlatformWithOnlyASwitch() {
        var param = new SocialLoginConfigParam().setSource("github").setEnabled(true);
        assertThrows(OperationFailException.class, () -> service.update(param));
        verify(manager, never()).updateById(any());
    }

    @ParameterizedTest
    @ValueSource(strings = {"alipay", "weChat"})
    void redirectPlatformOnlyUsesSwitch(String source) {
        var config = new SocialLoginConfig().setSource(source);
        when(manager.findBySource(source)).thenReturn(Optional.of(config));
        service.update(new SocialLoginConfigParam().setSource(source).setEnabled(true));
        verify(manager).updateById(config);
        assertTrue(config.getEnabled());
        assertTrue(config.isConfigured());
        assertNull(config.getClientId());
        assertNull(config.getClientSecret());
    }
}
