package cn.daxpay.open.payment.merchant.service.config;

import cn.daxpay.open.payment.masterdata.dao.product.PayProductManager;
import cn.daxpay.open.payment.masterdata.entity.product.PayProduct;
import cn.daxpay.open.payment.merchant.dao.config.MchProductConfigManager;
import cn.daxpay.open.payment.merchant.entity.config.MchProductConfig;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/// 商户支付产品授权生效口径测试
///
/// 覆盖: 平台总闸 / 显式配置优先(开通与封禁) / 默认放行 / 未授权抛 20107。
@ExtendWith(MockitoExtension.class)
class MchProductAuthServiceTest {

    private static final String MCH_NO = "M0001";

    private static final String CHANNEL = "alipay";

    private static final String PRODUCT = "alipay";

    @Mock
    private MchProductConfigManager mchProductConfigManager;

    @Mock
    private PayProductManager payProductManager;

    @InjectMocks
    private MchProductAuthService mchProductAuthService;

    @Test
    @DisplayName("生效口径: 平台总闸关闭时一律不可用")
    void effectivePlatformGateClosed() {
        // 总闸关: 显式开通也不可用
        assertFalse(mchProductAuthService.effective(false, true));
        // 总闸关: 默认放行同样不可用
        assertFalse(mchProductAuthService.effective(false, null));
    }

    @Test
    @DisplayName("生效口径: 显式配置优先(开通/封禁), 无显式配置默认放行")
    void effectiveExplicitWins() {
        // 平台开通
        assertTrue(mchProductAuthService.effective(true, true));
        // 平台封禁
        assertFalse(mchProductAuthService.effective(true, false));
        // 无显式配置默认放行
        assertTrue(mchProductAuthService.effective(true, null));
    }

    @Test
    @DisplayName("无显式配置: 默认放行(存量商户不受影响)")
    void defaultEnabledWithoutConfig() {
        this.mockPlatformEnabled(true);
        when(mchProductConfigManager.findByMchNoAndChannelAndProduct(MCH_NO, CHANNEL, PRODUCT))
                .thenReturn(Optional.empty());

        assertTrue(mchProductAuthService.isProductEnabled(MCH_NO, CHANNEL, PRODUCT));
    }

    @Test
    @DisplayName("显式封禁: 不可用且校验抛异常")
    void explicitBlockRejected() {
        this.mockPlatformEnabled(true);
        when(mchProductConfigManager.findByMchNoAndChannelAndProduct(MCH_NO, CHANNEL, PRODUCT))
                .thenReturn(Optional.of(new MchProductConfig()
                        .setMchNo(MCH_NO)
                        .setChannel(CHANNEL)
                        .setProduct(PRODUCT)
                        .setEnable(false)));

        assertFalse(mchProductAuthService.isProductEnabled(MCH_NO, CHANNEL, PRODUCT));
        assertThrows(BizInfoException.class,
                () -> mchProductAuthService.assertProductEnabled(MCH_NO, CHANNEL, PRODUCT));
    }

    @Test
    @DisplayName("平台产品停用: 判定不可用, 校验抛产品停用提示")
    void platformProductDisabled() {
        this.mockPlatformEnabled(false);
        // 停用时直接返回 false, 不查商户显式配置
        assertFalse(mchProductAuthService.isProductEnabled(MCH_NO, CHANNEL, PRODUCT));
        assertThrows(BizInfoException.class,
                () -> mchProductAuthService.assertProductEnabled(MCH_NO, CHANNEL, PRODUCT));
    }

    @Test
    @DisplayName("无商户号(平台级预检): 直接放行")
    void blankMchNoPassThrough() {
        assertTrue(mchProductAuthService.isProductEnabled(null, CHANNEL, PRODUCT));
        assertTrue(mchProductAuthService.isProductEnabled("", CHANNEL, PRODUCT));
        assertDoesNotThrow(() -> mchProductAuthService.assertProductEnabled(null, CHANNEL, PRODUCT));
    }

    @Test
    @DisplayName("运行态: 无显式配置默认放行(存量商户不受影响)")
    void runtimeDefaultAllowed() {
        this.mockPlatformEnabled(true);
        when(mchProductConfigManager.findByMchNoAndChannelAndProduct(MCH_NO, CHANNEL, PRODUCT))
                .thenReturn(Optional.empty());

        assertTrue(mchProductAuthService.isRuntimeAllowed(MCH_NO, CHANNEL, PRODUCT));
        assertDoesNotThrow(() -> mchProductAuthService.assertRuntimeAllowed(MCH_NO, CHANNEL, PRODUCT));
    }

    @Test
    @DisplayName("运行态: 商户显式封禁时拒绝并抛 20107")
    void runtimeExplicitBlockRejected() {
        this.mockPlatformEnabled(true);
        when(mchProductConfigManager.findByMchNoAndChannelAndProduct(MCH_NO, CHANNEL, PRODUCT))
                .thenReturn(Optional.of(new MchProductConfig()
                        .setMchNo(MCH_NO)
                        .setChannel(CHANNEL)
                        .setProduct(PRODUCT)
                        .setEnable(false)));

        assertFalse(mchProductAuthService.isRuntimeAllowed(MCH_NO, CHANNEL, PRODUCT));
        assertThrows(BizInfoException.class,
                () -> mchProductAuthService.assertRuntimeAllowed(MCH_NO, CHANNEL, PRODUCT));
    }

    @Test
    @DisplayName("运行态: 平台产品停用时拒绝")
    void runtimePlatformDisabled() {
        this.mockPlatformEnabled(false);

        assertFalse(mchProductAuthService.isRuntimeAllowed(MCH_NO, CHANNEL, PRODUCT));
        assertThrows(BizInfoException.class,
                () -> mchProductAuthService.assertRuntimeAllowed(MCH_NO, CHANNEL, PRODUCT));
    }

    @Test
    @DisplayName("运行态: 产品未解析/商户号为空时放行")
    void runtimeBlankPassThrough() {
        assertTrue(mchProductAuthService.isRuntimeAllowed(MCH_NO, CHANNEL, null));
        assertTrue(mchProductAuthService.isRuntimeAllowed(null, CHANNEL, PRODUCT));
        assertDoesNotThrow(() -> mchProductAuthService.assertRuntimeAllowed(MCH_NO, CHANNEL, ""));
    }

    /// 平台产品启停(mock 单行)
    private void mockPlatformEnabled(boolean enabled) {
        when(payProductManager.findByCode(any())).thenReturn(Optional.of(
                new PayProduct().setCode(PRODUCT).setEnabled(enabled)));
    }
}
