package cn.daxpay.open.channel.alipay.service.payment.refund;

import cn.daxpay.open.channel.alipay.client.AlipayChannelClient;
import cn.daxpay.open.channel.alipay.client.credential.AlipaySdkCredential;
import cn.daxpay.open.channel.alipay.client.resp.AlipayRefundResp;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import cn.daxpay.open.platform.core.exception.ChannelResultUnknownException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/// # 支付宝退款结果未知透传单测
///
/// 子应用返回"结果未知"(10009)时抛 [ChannelResultUnknownException]。
/// 模块测试类路径没有 Mockito, 子应用客户端接口用 JDK 动态代理替身, 不连库、不调子应用。
/// 守住的回归: 结果未知分支必须排在失败判断之前, 否则 10009 会被折成退款失败。
class AlipayRefundServiceTest {

    /// 结果未知异常的国际化消息 key(与各通道既有写法一致)
    private static final String RESULT_UNKNOWN_KEY = "pay.error.channelResultUnknown";

    /// 子应用随 10009 透传的说明, 应原样保留在异常 cause 中
    private static final String CHANNEL_MSG = "SDK 调用超时，结果待确认";

    @Test
    @DisplayName("子应用返回 10009: 抛结果未知异常, 不折成退款失败")
    void refundThrowsResultUnknownWhenSubAppReturns10009() {
        AtomicReference<String> invokedMethod = new AtomicReference<>();
        AlipayRefundService service = new AlipayRefundService(stubClient(invokedMethod));
        RefundOrder order = refundOrder();

        ChannelResultUnknownException ex = assertThrows(ChannelResultUnknownException.class,
                () -> service.refund(order, new AlipaySdkCredential()));

        assertEquals("refund", invokedMethod.get(), "必须走子应用退款端点");
        assertEquals(RESULT_UNKNOWN_KEY, ex.resolveMessageKey(), "异常消息 key 应为通道结果未知");
        assertEquals(CHANNEL_MSG, ex.getCause().getMessage(), "子应用说明应原样保留在 cause 中");
    }

    @Test
    void echoedRequestNumberWithDifferentPaymentDoesNotSettle() {
        var response = new AlipayRefundResp();
        response.setOutRequestNo("R_TEST");
        response.setOutTradeNo("WRONG");
        response.setTradeNo("2026121500000000");
        var service = new AlipayRefundService(stubClient(new AtomicReference<>(),
                new DaxResult<>(0, response, null)));

        assertThrows(ChannelResultUnknownException.class, () -> service.refund(refundOrder(), new AlipaySdkCredential()));
    }

    /// 生成子应用客户端替身: 任何方法被调用都记录方法名并返回"结果未知"
    private static AlipayChannelClient stubClient(AtomicReference<String> invokedMethod) {
        DaxResult<AlipayRefundResp> result = new DaxResult<>(
                ChannelResultUnknownException.RESULT_UNKNOWN_CODE, null, CHANNEL_MSG);
        return stubClient(invokedMethod, result);
    }

    private static AlipayChannelClient stubClient(AtomicReference<String> invokedMethod, DaxResult<?> result) {
        return (AlipayChannelClient) Proxy.newProxyInstance(
                AlipayChannelClient.class.getClassLoader(),
                new Class<?>[]{AlipayChannelClient.class},
                (proxy, method, args) -> {
                    invokedMethod.set(method.getName());
                    return result;
                });
    }

    /// 退款单: 只需带上服务会读取的关联号与金额
    private static RefundOrder refundOrder() {
        return new RefundOrder()
                .setRefundNo("R_TEST")
                .setRelationOrderNo("R_TEST")
                .setTradeNo("P_TEST")
                .setOutOrderNo("2026121500000000")
                .setAmount(100L);
    }
}
