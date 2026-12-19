package cn.daxpay.open.payment.trade.complaint.service;

import cn.daxpay.open.payment.common.notify.NotifyMessageFacade;
import cn.daxpay.open.payment.trade.complaint.entity.PayComplaint;
import cn.daxpay.open.platform.common.i18n.util.I18nUtil;
import cn.daxpay.open.platform.notify.dao.message.NotifyMessageManager;
import cn.daxpay.open.platform.notify.enums.message.NotifyTargetTypeEnum;
import cn.daxpay.open.platform.notify.param.message.NotifyMessagePayload;
import cn.daxpay.open.platform.notify.param.message.NotifyMessageSendParam;
import cn.daxpay.open.platform.notify.service.message.NotifyMessageRenderService;
import cn.daxpay.open.platform.notify.service.message.NotifyMessageSendService;
import cn.daxpay.open.platform.notify.service.notice.NotifySseService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionSynchronizationUtils;

import java.time.OffsetDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class ComplaintEventNotifierTest {

    @Test
    void sendsSseOnlyOnCommit() {
        var sse = mock(NotifySseService.class);
        var sender = new NotifyMessageSendService(mock(NotifyMessageManager.class), sse);
        var payload = new NotifyMessagePayload().setDedupBase("event:nego:2");
        TransactionSynchronizationManager.initSynchronization();
        try {
            sender.sendToUsers(List.of(1L), payload);
            TransactionSynchronizationUtils.triggerAfterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK);
            verifyNoInteractions(sse);
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
        TransactionSynchronizationManager.initSynchronization();
        try {
            sender.sendToUsers(List.of(1L), payload);
            verifyNoInteractions(sse);
            TransactionSynchronizationUtils.triggerAfterCommit();
            verify(sse).publishMessageCreated(1L);
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void eachMessageAndDeadlineHasAnIndependentStableKey() {
        var facade = mock(NotifyMessageFacade.class);
        var notifier = new ComplaintEventNotifier(facade);
        var renderer = new NotifyMessageRenderService();
        var complaint = new PayComplaint().setComplaintNo("C1").setComplaintType("测试");
        complaint.setMchNo("M1");
        complaint.setId(100L);
        try (var ignored = mockStatic(I18nUtil.class)) {
            notifier.messageAdded(complaint, 1L);
            notifier.messageAdded(complaint, 2L);
            notifier.messageAdded(complaint, 2L);
            notifier.nearDeadline(complaint, true, OffsetDateTime.now());
            notifier.nearDeadline(complaint, false, OffsetDateTime.now());
            notifier.overdue(complaint, true);
            notifier.overdue(complaint, false);
            var captor = ArgumentCaptor.forClass(NotifyMessageSendParam.class);
            verify(facade, times(14)).notify(captor.capture());
            var keys = captor.getAllValues().stream()
                    .filter(param -> param.getTargetType() == NotifyTargetTypeEnum.mchAdmin)
                    .map(param -> renderer.render(param, "merchant", "M1"))
                    .map(payload -> {
                        assertEquals("C1", payload.getBizNo());
                        assertEquals(100L, payload.getBizId());
                        return payload.getDedupBase();
                    }).toList();
            assertEquals(7, keys.size());
            assertEquals(6, keys.stream().distinct().count());
            assertEquals(keys.get(1), keys.get(2));
            assertTrue(keys.stream().allMatch(key -> key.length() + 21 <= 191));
        }
    }
}
