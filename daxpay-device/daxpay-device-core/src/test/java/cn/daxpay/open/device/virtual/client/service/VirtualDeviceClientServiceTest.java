package cn.daxpay.open.device.virtual.client.service;

import cn.daxpay.open.device.linkage.dao.MchAppDeviceConfigManager;
import cn.daxpay.open.device.linkage.entity.DeviceMchAppConfig;
import cn.daxpay.open.device.virtual.client.param.VirtualDeviceAckParam;
import cn.daxpay.open.device.virtual.client.param.VirtualDeviceActivateParam;
import cn.daxpay.open.device.virtual.client.result.VirtualDevicePaymentConfig;
import cn.daxpay.open.device.virtual.dao.VirtualDeviceManager;
import cn.daxpay.open.device.virtual.entity.DeviceVirtual;
import cn.daxpay.open.device.support.PeriodCounterService;
import cn.daxpay.open.platform.system.entity.config.platform.infra.PlatformMqttConfig;
import cn.daxpay.open.platform.system.service.config.infra.PlatformMqttConfigService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VirtualDeviceClientServiceTest {
    @Mock VirtualDeviceManager manager;
    @Mock MchAppDeviceConfigManager configs;
    @Mock PlatformMqttConfigService mqtt;
    @Mock PeriodCounterService counter;
    @Mock VirtualOnlineTracker online;
    @Mock VirtualDeviceStatService stats;
    @InjectMocks VirtualDeviceClientService service;

    private final DeviceVirtual device = new DeviceVirtual().setDeviceNo("V1").setMchNo("M1").setEnable(true);

    @Test
    void activationDoesNotTreatMerchantBindingAsPaymentReady() {
        when(manager.findByDeviceNo("V1")).thenReturn(Optional.of(device));
        when(mqtt.getMqttConfig()).thenReturn(new PlatformMqttConfig()
                .setBrokerWssUrl("wss://example.invalid/mqtt").setMqttUsername("test").setMqttPassword("test"));
        var result = service.activate(new VirtualDeviceActivateParam().setSn("V1"), "127.0.0.1");
        assertEquals("M1", result.getMchNo());
        assertEquals(new VirtualDevicePaymentConfig(false, false, null, null), result.getPaymentConfig());
        verifyNoInteractions(configs);
    }

    @Test
    void heartbeatReportsDefaultSwitchesAndBindingChanges() {
        device.setAppId("A1");
        var first = service.ack(heartbeat());
        assertTrue(first.getBound());
        assertEquals("M1", first.getMchNo());
        assertEquals(new VirtualDevicePaymentConfig(true, false, true, true), first.getPaymentConfig());

        device.setStoreNo("S1");
        var config = new DeviceMchAppConfig().setBroadcastEnable(false).setPrintEnable(true);
        config.setMchNo("M1");
        when(configs.findByAppIdNotTenant("A1")).thenReturn(Optional.of(config));
        assertEquals(new VirtualDevicePaymentConfig(true, true, false, true), service.ack(heartbeat()).getPaymentConfig());
    }

    @Test
    void staleAppBindingDoesNotExposeAnotherMerchantsSwitches() {
        device.setAppId("A1").setStoreNo("S1");
        var config = new DeviceMchAppConfig().setBroadcastEnable(false).setPrintEnable(true);
        config.setMchNo("M2");
        when(configs.findByAppIdNotTenant("A1")).thenReturn(Optional.of(config));
        assertEquals(new VirtualDevicePaymentConfig(true, true, null, null), service.ack(heartbeat()).getPaymentConfig());
    }

    @Test
    void configReadFailureKeepsSessionWithoutInventingSwitches() {
        device.setAppId("A1").setStoreNo("S1");
        when(configs.findByAppIdNotTenant("A1")).thenThrow(new IllegalStateException("test"));
        var result = service.ack(heartbeat());
        assertTrue(result.getValid());
        assertEquals(new VirtualDevicePaymentConfig(true, true, null, null), result.getPaymentConfig());
    }

    @Test
    void invalidCredentialDoesNotExposeMerchantOrBinding() {
        var result = service.ack(heartbeat().setSign("invalid"));
        assertFalse(result.getValid());
        assertNull(result.getMchNo());
        assertNull(result.getPaymentConfig());
        verifyNoInteractions(configs);
    }

    @Test
    void paymentAckDoesNotQueryConfig() {
        device.setAppId("A1").setStoreNo("S1");
        var result = service.ack(heartbeat().setCmd("pay.success").setMsgId("T1:V1").setOk(true));
        assertEquals("M1", result.getMchNo());
        assertNull(result.getPaymentConfig());
        verifyNoInteractions(configs);
    }

    private VirtualDeviceAckParam heartbeat() {
        device.setSecret("test");
        when(manager.findByDeviceNo("V1")).thenReturn(Optional.of(device));
        long now = System.currentTimeMillis();
        return new VirtualDeviceAckParam().setDeviceNo("V1").setTs(now).setNonce("n").setCmd("heartbeat")
                .setSign(VirtualDeviceClientService.hmacSha256(device.getSecret(), "V1" + now + "n"));
    }
}
