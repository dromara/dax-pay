package cn.daxpay.open.channel.wechat.service.payment.isv;

import cn.daxpay.open.channel.wechat.client.WechatChannelClient;
import cn.daxpay.open.channel.wechat.client.credential.WechatSdkCredential;
import cn.daxpay.open.channel.wechat.client.req.WechatRefundSyncReq;
import cn.daxpay.open.channel.wechat.client.resp.WechatRefundResp;
import cn.daxpay.open.channel.wechat.client.resp.WechatRefundSyncResp;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.trade.enums.RefundOrderStatusEnum;
import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import cn.daxpay.open.platform.core.exception.ChannelResultUnknownException;
import cn.daxpay.open.platform.system.entity.config.platform.infra.PlatformUrlConfig;
import cn.daxpay.open.platform.system.service.config.infra.PlatformUrlConfigService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/// # 微信服务商退款结果未知透传单测
///
/// 子应用返回"结果未知"(10009)时抛 [ChannelResultUnknownException]。
/// 模块测试类路径没有 Mockito, 子应用客户端接口用 JDK 动态代理替身, 平台地址配置用子类替身, 不连库、不调子应用。
/// 守住的回归: 结果未知分支必须排在失败判断之前, 否则 10009 会被折成退款失败。
class WechatIsvRefundServiceTest {

    /// 结果未知异常的国际化消息 key(与各通道既有写法一致)
    private static final String RESULT_UNKNOWN_KEY = "pay.error.channelResultUnknown";

    /// 子应用随 10009 透传的说明, 应原样保留在异常 cause 中
    private static final String CHANNEL_MSG = "SDK 调用超时，结果待确认";

    /// 平台地址配置替身: 恒返回固定后端地址
    private static class FixedUrlConfigService extends PlatformUrlConfigService {

        private FixedUrlConfigService() {
            super(null, null);
        }

        @Override
        public PlatformUrlConfig getUrlConfig() {
            return new PlatformUrlConfig().setBackendBaseUrl("https://pay.example.com");
        }
    }

    @Test
    @DisplayName("子应用返回 10009: 抛结果未知异常, 不折成退款失败")
    void refundThrowsResultUnknownWhenSubAppReturns10009() {
        AtomicReference<String> invokedMethod = new AtomicReference<>();
        WechatIsvRefundService service =
                new WechatIsvRefundService(stubClient(invokedMethod), new FixedUrlConfigService());
        RefundOrder order = refundOrder();

        ChannelResultUnknownException ex = assertThrows(ChannelResultUnknownException.class,
                () -> service.refund(order, new WechatSdkCredential()));

        assertEquals("isvRefund", invokedMethod.get(), "必须走子应用服务商退款端点");
        assertEquals(RESULT_UNKNOWN_KEY, ex.resolveMessageKey(), "异常消息 key 应为通道结果未知");
        assertEquals(CHANNEL_MSG, ex.getCause().getMessage(), "子应用说明应原样保留在 cause 中");
    }

    @ParameterizedTest
    @CsvSource({"SUCCESS, SUCCESS, true", "CLOSED, CLOSE, true", "PROCESSING, PROGRESS, false", "ABNORMAL, PROGRESS, false"})
    @DisplayName("发起退款时区分退款成功、关闭和处理中")
    void refundMapsChannelStatus(String status, RefundOrderStatusEnum expected, boolean complete) {
        WechatRefundResp resp = new WechatRefundResp();
        resp.setStatus(status);
        resp.setOutRefundNo("R_TEST");
        resp.setOutTradeNo("P_TEST");
        resp.setRefundId("WX001");
        var client = stubClient(new AtomicReference<>(), new DaxResult<>(0, resp, null));
        var service = new WechatIsvRefundService(client, new FixedUrlConfigService());

        var result = service.refund(refundOrder(), new WechatSdkCredential());

        assertEquals(expected, result.getStatus());
        assertEquals(complete, result.isComplete());
        assertEquals("WX001", result.getOutRefundNo());
    }

    @Test
    void syncUsesRelationNumberForLookupAndReturnsWechatRefundId() {
        var resp = new WechatRefundSyncResp();
        resp.setStatus("SUCCESS");
        resp.setOutRefundNo("R_TEST");
        resp.setOutTradeNo("P_TEST");
        resp.setRefundId("WX001");
        var method = new AtomicReference<String>();
        var client = stubClient(method, new DaxResult<>(0, resp, null));
        var service = new WechatIsvRefundSyncService(client);

        var result = service.sync(refundOrder(), new WechatSdkCredential());

        assertEquals("isvRefundSync", method.get());
        assertEquals(RefundOrderStatusEnum.SUCCESS, result.getStatus());
        assertEquals("WX001", result.getOutRefundNo());
    }

    @Test
    void abnormalQueryKeepsRefundPending() {
        var response = new WechatRefundSyncResp();
        response.setStatus("ABNORMAL");
        response.setOutRefundNo("R_TEST");
        response.setOutTradeNo("P_TEST");
        var client = stubClient(new AtomicReference<>(), new DaxResult<>(0, response, null));

        var result = new WechatIsvRefundSyncService(client).sync(refundOrder(), new WechatSdkCredential());

        assertEquals(RefundOrderStatusEnum.PROGRESS, result.getStatus());
        assertEquals("ABNORMAL", result.getSyncErrorMsg());
    }

    /// 生成子应用客户端替身: 任何方法被调用都记录方法名并返回"结果未知"
    private static WechatChannelClient stubClient(AtomicReference<String> invokedMethod) {
        DaxResult<WechatRefundResp> result = new DaxResult<>(
                ChannelResultUnknownException.RESULT_UNKNOWN_CODE, null, CHANNEL_MSG);
        return stubClient(invokedMethod, result);
    }

    private static WechatChannelClient stubClient(AtomicReference<String> invokedMethod, DaxResult<?> result) {
        return (WechatChannelClient) Proxy.newProxyInstance(
                WechatChannelClient.class.getClassLoader(),
                new Class<?>[]{WechatChannelClient.class},
                (proxy, method, args) -> {
                    invokedMethod.set(method.getName());
                    if (args[0] instanceof WechatRefundSyncReq req) {
                        assertEquals("R_TEST", req.getOutRefundNo());
                    }
                    return result;
                });
    }

    /// 退款单: 只需带上服务会读取的关联号、金额与回调地址拼接所需的归属
    private static RefundOrder refundOrder() {
        RefundOrder order = new RefundOrder()
                .setRefundNo("R_TEST")
                .setRelationOrderNo("R_TEST")
                .setTradeNo("P_TEST")
                .setOutOrderNo("4200000000000000")
                .setAmount(100L)
                .setOrderAmount(100L)
                .setChannelMchNo("WECHAT_TEST");
        // setMchNo 返回父类型, 单独赋值
        order.setMchNo("M_TEST");
        return order;
    }
}
