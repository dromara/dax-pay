package cn.daxpay.open.payment.trade.runtime.service.pay.gateway;

import cn.daxpay.open.payment.route.service.model.RouteSnapshot;
import cn.daxpay.open.payment.strategy.pay.PayStrategyContext;
import cn.daxpay.open.payment.trade.order.entity.GatewayPayOrder;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GatewayAppSnapshotTest {

    @Test
    void actualApplicationAndRolesCannotChangeOnRetry() {
        var param = new NormalPayParam();
        var context = new PayStrategyContext().setPayParam(param);
        assertTrue(context.matchesResolvedApps("", null, null));
        param.setChannelAppId("A");
        context.setSpAppId("S").setSubAppId("B");
        assertTrue(context.matchesResolvedApps("A", "S", "B"));
        assertFalse(context.matchesResolvedApps("C", "S", "B"));
        assertFalse(context.matchesResolvedApps("A", "B", "S"));
        assertFalse(context.matchesResolvedApps("A", "S", null));
    }

    @Test
    void authorizationPinIsScopedToTheSelectedChannelMerchant() {
        var param = new NormalPayParam();
        param.setProduct("wechat_isv");
        param.setChannelMchNo("C1");
        param.setCapability("wechat_jsapi");
        var context = new PayStrategyContext().setPayParam(param);
        var order = new GatewayPayOrder();
        order.setRequestChannelAppId("");
        var pin = new RouteSnapshot("C1", "wechat_jsapi", "sp", "sub");
        GatewayPayHandleService.prepareGatewayApps(context, order, false, pin);
        assertEquals("sp", context.getSpAppId());
        assertEquals("sub", context.getSubAppId());
        assertFalse(context.isLegacyAppSnapshot());
        assertNull(context.getChannelAppId());
        param.setChannelMchNo("C2");
        assertThrows(BizInfoException.class, () -> GatewayPayHandleService.prepareGatewayApps(context, order, false, pin));
    }

    @Test
    void replayUsesOrderSnapshotInsteadOfCurrentAuthorization() {
        var order = new GatewayPayOrder();
        order.setChannelAppId("signer");
        order.setRequestChannelAppId("buyer");
        order.setSpAppId("sp");
        order.setSubAppId("sub");
        var param = new NormalPayParam();
        param.setProduct("alipay");
        var context = new PayStrategyContext().setPayParam(param);
        GatewayPayHandleService.prepareGatewayApps(context, order, true,
                new RouteSnapshot("other", "other", "wrong", "wrong"));
        assertEquals("buyer", param.getChannelAppId());
        assertEquals("signer", context.getChannelAppId());
        assertEquals("sp", context.getSpAppId());
        assertEquals("sub", context.getSubAppId());
        assertFalse(context.isLegacyAppSnapshot());

        order.setRequestChannelAppId("");
        GatewayPayHandleService.prepareGatewayApps(context, order, true, null);
        assertNull(param.getChannelAppId());
        order.setRequestChannelAppId(null);
        GatewayPayHandleService.prepareGatewayApps(context, order, true, null);
        assertTrue(context.isLegacyAppSnapshot());
        assertEquals("signer", param.getChannelAppId());
    }
}
