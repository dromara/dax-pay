package cn.daxpay.open.channel.wechat.controller.callback;

import cn.daxpay.open.channel.wechat.code.WechatCode;
import cn.daxpay.open.payment.common.exception.CallbackBusyException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WechatCallbackControllerTest {
    @Test
    void tradeFailureAndLockContentionRequestRedelivery() {
        var failure = WechatCallbackController.answerTrade(() -> WechatCode.NOTIFY_FAIL);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, failure.getStatusCode());
        assertEquals(WechatCode.NOTIFY_FAIL, failure.getBody());

        var busy = WechatCallbackController.answerTrade(() -> {
            throw new CallbackBusyException();
        });
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, busy.getStatusCode());
        assertEquals(WechatCode.NOTIFY_FAIL, busy.getBody());
    }

    @Test
    void acceptedTradeAcknowledgesSuccess() {
        var response = WechatCallbackController.answerTrade(() -> WechatCode.NOTIFY_SUCCESS);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(WechatCode.NOTIFY_SUCCESS, response.getBody());
    }
}
