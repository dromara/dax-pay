package cn.daxpay.open.channel.douyin.service.callback;

import cn.daxpay.open.platform.core.enums.pay.notice.CallbackStatusEnum;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class DouyinAllocCallbackServiceTest {

    @Test
    void finishedIsSuccessfulAndUnknownStateDoesNotClose() {
        assertEquals(CallbackStatusEnum.SUCCESS.getCode(), DouyinAllocCallbackService.mapTradeStatus("FINISHED"));
        assertEquals(CallbackStatusEnum.CLOSE.getCode(), DouyinAllocCallbackService.mapTradeStatus("CLOSED"));
        assertNull(DouyinAllocCallbackService.mapTradeStatus("UNKNOWN"));
        assertNull(DouyinAllocCallbackService.mapTradeStatus(null));
    }
}
