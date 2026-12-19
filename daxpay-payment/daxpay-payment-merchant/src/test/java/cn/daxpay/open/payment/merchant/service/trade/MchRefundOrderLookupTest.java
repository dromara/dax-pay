package cn.daxpay.open.payment.merchant.service.trade;

import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.trade.order.dao.RefundOrderManager;
import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MchRefundOrderLookupTest {
    private final PaymentContext context = mock(PaymentContext.class);
    private final RefundOrderManager manager = mock(RefundOrderManager.class);
    private final MchRefundOrderService service = new MchRefundOrderService(
            context, manager, null, null, null);

    @Test
    void usesAuthenticatedMerchantEvenWithIdenticalRefundNumbers() {
        var order = new RefundOrder();
        order.setBizRefundNo("R1");
        order.setStatus("progress");
        order.setAmount(2000L);
        when(context.getMchNo()).thenReturn("M1", "M2");
        when(manager.findByBizRefundNoAndMch("R1", "M1")).thenReturn(Optional.of(order));
        var result = service.findByBizRefundNo("R1");
        assertEquals("progress", result.getStatus());
        assertEquals("R1", result.getBizRefundNo());
        assertEquals(2000L, result.getAmount());
        assertThrows(DataNotExistException.class, () -> service.findByBizRefundNo("R1"));
        verify(manager).findByBizRefundNoAndMch("R1", "M2");
    }

    @Test
    void blankRefundNumberDoesNotQueryOrders() {
        when(context.getMchNo()).thenReturn("M1");
        assertThrows(DataNotExistException.class, () -> service.findByBizRefundNo(" "));
        verifyNoInteractions(manager);
    }

    @Test
    void missingMerchantFailsBeforeQuery() {
        assertThrows(BizInfoException.class, () -> service.findByBizRefundNo("R1"));
        verifyNoInteractions(manager);
    }
}
