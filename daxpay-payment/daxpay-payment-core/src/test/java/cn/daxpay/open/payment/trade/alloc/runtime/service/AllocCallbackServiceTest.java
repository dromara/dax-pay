package cn.daxpay.open.payment.trade.alloc.runtime.service;

import cn.daxpay.open.payment.common.exception.CallbackBusyException;
import cn.daxpay.open.payment.trade.alloc.bo.AllocResultBo;
import cn.daxpay.open.payment.trade.alloc.dao.AllocOrderManager;
import cn.daxpay.open.payment.trade.alloc.entity.AllocOrder;
import cn.daxpay.open.payment.trade.alloc.enums.AllocOrderStatusEnum;
import cn.daxpay.open.payment.trade.alloc.enums.AllocOrderTypeEnum;
import cn.daxpay.open.payment.trade.runtime.bo.CallbackData;
import cn.daxpay.open.platform.common.redis.lock.LockExecutor;
import cn.daxpay.open.platform.core.enums.pay.notice.CallbackStatusEnum;
import cn.daxpay.open.platform.core.exception.ChannelResultUnknownException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/// # 分账回调服务单测
///
/// 覆盖明细聚合的 pending 守卫与抢锁失败抛 [CallbackBusyException]。
@ExtendWith(MockitoExtension.class)
class AllocCallbackServiceTest {

    @Mock
    private AllocAssistService assistService;

    @Mock
    private AllocOrderManager allocOrderManager;

    @Mock
    private LockExecutor lockExecutor;

    @InjectMocks
    private AllocCallbackService service;

    @Test
    @DisplayName("存在 pending 明细时不误判为 partial, 保持处理中并置 IGNORE")
    void pendingDetailShouldIgnoreInsteadOfPartial() {
        AllocOrder order = this.processingOrder();
        when(allocOrderManager.findByAllocNoNotTenant("A001")).thenReturn(Optional.of(order));
        when(allocOrderManager.findById(10L)).thenReturn(Optional.of(order));
        when(lockExecutor.tryRun(anyString(), any(Runnable.class))).thenAnswer(inv -> {
            inv.<Runnable>getArgument(1).run();
            return true;
        });

        CallbackData data = new CallbackData().setTradeNo("A001");
        List<AllocResultBo.DetailResult> details = List.of(
                new AllocResultBo.DetailResult().setReceiverAccount("u1").setResult("success"),
                new AllocResultBo.DetailResult().setReceiverAccount("u2").setResult("pending")
        );

        service.allocCallback(data, details, "M1", "CM1", "douyin");

        assertEquals(CallbackStatusEnum.IGNORE, data.getCallbackStatus());
        verify(assistService, never()).partial(any(), any());
        verify(assistService, never()).success(any(), any());
        verify(assistService, never()).fail(any(), any(), any(String.class));
    }

    @Test
    @DisplayName("全部明细为终态且有成功有失败时正常推进为 partial")
    void mixedTerminalDetailsShouldTriggerPartial() {
        AllocOrder order = this.processingOrder();
        when(allocOrderManager.findByAllocNoNotTenant("A001")).thenReturn(Optional.of(order));
        when(allocOrderManager.findById(10L)).thenReturn(Optional.of(order));
        when(lockExecutor.tryRun(anyString(), any(Runnable.class))).thenAnswer(inv -> {
            inv.<Runnable>getArgument(1).run();
            return true;
        });

        CallbackData data = new CallbackData().setTradeNo("A001");
        List<AllocResultBo.DetailResult> details = List.of(
                new AllocResultBo.DetailResult().setReceiverAccount("u1").setResult("success"),
                new AllocResultBo.DetailResult().setReceiverAccount("u2").setResult("fail")
        );

        service.allocCallback(data, details, "M1", "CM1", "douyin");

        verify(assistService).partial(order, details);
    }

    @Test
    @DisplayName("抢锁失败时置 IGNORE 并抛 CallbackBusyException 让通道重发")
    void lockNotAcquiredShouldThrowCallbackBusyException() {
        AllocOrder order = this.processingOrder();
        when(allocOrderManager.findByAllocNoNotTenant("A001")).thenReturn(Optional.of(order));
        when(lockExecutor.tryRun(anyString(), any(Runnable.class))).thenReturn(false);

        CallbackData data = new CallbackData().setTradeNo("A001");
        assertThrows(CallbackBusyException.class, () -> service.allocCallback(data, List.of(), "M1", "CM1", "douyin"));
        assertEquals(CallbackStatusEnum.IGNORE, data.getCallbackStatus());
    }

    @Test
    void presentButUnknownPlatformNumberDoesNotFallbackToChannelNumber() {
        when(allocOrderManager.findByAllocNoNotTenant("unknown")).thenReturn(Optional.empty());
        var data = new CallbackData().setTradeNo("unknown").setOutTradeNo("DY1");

        service.allocCallback(data, List.of(), "M1", "CM1", "douyin");

        assertEquals(CallbackStatusEnum.NOT_FOUND, data.getCallbackStatus());
        verify(allocOrderManager, never()).findByOutAllocNo(anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void conflictingChannelNumberCannotCompleteAFinishOrder() {
        var order = processingOrder().setAllocType(AllocOrderTypeEnum.FINISH.getCode()).setOutAllocNo("DY1");
        when(allocOrderManager.findByAllocNoNotTenant("A001")).thenReturn(Optional.of(order));
        when(allocOrderManager.findById(10L)).thenReturn(Optional.of(order));
        when(lockExecutor.tryRun(anyString(), any(Runnable.class))).thenAnswer(inv -> {
            inv.<Runnable>getArgument(1).run();
            return true;
        });
        var data = new CallbackData().setTradeNo("A001").setOutTradeNo("DY2")
                .setTradeStatus(CallbackStatusEnum.SUCCESS.getCode());

        assertThrows(ChannelResultUnknownException.class,
                () -> service.allocCallback(data, List.of(), "M1", "CM1", "douyin"));
        assertThrows(ChannelResultUnknownException.class,
                () -> service.allocCallback(data.setOutTradeNo("DY1"), List.of(), "M1", "CM2", "douyin"));
        verify(assistService, never()).success(any(), any());
    }

    private AllocOrder processingOrder() {
        AllocOrder order = new AllocOrder()
                .setAllocNo("A001")
                .setChannel("douyin")
                .setChannelMchNo("CM1")
                .setAllocType(AllocOrderTypeEnum.ALLOC.getCode())
                .setStatus(AllocOrderStatusEnum.PROCESSING.getCode());
        order.setId(10L);
        order.setMchNo("M1");
        return order;
    }
}
