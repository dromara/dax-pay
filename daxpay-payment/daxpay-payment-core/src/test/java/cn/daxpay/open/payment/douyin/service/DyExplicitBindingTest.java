package cn.daxpay.open.payment.douyin.service;

import cn.daxpay.open.payment.douyin.dao.channel.DyChannelAppCapabilityManager;
import cn.daxpay.open.payment.douyin.dao.merchant.DyMchAppManager;
import cn.daxpay.open.payment.douyin.dao.platform.DyPlatformAppManager;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertThrows;

class DyExplicitBindingTest {
    @Test
    void directPaymentNeverGuessesAnAppFromType() {
        var apps = Mockito.mock(DyMchAppManager.class);
        var platform = Mockito.mock(DyPlatformAppManager.class);
        var service = new DyAppResolveService(platform, apps, Mockito.mock(DyChannelAppCapabilityManager.class));
        assertThrows(BizInfoException.class,
                () -> service.resolve("m1", "c1", "douyin_jsapi", null, ProductEnum.DOUYIN_PAY.getCode()));
        Mockito.verifyNoInteractions(apps, platform);
    }
}
