package cn.daxpay.open.channel.duolabao.service.payment;

import cn.daxpay.open.channel.duolabao.client.DuolabaoChannelClient;
import cn.daxpay.open.channel.duolabao.client.credential.DuolabaoSdkCredential;
import cn.daxpay.open.channel.duolabao.service.payment.pay.DuolabaoPayService;
import cn.daxpay.open.channel.duolabao.service.payment.refund.DuolabaoRefundService;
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

class DuolabaoUnknownResultTest {

    private final DuolabaoChannelClient client = (DuolabaoChannelClient) Proxy.newProxyInstance(
            DuolabaoChannelClient.class.getClassLoader(), new Class<?>[]{DuolabaoChannelClient.class},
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
        var service = new DuolabaoPayService(client, urls);
        var param = new NormalPayParam();
        param.setMethod("union_qr");
        param.setAmount(100L);
        assertThrows(ChannelResultUnknownException.class,
                () -> service.pay(new PayTrade(), param, new DuolabaoSdkCredential()));
    }

    @Test
    void refundKeepsUnknownResult() {
        var service = new DuolabaoRefundService(client);
        var refund = new RefundOrder();
        refund.setAmount(100L);
        assertThrows(ChannelResultUnknownException.class,
                () -> service.refund(refund, new DuolabaoSdkCredential()));
    }
}
