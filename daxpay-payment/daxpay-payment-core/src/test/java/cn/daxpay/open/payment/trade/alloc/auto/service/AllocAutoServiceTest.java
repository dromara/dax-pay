package cn.daxpay.open.payment.trade.alloc.auto.service;

import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.trade.alloc.auto.dao.AllocAutoRuleManager;
import cn.daxpay.open.payment.trade.alloc.auto.dao.AllocAutoTaskManager;
import cn.daxpay.open.payment.trade.alloc.auto.mq.AllocAutoProducer;
import cn.daxpay.open.payment.trade.alloc.entity.AllocOrder;
import cn.daxpay.open.payment.trade.alloc.enums.AllocOrderStatusEnum;
import cn.daxpay.open.payment.trade.alloc.group.dao.AllocGroupManager;
import cn.daxpay.open.payment.trade.alloc.group.service.AllocGroupService;
import cn.daxpay.open.payment.trade.alloc.param.AllocFinishParam;
import cn.daxpay.open.payment.trade.alloc.runtime.service.AllocAssistService;
import cn.daxpay.open.payment.trade.alloc.runtime.service.AllocCapabilityService;
import cn.daxpay.open.payment.trade.alloc.runtime.service.AllocFinishService;
import cn.daxpay.open.payment.trade.alloc.runtime.service.AllocStartService;
import cn.daxpay.open.payment.trade.order.dao.GatewayPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.NormalPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.dao.RefundOrderManager;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/// # 自动分账/完结失败重试单测
///
/// 覆盖历史仅存在 fail 单据时自动生成 -R{n} 重试单号, 存在非 fail 单据时幂等跳过。
@ExtendWith(MockitoExtension.class)
class AllocAutoServiceTest {

    @Mock
    private AllocAutoTaskManager allocAutoTaskManager;
    @Mock
    private AllocAutoRuleManager allocAutoRuleManager;
    @Mock
    private AllocGroupManager allocGroupManager;
    @Mock
    private AllocGroupService allocGroupService;
    @Mock
    private AllocStartService allocStartService;
    @Mock
    private AllocFinishService allocFinishService;
    @Mock
    private AllocAssistService allocAssistService;
    @Mock
    private AllocCapabilityService allocCapabilityService;
    @Mock
    private AllocAutoProducer allocAutoProducer;
    @Mock
    private PayTradeManager payTradeManager;
    @Mock
    private NormalPayOrderManager normalPayOrderManager;
    @Mock
    private GatewayPayOrderManager gatewayPayOrderManager;
    @Mock
    private RefundOrderManager refundOrderManager;
    @Mock
    private PaymentContext paymentContext;

    @InjectMocks
    private AllocAutoService service;

    @Test
    @DisplayName("自动完结历史仅存在 fail 单据时生成 -R1 重试单号再次发起")
    void finishTimedOutAllocShouldRetryWithSuffixWhenOnlyFailedHistoryExists() {
        PayTrade trade = new PayTrade().setTradeNo("T1001");
        trade.setMchNo("M100");
        AllocOrder failedOrder = new AllocOrder()
                .setAllocNo("AF001")
                .setBizAllocNo("AUTOEND-T1001")
                .setStatus(AllocOrderStatusEnum.FAIL.getCode());
        when(allocAssistService.findAllByTradeNoAndBizPrefix("T1001", "M100", "AUTOEND-T1001"))
                .thenReturn(List.of(failedOrder));

        boolean started = service.finishTimedOutAlloc(trade);

        assertTrue(started);
        ArgumentCaptor<AllocFinishParam> captor = ArgumentCaptor.forClass(AllocFinishParam.class);
        verify(allocFinishService).finish(captor.capture());
        assertEquals("AUTOEND-T1001-R1", captor.getValue().getBizAllocNo());
    }

    @Test
    @DisplayName("自动完结已存在 processing 单据时幂等跳过不重复发起")
    void finishTimedOutAllocShouldSkipWhenProcessingOrderExists() {
        PayTrade trade = new PayTrade().setTradeNo("T1002");
        trade.setMchNo("M100");
        AllocOrder processingOrder = new AllocOrder()
                .setAllocNo("AF002")
                .setBizAllocNo("AUTOEND-T1002")
                .setStatus(AllocOrderStatusEnum.PROCESSING.getCode());
        when(allocAssistService.findAllByTradeNoAndBizPrefix("T1002", "M100", "AUTOEND-T1002"))
                .thenReturn(List.of(processingOrder));

        boolean started = service.finishTimedOutAlloc(trade);

        assertFalse(started);
        verifyNoInteractions(allocFinishService);
    }
}
