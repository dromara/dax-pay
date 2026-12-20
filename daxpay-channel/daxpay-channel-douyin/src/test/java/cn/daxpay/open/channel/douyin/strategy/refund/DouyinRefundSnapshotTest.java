package cn.daxpay.open.channel.douyin.strategy.refund;

import cn.daxpay.open.channel.douyin.client.credential.DouyinSdkCredential;
import cn.daxpay.open.channel.douyin.service.direct.DouyinDirectConfigAssembler;
import cn.daxpay.open.channel.douyin.service.payment.refund.DouyinRefundService;
import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class DouyinRefundSnapshotTest {
    private final DouyinRefundService refunds = mock(DouyinRefundService.class);
    private final DouyinDirectConfigAssembler configs = mock(DouyinDirectConfigAssembler.class);
    private final DouyinDirectRefundStrategy strategy = new DouyinDirectRefundStrategy(refunds, configs);

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "  ")
    void missingSnapshotNeverResolvesCurrentBindingOrCallsChannel(String appId) {
        var order = new RefundOrder();
        order.setChannelAppId(appId);
        assertThrows(BizInfoException.class, () -> strategy.doRefund(order));
        verifyNoInteractions(configs, refunds);
    }

    @Test
    void refundUsesOriginalApp() {
        var order = new RefundOrder();
        order.setMchNo("m");
        order.setChannelMchNo("c");
        order.setCapability("dy");
        order.setChannelAppId("old-app");
        var credential = new DouyinSdkCredential();
        credential.setDouyinAppId("old-app");
        when(configs.buildConfig("m", "c", "dy", "old-app")).thenReturn(credential);
        strategy.doRefund(order);
        verify(refunds).refund(order, credential);
    }
}
