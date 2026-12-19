package cn.daxpay.open.channel.alipay.strategy.isv.pay;

import cn.daxpay.open.channel.alipay.client.credential.AlipaySdkCredential;
import cn.daxpay.open.payment.trade.runtime.service.pay.gateway.GatewayOpenIdAuthStore;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AlipayIsvPayStrategyTest {
    private final AlipayIsvPayStrategy strategy = new AlipayIsvPayStrategy(null, null, new GatewayOpenIdAuthStore(null) {
        @Override
        public Optional<String> findAlipayMiniApp(String openId) {
            return "known".equals(openId) ? Optional.of("cashier") : Optional.empty();
        }
    });

    @Test
    void explicitBuyerWinsAndSigningAppIsUnchanged() {
        var param = new NormalPayParam();
        param.setCapability("alipay_jsapi");
        param.setOpenId("known");
        param.setChannelAppId("buyer");
        var credential = new AlipaySdkCredential();
        credential.setAliAppId("isv");
        strategy.resolveMiniAppId(param, credential);
        assertEquals("buyer", credential.getMiniAppId());
        assertEquals("isv", credential.getAliAppId());
        param.setChannelAppId(null);
        strategy.resolveMiniAppId(param, credential);
        assertEquals("cashier", credential.getMiniAppId());
    }

    @Test
    void missingSourceFailsOnlyForJsapi() {
        var param = new NormalPayParam();
        var credential = new AlipaySdkCredential();
        param.setMethod("alipay_qr");
        strategy.resolveMiniAppId(param, credential);
        assertNull(credential.getMiniAppId());
        param.setMethod("alipay_jsapi");
        assertThrows(BizInfoException.class, () -> strategy.resolveMiniAppId(param, credential));
    }
}
