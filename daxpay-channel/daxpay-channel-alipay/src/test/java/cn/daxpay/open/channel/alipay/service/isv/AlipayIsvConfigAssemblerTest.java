package cn.daxpay.open.channel.alipay.service.isv;

import cn.daxpay.open.channel.alipay.dao.isv.AlipayIsvAppManager;
import cn.daxpay.open.channel.alipay.dao.isv.AlipayIsvAppKeyConfigManager;
import cn.daxpay.open.channel.alipay.dao.isv.AlipayIsvChannelMerchantManager;
import cn.daxpay.open.channel.alipay.entity.isv.AlipayIsvApp;
import cn.daxpay.open.channel.alipay.entity.isv.AlipayIsvAppKeyConfig;
import cn.daxpay.open.channel.alipay.entity.isv.AlipayIsvChannelMerchant;
import cn.daxpay.open.payment.merchant.dao.channel.ChannelMerchantManager;
import cn.daxpay.open.payment.merchant.entity.channel.ChannelMerchant;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import org.junit.jupiter.api.Test;

import java.io.Serializable;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AlipayIsvConfigAssemblerTest {

    private final AlipayIsvChannelMerchantManager bindings = new AlipayIsvChannelMerchantManager() {
        @Override
        public Optional<AlipayIsvChannelMerchant> findByChannelMchNo(String no) {
            return switch (no) {
                case "A", "B" -> Optional.of(binding(no));
                default -> Optional.empty();
            };
        }
    };

    private final AlipayIsvAppManager apps = new AlipayIsvAppManager() {
        @Override
        public Optional<AlipayIsvApp> findById(Serializable id) {
            var app = new AlipayIsvApp().setAliAppId("isv");
            app.setId((Long) id);
            return Optional.of(app);
        }
    };

    private final AlipayIsvConfigAssembler assembler = new AlipayIsvConfigAssembler(bindings, apps,
            new AlipayIsvAppKeyConfigService(new AlipayIsvAppKeyConfigManager() {
                @Override
                public Optional<AlipayIsvAppKeyConfig> findByAlipayIsvAppId(Long id) {
                    assertEquals(1L, id);
                    return Optional.of(new AlipayIsvAppKeyConfig());
                }
            }, null), new ChannelMerchantManager() {
                @Override
                public Optional<ChannelMerchant> findByChannelMchNo(String no) {
                    return Optional.empty();
                }
            });

    private static AlipayIsvChannelMerchant binding(String no) {
        var binding = new AlipayIsvChannelMerchant().setChannelMchNo(no).setIsvAppId(1L).setAppAuthToken("token-" + no);
        binding.setMchNo("M");
        return binding;
    }

    @Test
    void selectedMerchantUsesItsOwnAuthorizationEvenWhenSignerIsShared() {
        assertEquals("token-A", assembler.buildOrderConfig("M", "A", "isv").getAppAuthToken());
        assertEquals("token-B", assembler.buildOrderConfig("M", "B", "isv").getAppAuthToken());
        assertThrows(BizInfoException.class, () -> assembler.buildOrderConfig("M", "B", null));
    }

    @Test
    void orderRequiresChannelMerchantEvenWithSignerSnapshot() {
        var error = assertThrows(BizInfoException.class, () -> assembler.buildOrderConfig("M", "  ", "isv"));
        assertEquals("pay.route.error.channelMchNoRequired", error.getMessage());
    }

    @Test
    void missingChannelMerchantIsRejected() {
        var error = assertThrows(BizInfoException.class, () -> assembler.buildConfig("M", null));
        assertEquals("pay.route.error.channelMchNoRequired", error.getMessage());
    }

    @Test
    void unknownOrForeignChannelMerchantCannotFallBack() {
        assertThrows(DataNotExistException.class, () -> assembler.buildConfig("M", "unknown"));
        assertThrows(BizInfoException.class, () -> assembler.buildConfig("another", "B"));
    }
}
