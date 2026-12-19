package cn.daxpay.open.payment.trade.runtime.service.refund;

import cn.daxpay.open.payment.trade.enums.PayTradeTypeEnum;
import cn.daxpay.open.payment.trade.order.dao.GatewayPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.NormalPayOrderManager;
import cn.daxpay.open.payment.trade.order.entity.GatewayPayOrder;
import cn.daxpay.open.payment.trade.order.entity.NormalPayOrder;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.runtime.service.PayTradeContainerFields;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentApplicationReplayTest {
    @Mock NormalPayOrderManager normal;
    @Mock GatewayPayOrderManager gateway;
    @InjectMocks RefundService refunds;
    @InjectMocks PayTradeContainerFields callbacks;

    @Test
    void normalRefundKeepsSignerSeparateFromRequestedBuyer() throws Exception {
        var order = new NormalPayOrder().setProduct("alipay_pay")
                .setRequestChannelAppId("buyer").setChannelAppId("signer");
        when(normal.findById(11L)).thenReturn(Optional.of(order));
        var trade = new PayTrade().setTradeType(PayTradeTypeEnum.NORMAL.getCode()).setContainerId(11L);
        var snapshot = readRefundSnapshot(trade);
        assertEquals("buyer", snapshot.getRequestChannelAppId());
        assertEquals("signer", snapshot.getChannelAppId());
        var fields = callbacks.resolveCredentialFields(trade);
        assertEquals("signer", fields.channelAppId());
        assertFalse(fields.legacyAppSnapshot());
    }

    @Test
    void gatewayWithoutExplicitRequestStillHasBothServiceProviderRoles() throws Exception {
        var order = new GatewayPayOrder().setProduct("wechat_isv").setRequestChannelAppId("")
                .setChannelAppId("sub").setSpAppId("service").setSubAppId("sub");
        when(gateway.findById(12L)).thenReturn(Optional.of(order));
        var trade = new PayTrade().setTradeType(PayTradeTypeEnum.GATEWAY.getCode()).setContainerId(12L);
        var snapshot = readRefundSnapshot(trade);
        assertEquals("", snapshot.getRequestChannelAppId());
        assertEquals("service", snapshot.getSpAppId());
        assertEquals("sub", snapshot.getSubAppId());
        var fields = callbacks.resolveCredentialFields(trade);
        assertFalse(fields.legacyAppSnapshot());
        assertEquals("service", fields.spAppId());
        assertEquals("sub", fields.subAppId());
    }

    @Test
    void legacyOrderDoesNotInventAnApplication() throws Exception {
        var order = new NormalPayOrder().setProduct("wechat_isv").setChannelAppId("old");
        when(normal.findById(13L)).thenReturn(Optional.of(order));
        var trade = new PayTrade().setTradeType(PayTradeTypeEnum.NORMAL.getCode()).setContainerId(13L);
        assertNull(readRefundSnapshot(trade).getRequestChannelAppId());
        var fields = callbacks.resolveCredentialFields(trade);
        assertTrue(fields.legacyAppSnapshot());
        assertEquals("old", fields.channelAppId());
        assertNull(fields.spAppId());
        assertNull(fields.subAppId());
    }

    private RefundOrderSnapshot readRefundSnapshot(PayTrade trade) throws Exception {
        var method = RefundService.class.getDeclaredMethod("loadContainerSnapshot", PayTrade.class);
        method.setAccessible(true);
        return (RefundOrderSnapshot) method.invoke(refunds, trade);
    }
}
