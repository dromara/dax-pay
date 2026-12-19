package cn.daxpay.open.channel.dougong.service.payment;

import cn.daxpay.open.channel.dougong.client.DougongChannelClient;
import cn.daxpay.open.channel.dougong.client.resp.DougongRefundSyncResp;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.trade.enums.RefundOrderStatusEnum;
import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.lang.reflect.Proxy;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DougongRefundSyncServiceTest {

    @ParameterizedTest
    @CsvSource({
            "S, SUCCESS, true",
            "F, FAIL, true",
            "PROCESSING, PROGRESS, false",
            "UNKNOWN, PROGRESS, false",
            ", PROGRESS, false"
    })
    void mapsRefundState(String state, RefundOrderStatusEnum expected, boolean complete) {
        var response = new DougongRefundSyncResp();
        response.setRefundState(state);
        var client = (DougongChannelClient) Proxy.newProxyInstance(
                DougongChannelClient.class.getClassLoader(), new Class<?>[]{DougongChannelClient.class},
                (proxy, method, args) -> new DaxResult<>(0, response, null));
        var result = new DougongRefundSyncService(client).sync(new RefundOrder(), null);

        assertEquals(expected, result.getStatus());
        assertEquals(complete, result.isComplete());
    }
}
