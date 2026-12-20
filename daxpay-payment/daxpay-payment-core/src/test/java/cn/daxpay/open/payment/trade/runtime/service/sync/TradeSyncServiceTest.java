package cn.daxpay.open.payment.trade.runtime.service.sync;

import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.trade.enums.PayFundStatusEnum;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.dao.RefundOrderManager;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.runtime.service.refund.RefundSyncService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/// # 定时支付同步状态白名单单测
///
/// 覆盖撤销(CANCEL)单必须进入定时同步窗口:
/// 撤销后通道实际已付款且回调丢失时, 依赖本窗口发现并落 cancel_paid 异常订单。
@ExtendWith(MockitoExtension.class)
class TradeSyncServiceTest {

    private static final String TRADE_NO = "T20261128001";
    private static final String MCH_NO = "M100";

    @Mock
    private PayTradeManager payTradeManager;

    @Mock
    private RefundOrderManager refundOrderManager;

    @Mock
    private PaySyncService paySyncService;

    @Mock
    private RefundSyncService refundSyncService;

    @Mock
    private PaymentContext paymentContext;

    @InjectMocks
    private TradeSyncService service;

    @Test
    @DisplayName("撤销单(CANCEL)进入定时同步, 不再被状态白名单拦截")
    void syncPayTradeCancelShouldProceed() {
        PayTrade trade = this.trade(PayFundStatusEnum.CANCEL);
        when(payTradeManager.findByTradeNoNotTenant(TRADE_NO)).thenReturn(Optional.of(trade));
        doAnswer(invocation -> {
            Runnable action = invocation.getArgument(0);
            action.run();
            return null;
        }).when(paymentContext).runAs(any(Runnable.class));

        service.syncPayTrade(TRADE_NO);

        verify(paymentContext).setMchNo(MCH_NO);
        verify(paySyncService).syncPayOrderFromJob(trade);
    }

    @Test
    @DisplayName("成功单(SUCCESS)仍被状态白名单拦截, 不触发通道查单")
    void syncPayTradeSuccessShouldSkip() {
        PayTrade trade = this.trade(PayFundStatusEnum.SUCCESS);
        when(payTradeManager.findByTradeNoNotTenant(TRADE_NO)).thenReturn(Optional.of(trade));

        service.syncPayTrade(TRADE_NO);

        verifyNoInteractions(paySyncService, paymentContext);
    }

    @Test
    void skipUnsupportedRefundQueryBeforeTenantSwitch() {
        var refund = new cn.daxpay.open.payment.trade.order.entity.RefundOrder()
                .setProduct("ysep_pay")
                .setStatus(cn.daxpay.open.payment.trade.enums.RefundOrderStatusEnum.PROGRESS.getCode());
        refund.setMchNo(MCH_NO);
        when(refundOrderManager.findByRefundNoNotTenant("R1")).thenReturn(Optional.of(refund));
        service.syncRefundOrder("R1");
        verifyNoInteractions(refundSyncService, paymentContext);
    }

    private PayTrade trade(PayFundStatusEnum status) {
        PayTrade trade = new PayTrade()
                .setTradeNo(TRADE_NO)
                .setStatus(status.getCode());
        // setMchNo 在父类上, 链式返回父类型, 单独赋值
        trade.setMchNo(MCH_NO);
        return trade;
    }
}
