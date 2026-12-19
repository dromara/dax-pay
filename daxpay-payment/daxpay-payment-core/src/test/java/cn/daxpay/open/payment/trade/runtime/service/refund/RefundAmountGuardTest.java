package cn.daxpay.open.payment.trade.runtime.service.refund;

import cn.daxpay.open.payment.strategy.PaymentStrategyFactory;
import cn.daxpay.open.payment.strategy.refund.AbsSyncRefundStrategy;
import cn.daxpay.open.payment.trade.enums.RefundOrderStatusEnum;
import cn.daxpay.open.payment.trade.order.dao.RefundOrderManager;
import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import cn.daxpay.open.payment.trade.runtime.bo.RefundResultBo;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mockito;

import java.util.Optional;

class RefundAmountGuardTest {

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {90, 100, 110})
    void doNotSettleConflictingRefundAmount(Long amount) {
        var manager = Mockito.mock(RefundOrderManager.class);
        var settle = Mockito.mock(RefundSettleService.class);
        var strategy = Mockito.mock(AbsSyncRefundStrategy.class);
        var order = new RefundOrder();
        order.setId(1L);
        order.setProduct("jee_pay");
        order.setAmount(100L);
        order.setStatus(RefundOrderStatusEnum.PROGRESS.getCode());
        Mockito.when(manager.findById(1L)).thenReturn(Optional.of(order));
        Mockito.when(strategy.doSync(order)).thenReturn(new RefundResultBo()
                .setStatus(RefundOrderStatusEnum.SUCCESS).setRefundAmount(amount));
        try (var factory = Mockito.mockStatic(PaymentStrategyFactory.class)) {
            factory.when(() -> PaymentStrategyFactory.createByProduct("jee_pay", AbsSyncRefundStrategy.class))
                    .thenReturn(strategy);
            new RefundSyncService(manager, settle).sync(order);
        }
        if (amount == null || amount == 100L) {
            Mockito.verify(settle).settleSuccess(1L, null, null, null);
        } else {
            Mockito.verifyNoInteractions(settle);
        }
    }
}
