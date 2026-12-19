package cn.daxpay.open.channel.alipay.service.callback;

import cn.daxpay.open.channel.alipay.service.isv.AlipayIsvConfigAssembler;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.runtime.service.PayTradeContainerFields;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AlipayIsvCallbackCredentialTest {

    @Test
    void callbackPathCannotReplaceMissingOrderChannelMerchant() {
        var trades = new PayTradeManager() {
            @Override
            public Optional<PayTrade> findByTradeNo(String tradeNo) {
                var trade = new PayTrade();
                trade.setMchNo("M");
                return Optional.of(trade);
            }
        };
        var fields = new PayTradeContainerFields(null, null) {
            @Override
            public CredentialFields resolveCredentialFields(PayTrade trade) {
                return new CredentialFields(ProductEnum.ALIPAY_ISV.getCode(), null, null, null, null, null);
            }
        };
        var isv = new AlipayIsvConfigAssembler(null, null, null, null);
        var service = new AlipayCallbackService(null, null, isv, trades, fields,
                null, null, null, null, null);
        var error = assertThrows(BizInfoException.class, () -> service.resolveCredentialByTradeNo("T", "B"));
        assertEquals("pay.route.error.channelMchNoRequired", error.getMessage());
    }
}
