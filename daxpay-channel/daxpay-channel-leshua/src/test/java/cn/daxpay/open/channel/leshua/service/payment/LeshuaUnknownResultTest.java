package cn.daxpay.open.channel.leshua.service.payment;

import cn.daxpay.open.channel.leshua.client.LeshuaChannelClient;
import cn.daxpay.open.channel.leshua.client.credential.LeshuaSdkCredential;
import cn.daxpay.open.channel.leshua.strategy.product.LeshuaProductStrategy;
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

class LeshuaUnknownResultTest {

    private final LeshuaChannelClient client = (LeshuaChannelClient) Proxy.newProxyInstance(
            LeshuaChannelClient.class.getClassLoader(), new Class<?>[]{LeshuaChannelClient.class},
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
        var service = new LeshuaPayService(client, urls, null, new LeshuaProductStrategy());
        var param = new NormalPayParam();
        param.setMethod("union_qr");
        param.setAmount(100L);
        assertThrows(ChannelResultUnknownException.class,
                () -> service.pay(new PayTrade(), param, new LeshuaSdkCredential()));
    }

    @Test
    void refundKeepsUnknownResult() {
        var service = new LeshuaRefundService(client, urls);
        var refund = new RefundOrder();
        refund.setAmount(100L);
        assertThrows(ChannelResultUnknownException.class,
                () -> service.refund(refund, new LeshuaSdkCredential()));
    }
}
