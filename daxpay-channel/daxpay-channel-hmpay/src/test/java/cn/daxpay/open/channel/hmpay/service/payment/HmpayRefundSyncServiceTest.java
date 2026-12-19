package cn.daxpay.open.channel.hmpay.service.payment;

import cn.daxpay.open.channel.hmpay.client.HmpayChannelClient;
import cn.daxpay.open.channel.hmpay.client.resp.HmpayRefundSyncResp;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.trade.enums.RefundOrderStatusEnum;
import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.lang.reflect.Proxy;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HmpayRefundSyncServiceTest {

    @ParameterizedTest
    @CsvSource({
            "SUCCESS, SUCCESS, true",
            "FAIL, FAIL, true",
            "PROCESSING, PROGRESS, false",
            "UNKNOWN, PROGRESS, false",
            ", PROGRESS, false"
    })
    void mapsRefundState(String state, RefundOrderStatusEnum expected, boolean complete) {
        var response = new HmpayRefundSyncResp();
        response.setRefundState(state);
        var client = (HmpayChannelClient) Proxy.newProxyInstance(
                HmpayChannelClient.class.getClassLoader(), new Class<?>[]{HmpayChannelClient.class},
                (proxy, method, args) -> new DaxResult<>(0, response, null));
        var result = new HmpayRefundSyncService(client).sync(new RefundOrder(), null);

        assertEquals(expected, result.getStatus());
        assertEquals(complete, result.isComplete());
    }
}
