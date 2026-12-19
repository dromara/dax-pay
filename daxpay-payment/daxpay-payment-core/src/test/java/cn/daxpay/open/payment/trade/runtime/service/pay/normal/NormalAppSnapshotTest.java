package cn.daxpay.open.payment.trade.runtime.service.pay.normal;

import cn.daxpay.open.payment.strategy.pay.PayStrategyContext;
import cn.daxpay.open.payment.trade.order.entity.NormalPayOrder;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NormalAppSnapshotTest {

    @Test
    void firstPaymentKeepsOriginalIdWhenStrategyReplacesIt() {
        var param = new NormalPayParam();
        param.setChannelAppId("buyer");
        var context = new PayStrategyContext().setPayParam(param);
        NormalPayService.prepareAppSnapshot(context, null);
        param.setChannelAppId("signer");
        assertEquals("buyer", context.getRequestChannelAppId());
        assertNull(context.getChannelAppId());
        assertFalse(context.isLegacyAppSnapshot());
    }

    @Test
    void retryRestoresBuyerSignerAndIsvPairAndRejectsSwitch() {
        var order = new NormalPayOrder();
        order.setRequestChannelAppId("buyer");
        order.setChannelAppId("signer");
        order.setSpAppId("sp");
        order.setSubAppId("sub");
        var param = new NormalPayParam();
        param.setProduct("alipay");
        var context = new PayStrategyContext().setPayParam(param);
        NormalPayService.prepareAppSnapshot(context, order);
        assertEquals("buyer", param.getChannelAppId());
        assertEquals("signer", context.getChannelAppId());
        assertEquals("sp", context.getSpAppId());
        assertEquals("sub", context.getSubAppId());
        param.setChannelAppId("signer");
        assertThrows(BizInfoException.class, () -> NormalPayService.prepareAppSnapshot(context, order));
    }

    @Test
    void omittedInputIsNotALegacySnapshot() {
        var param = new NormalPayParam();
        param.setProduct("alipay");
        var context = new PayStrategyContext().setPayParam(param);
        NormalPayService.prepareAppSnapshot(context, null);
        assertEquals("", context.getRequestChannelAppId());
        var order = new NormalPayOrder();
        order.setRequestChannelAppId("");
        order.setChannelAppId("actual");
        NormalPayService.prepareAppSnapshot(context, order);
        assertFalse(context.isLegacyAppSnapshot());
        assertNull(param.getChannelAppId());
        assertEquals("actual", context.getChannelAppId());
        param.setProduct("wechat_pay");
        NormalPayService.prepareAppSnapshot(context, order);
        assertEquals("actual", param.getChannelAppId());
        param.setChannelAppId("other");
        assertThrows(BizInfoException.class, () -> NormalPayService.prepareAppSnapshot(context, order));
        param.setChannelAppId(null);
        order.setRequestChannelAppId(null);
        NormalPayService.prepareAppSnapshot(context, order);
        assertTrue(context.isLegacyAppSnapshot());
        assertEquals("actual", param.getChannelAppId());
    }
}
