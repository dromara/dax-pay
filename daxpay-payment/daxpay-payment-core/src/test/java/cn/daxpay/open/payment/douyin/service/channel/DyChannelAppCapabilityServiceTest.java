package cn.daxpay.open.payment.douyin.service.channel;

import cn.daxpay.open.payment.douyin.dao.channel.DyChannelAppCapabilityManager;
import cn.daxpay.open.payment.douyin.dao.merchant.DyMchAppManager;
import cn.daxpay.open.payment.douyin.entity.channel.DyChannelAppCapability;
import cn.daxpay.open.payment.douyin.entity.merchant.DyMchApp;
import cn.daxpay.open.payment.douyin.param.channel.DyChannelAppCapabilityParam;
import cn.daxpay.open.payment.merchant.dao.channel.ChannelMerchantManager;
import cn.daxpay.open.payment.merchant.entity.channel.ChannelMerchant;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class DyChannelAppCapabilityServiceTest {
    private final DyChannelAppCapabilityManager bindings = mock(DyChannelAppCapabilityManager.class);
    private final DyMchAppManager apps = mock(DyMchAppManager.class);
    private final ChannelMerchantManager channels = mock(ChannelMerchantManager.class);
    private final DyChannelAppCapabilityService service =
            new DyChannelAppCapabilityService(bindings, apps, channels);
    private final DyChannelAppCapabilityParam item = new DyChannelAppCapabilityParam()
            .setCapability("douyin_jsapi").setDyAppRefId(31L);
    private final DyMchApp app = new DyMchApp().setAppType("web_app");

    @BeforeEach
    void prepare() {
        var channel = new ChannelMerchant();
        channel.setMchNo("M");
        when(channels.findByChannelMchNo("C")).thenReturn(Optional.of(channel));
        app.setId(31L);
        app.setMchNo("M");
        when(apps.listByMchNo("M")).thenReturn(List.of(app));
    }

    @Test
    void savesMerchantBinding() {
        service.saveBatch("M", "C", List.of(item));
        verify(bindings).save(argThat(row -> "M".equals(row.getMchNo()) && "C".equals(row.getChannelMchNo())
                && "douyin_jsapi".equals(row.getCapability()) && Long.valueOf(31L).equals(row.getDyAppRefId())));
    }

    @Test
    void listsMerchantAppDetails() {
        var binding = new DyChannelAppCapability().setChannelMchNo("C").setDyAppRefId(31L);
        binding.setMchNo("M");
        app.setDouyinAppId("linked");
        when(bindings.listByChannelMchNo("C")).thenReturn(List.of(binding));
        assertEquals("linked", service.listByChannelMchNo("C").getFirst().getDouyinAppId());
    }

    @Test
    void rejectsUnknownMerchantApp() {
        item.setDyAppRefId(32L);
        assertThrows(BizInfoException.class, () -> service.saveBatch("M", "C", List.of(item)));
        verify(bindings, never()).save(any());
    }

    @ParameterizedTest
    @CsvSource({"other,web_app", "M,mini_program"})
    void rejectsInvalidOwnerOrAppType(String owner, String type) {
        app.setMchNo(owner);
        app.setAppType(type);
        assertThrows(BizInfoException.class, () -> service.saveBatch("M", "C", List.of(item)));
        verify(bindings, never()).save(any());
    }

    @Test
    void rejectsDuplicateCapability() {
        assertThrows(BizInfoException.class, () -> service.saveBatch("M", "C", List.of(item, item)));
    }
}
