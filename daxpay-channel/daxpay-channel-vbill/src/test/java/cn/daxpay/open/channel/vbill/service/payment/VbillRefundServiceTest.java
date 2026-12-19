package cn.daxpay.open.channel.vbill.service.payment;

import cn.daxpay.open.channel.vbill.client.VbillChannelClient;
import cn.daxpay.open.channel.vbill.client.resp.VbillRefundResp;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.trade.enums.RefundOrderStatusEnum;
import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.lang.reflect.Proxy;

import static org.junit.jupiter.api.Assertions.assertEquals;

class VbillRefundServiceTest {

    @ParameterizedTest
    @CsvSource({
            "REFUNDSUC, SUCCESS, true",
            "REFUNDFAIL, FAIL, true",
            "REFUNDING, PROGRESS, false",
            "UNKNOWN, PROGRESS, false",
            ", PROGRESS, false"
    })
    void mapsRefundState(String state, RefundOrderStatusEnum expected, boolean complete) {
        var response = new VbillRefundResp();
        response.setRefundStatus(state);
        // 旧版 Two 在成功和失败时均可能仅返回 complete=true。
        response.setComplete(state == null || "REFUNDSUC".equals(state));
        var client = (VbillChannelClient) Proxy.newProxyInstance(
                VbillChannelClient.class.getClassLoader(), new Class<?>[]{VbillChannelClient.class},
                (proxy, method, args) -> new DaxResult<>(0, response, null));
        var result = new VbillRefundService(client).refund(new RefundOrder(), null);

        assertEquals(expected, result.getStatus());
        assertEquals(complete, result.isComplete());
    }
}
