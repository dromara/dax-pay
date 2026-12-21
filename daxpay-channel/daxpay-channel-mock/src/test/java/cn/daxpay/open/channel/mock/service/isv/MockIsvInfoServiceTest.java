package cn.daxpay.open.channel.mock.service.isv;

import cn.daxpay.open.channel.mock.dao.isv.MockIsvInfoManager;
import cn.daxpay.open.channel.mock.entity.isv.MockIsvInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MockIsvInfoServiceTest {

    @Mock
    private MockIsvInfoManager manager;

    @Test
    void createsGatewayBuiltinIsvWhenAbsent() {
        when(manager.findSingleton()).thenReturn(Optional.empty());

        MockIsvInfo isv = new MockIsvInfoService(manager).getSingleton();

        assertEquals("MOCKISV88888", isv.getIsvNo());
        assertEquals("内置服务商(88888)", isv.getIsvName());
        assertTrue(isv.getEnable());
        assertTrue(isv.getPayEnable());
        verify(manager).save(isv);
    }

    @Test
    void keepsExistingIsvNumberAndPrimaryKey() {
        MockIsvInfo existing = new MockIsvInfo();
        existing.setId(42L);
        existing.setIsvNo("MISV1000000000001");
        when(manager.findSingleton()).thenReturn(Optional.of(existing));

        MockIsvInfo isv = new MockIsvInfoService(manager).getSingleton();

        assertSame(existing, isv);
        assertEquals(42L, isv.getId());
        assertEquals("MISV1000000000001", isv.getIsvNo());
        verify(manager).findSingleton();
        verifyNoMoreInteractions(manager);
    }
}
