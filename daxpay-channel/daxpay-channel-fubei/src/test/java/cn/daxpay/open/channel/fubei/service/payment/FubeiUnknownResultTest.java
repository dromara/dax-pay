package cn.daxpay.open.channel.fubei.service.payment;

import cn.daxpay.open.channel.fubei.client.FubeiChannelClient;
import cn.daxpay.open.channel.fubei.client.credential.FubeiSdkCredential;
import cn.daxpay.open.channel.fubei.service.payment.pay.FubeiPayService;
import cn.daxpay.open.channel.fubei.service.payment.refund.FubeiRefundService;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam;
import cn.daxpay.open.platform.core.exception.ChannelResultUnknownException;
import cn.daxpay.open.platform.system.entity.config.platform.infra.PlatformUrlConfig;
import cn.daxpay.open.platform.system.service.config.infra.PlatformUrlConfigService;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;

import static org.junit.jupiter.api.Assertions.assertThrows;

class FubeiUnknownResultTest {

    private final FubeiChannelClient client = (FubeiChannelClient) Proxy.newProxyInstance(
            FubeiChannelClient.class.getClassLoader(), new Class<?>[]{FubeiChannelClient.class},
            (proxy, method, args) -> new DaxResult<>(10009, "read timeout"));

    private final PlatformUrlConfigService urls = new PlatformUrlConfigService(null, null) {
        @Override
        public PlatformUrlConfig getUrlConfig() {
            var config = new PlatformUrlConfig();
            config.setBackendBaseUrl("https://example.invalid");
            return config;
        }
    };

    @Test
    void paymentKeepsUnknownResult() {
        var service = new FubeiPayService(client, urls);
        var param = new NormalPayParam();
        param.setMethod("union_qr");
        param.setAmount(100L);
        assertThrows(ChannelResultUnknownException.class,
                () -> service.pay(new PayTrade(), param, new FubeiSdkCredential()));
    }

    @Test
    void refundKeepsUnknownResult() {
        var service = new FubeiRefundService(client);
        var refund = new RefundOrder();
        refund.setAmount(100L);
        assertThrows(ChannelResultUnknownException.class,
                () -> service.refund(refund, new FubeiSdkCredential()));
    }
}
