package cn.daxpay.open.channel.vbill.service.payment;

import cn.daxpay.open.channel.vbill.client.VbillChannelClient;
import cn.daxpay.open.channel.vbill.client.resp.VbillRefundResp;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.trade.enums.RefundOrderStatusEnum;
import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.ChannelResultUnknownException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.lang.reflect.Proxy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class VbillRefundServiceTest {

    @Test
    void missingSuccessfulReceiptCannotReleaseRefundReservation() {
        assertThrows(ChannelResultUnknownException.class,
                () -> refundService(null).refund(new RefundOrder(), null));
        assertThrows(ChannelResultUnknownException.class,
                () -> refundService(new DaxResult<>(0, null, "OK")).refund(new RefundOrder(), null));
    }

    @ParameterizedTest
    @CsvSource({"10008", "10009"})
    void unverifiedRefundReceiptKeepsResultUnknown(int code) {
        assertThrows(ChannelResultUnknownException.class,
                () -> refundService(new DaxResult<>(code, "Unknown")).refund(new RefundOrder(), null));
    }

    @Test
    void explicitRefundRejectionRemainsFailure() {
        assertThrows(BizInfoException.class,
                () -> refundService(new DaxResult<>(10007, "Rejected")).refund(new RefundOrder(), null));
    }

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
        var result = refundService(new DaxResult<>(0, response, null)).refund(new RefundOrder(), null);

        assertEquals(expected, result.getStatus());
        assertEquals(complete, result.isComplete());
    }

    private VbillRefundService refundService(DaxResult<VbillRefundResp> receipt) {
        var client = (VbillChannelClient) Proxy.newProxyInstance(
                VbillChannelClient.class.getClassLoader(), new Class<?>[]{VbillChannelClient.class},
                (proxy, method, args) -> receipt);
        return new VbillRefundService(client);
    }
}
