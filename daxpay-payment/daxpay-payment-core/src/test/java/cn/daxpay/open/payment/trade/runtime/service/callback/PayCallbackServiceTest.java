package cn.daxpay.open.payment.trade.runtime.service.callback;

import cn.daxpay.open.payment.trade.runtime.bo.CallbackData;
import cn.daxpay.open.platform.core.enums.pay.notice.CallbackStatusEnum;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class PayCallbackServiceTest {
    @Test
    void onlyExplicitTerminalStatesReachSettlement() {
        PayCallbackService service = Mockito.mock(PayCallbackService.class);
        for (String status : new String[]{null, "10", "PROCESSING", "unknown", "success", "fail"}) {
            CallbackData data = new CallbackData().setTradeStatus(status);
            Mockito.doCallRealMethod().when(service).payCallbackIfFinal(data);
            service.payCallbackIfFinal(data);
            if ("success".equals(status) || "fail".equals(status)) {
                Mockito.verify(service).payCallback(data);
            } else {
                Mockito.verify(service, Mockito.never()).payCallback(data);
                Assertions.assertEquals(CallbackStatusEnum.IGNORE, data.getCallbackStatus());
            }
        }
    }
}
