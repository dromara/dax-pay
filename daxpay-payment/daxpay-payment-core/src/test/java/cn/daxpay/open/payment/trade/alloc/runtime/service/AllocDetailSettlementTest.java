package cn.daxpay.open.payment.trade.alloc.runtime.service;

import cn.daxpay.open.payment.strategy.alloc.AbsAllocStrategy;
import cn.daxpay.open.payment.strategy.alloc.AllocStrategyContext;
import cn.daxpay.open.payment.strategy.alloc.AllocStrategyFactory;
import cn.daxpay.open.payment.trade.alloc.bo.AllocResultBo;
import cn.daxpay.open.payment.trade.alloc.dao.AllocDetailManager;
import cn.daxpay.open.payment.trade.alloc.dao.AllocOrderManager;
import cn.daxpay.open.payment.trade.alloc.entity.AllocDetail;
import cn.daxpay.open.payment.trade.alloc.entity.AllocOrder;
import cn.daxpay.open.payment.trade.alloc.param.AllocParam;
import cn.daxpay.open.payment.trade.notice.service.TradeNoticeBridge;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.platform.common.artemis.service.ArtemisTemplateService;
import cn.daxpay.open.platform.common.i18n.util.BizErrorMessageUtil;
import cn.daxpay.open.platform.core.enums.pay.notice.NoticeEventEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.ChannelResultUnknownException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class AllocDetailSettlementTest {

    private final AllocOrderManager orders = mock(AllocOrderManager.class);
    private final AllocDetailManager details = mock(AllocDetailManager.class);
    private final PayTradeManager trades = mock(PayTradeManager.class);
    private final TradeNoticeBridge notices = mock(TradeNoticeBridge.class);
    private final AllocAssistService assist = new AllocAssistService(null, orders, details, trades, notices);
    private final AllocOrder order = new AllocOrder().setAllocNo("A").setTradeNo("T")
            .setAllocType("alloc").setStatus("processing").setFinishMode("manual");
    private final PayTrade trade = new PayTrade().setTradeNo("T").setAllocatedAmount(100L);
    private final AllocDetail first = new AllocDetail().setReceiverAccount("U1").setAmount(3000L).setResult("pending");
    private final AllocDetail second = new AllocDetail().setReceiverAccount("U2").setAmount(2000L).setResult("pending");

    private AllocResultBo.DetailResult result(String account, String status) {
        return new AllocResultBo.DetailResult().setReceiverAccount(account).setResult(status);
    }

    @ParameterizedTest
    @ValueSource(strings = {"missing", "U1", "unknown", " "})
    void rejectsMissingDuplicateUnknownAndBlankAccounts(String account) {
        when(details.findAllByAllocNo("A")).thenReturn(List.of(first, second));
        var one = result("U1", "success");
        var received = account.equals("missing") ? List.of(one) : List.of(one, result(account, "success"));

        assertThrows(ChannelResultUnknownException.class, () -> assist.success(order, received));

        assertEquals("processing", order.getStatus());
        verify(details, never()).casUpdateResult(any(), any());
        verifyNoInteractions(orders, trades, notices);
    }

    @Test
    void resultWithMismatchedAmountCannotSettle() {
        when(details.findAllByAllocNo("A")).thenReturn(List.of(first, second));
        var received = List.of(result("U1", "success").setAmount(3000L),
                result("U2", "success").setAmount(2500L));

        assertThrows(ChannelResultUnknownException.class, () -> assist.success(order, received));

        assertEquals("processing", order.getStatus());
        verify(details, never()).casUpdateResult(any(), any());
        verifyNoInteractions(orders, trades, notices);
    }

    @Test
    void incompleteFailureCannotReleaseFunds() {
        when(details.findAllByAllocNo("A")).thenReturn(List.of(first, second));
        assertThrows(ChannelResultUnknownException.class,
                () -> assist.fail(order, List.of(result("U2", "fail")), "failed"));
        verifyNoInteractions(orders, trades, notices);
    }

    @Test
    void losingOrderCasDoesNotWriteAnyDetail() {
        when(details.findAllByAllocNo("A")).thenReturn(List.of(first, second));
        when(orders.casUpdateStatus(order, Set.of("processing"))).thenReturn(false);
        assertFalse(assist.success(order, List.of(result("U1", "success"), result("U2", "success"))));
        verify(details, never()).casUpdateResult(any(), any());
        verifyNoInteractions(trades, notices);
    }

    @Test
    void losingDetailCasAbortsSettlement() {
        when(details.findAllByAllocNo("A")).thenReturn(List.of(first, second));
        when(orders.casUpdateStatus(order, Set.of("processing"))).thenReturn(true);
        when(details.casUpdateResult(first, Set.of("pending"))).thenReturn(true);
        when(details.casUpdateResult(second, Set.of("pending"))).thenReturn(false);
        assertThrows(BizInfoException.class,
                () -> assist.partial(order, List.of(result("U1", "success"), result("U2", "fail"))));
        verify(details).casUpdateResult(second, Set.of("pending"));
        verifyNoInteractions(trades, notices);
    }

    @Test
    void outOfOrderResultsCountOnlySuccessfulLocalAmount() {
        when(details.findAllByAllocNo("A")).thenReturn(List.of(first, second));
        when(orders.casUpdateStatus(order, Set.of("processing"))).thenReturn(true);
        when(details.casUpdateResult(any(), eq(Set.of("pending")))).thenReturn(true);
        when(trades.findByTradeNo("T")).thenReturn(Optional.of(trade));
        when(trades.updateById(trade)).thenReturn(1);

        assertTrue(assist.partial(order, List.of(result("U2", "fail"), result("U1", "success"))));

        assertEquals("success", first.getResult());
        assertEquals("fail", second.getResult());
        assertEquals(3100L, trade.getAllocatedAmount());
        assertEquals("allocated", trade.getAllocStatus());
        verify(notices).dispatchAlloc(order, NoticeEventEnum.ALLOC_SUCCESS);
    }

    @Test
    void finishDoesNotRequireReceiversOrChangeTotal() {
        order.setAllocType("finish");
        when(orders.casUpdateStatus(order, Set.of("processing"))).thenReturn(true);
        when(trades.findByTradeNo("T")).thenReturn(Optional.of(trade));
        when(trades.updateById(trade)).thenReturn(1);
        assertTrue(assist.success(order, null));
        assertEquals("finished", trade.getAllocStatus());
        assertEquals(100L, trade.getAllocatedAmount());
        verifyNoInteractions(details);
    }

    @Test
    void localFailureAfterChannelResponseIsNotAChannelRejection() {
        var self = mock(AllocStartService.class);
        var settlement = mock(AllocAssistService.class);
        var service = new AllocStartService(settlement, null, null, orders, null, null, trades, null, null,
                null, null, null, mock(ArtemisTemplateService.class), self);
        var context = new AllocStrategyContext().setAllocOrder(order).setChannel("mock");
        var strategy = mock(AbsAllocStrategy.class);
        var param = new AllocParam();
        when(self.createOrder(param)).thenReturn(context);
        when(strategy.doAlloc(context)).thenReturn(new AllocResultBo().setDetails(List.of(result("U1", "success"))));
        when(settlement.success(eq(order), anyList())).thenThrow(new BizInfoException("pay.error.alloc.allocProcessing"));
        try (var factory = mockStatic(AllocStrategyFactory.class)) {
            factory.when(() -> AllocStrategyFactory.create("mock")).thenReturn(strategy);
            assertThrows(ChannelResultUnknownException.class, () -> service.startWithTradeLock(param));
        }
        verify(settlement).success(eq(order), anyList());
        verify(settlement, never()).fail(any(), any(), any(BizErrorMessageUtil.BizErrorDetail.class));
    }
}
