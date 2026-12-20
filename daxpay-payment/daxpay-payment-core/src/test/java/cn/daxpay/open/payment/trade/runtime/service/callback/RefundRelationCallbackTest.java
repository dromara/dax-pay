package cn.daxpay.open.payment.trade.runtime.service.callback;

import cn.daxpay.open.payment.trade.enums.RefundOrderStatusEnum;
import cn.daxpay.open.payment.trade.order.dao.RefundOrderManager;
import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import cn.daxpay.open.payment.trade.runtime.bo.RefundCallbackData;
import cn.daxpay.open.payment.trade.runtime.bo.RefundResultBo;
import cn.daxpay.open.platform.core.code.DaxPayErrorCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.payment.trade.runtime.service.refund.RefundSettleService;
import cn.daxpay.open.platform.common.redis.lock.LockExecutor;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.enums.pay.notice.CallbackStatusEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RefundRelationCallbackTest {

    private final RefundOrderManager manager = Mockito.mock(RefundOrderManager.class);
    private final RefundSettleService settle = Mockito.mock(RefundSettleService.class);
    private final LockExecutor locks = Mockito.mock(LockExecutor.class);
    private final RefundCallbackService service = new RefundCallbackService(manager, settle, locks);
    private final RefundOrder order = new RefundOrder();
    private final RefundCallbackData data = new RefundCallbackData()
            .setRelationOrderNo("REF").setOutRefundNo("UP").setRefundAmount(123L)
            .setTradeStatus(CallbackStatusEnum.SUCCESS.getCode());

    @BeforeEach
    void setup() {
        Mockito.when(locks.tryRun(Mockito.anyString(), Mockito.any(Runnable.class))).thenAnswer(call -> {
            call.getArgument(1, Runnable.class).run();
            return true;
        });
        order.setId(1L);
        order.setRefundNo("PLATFORM");
        order.setAmount(123L);
        order.setStatus(RefundOrderStatusEnum.PROGRESS.getCode());
        order.setProduct(ProductEnum.SAND_PAY.getCode());
        order.setMchNo("M");
        order.setChannelMchNo("C");
        Mockito.when(manager.findByRelationOrderNo("REF")).thenReturn(Optional.of(order));
    }

    @ParameterizedTest
    @EnumSource(value = ProductEnum.class, names = {"KUAIQIAN_PAY", "YOUZAN_PAY", "LLIAN_PAY", "YIZHIFU_PAY", "SAND_PAY"})
    void resolvesOnlyBySubmittedRelation(ProductEnum product) {
        order.setProduct(product.getCode());
        Mockito.when(settle.applyChannelResult(Mockito.eq(order), Mockito.any())).thenReturn(true);
        assertTrue(service.refundByRelation(data, "M", "C", product));
        assertEquals("PLATFORM", data.getRefundNo());
        Mockito.verify(settle).applyChannelResult(order, new RefundResultBo()
                .setStatus(RefundOrderStatusEnum.SUCCESS).setRefundAmount(123L)
                .setOutRefundNo("UP").setRelationOrderNo("REF"));
        Mockito.verify(manager, Mockito.never()).findByRefundNo(Mockito.anyString());
    }

    @Test
    void rejectsOtherOwnersAndMissingRelationsWithoutFallback() {
        assertFalse(service.refundByRelation(data, "OTHER", "C", ProductEnum.SAND_PAY));
        assertFalse(service.refundByRelation(data, "M", "OTHER", ProductEnum.SAND_PAY));
        assertFalse(service.refundByRelation(data, "M", "C", ProductEnum.LLIAN_PAY));
        assertFalse(service.refundByRelation(data.setRelationOrderNo("MISSING"), "M", "C", ProductEnum.SAND_PAY));
        assertFalse(service.refundByRelation(data.setRelationOrderNo(null), "M", "C", ProductEnum.SAND_PAY));
        assertEquals(CallbackStatusEnum.NOT_FOUND, data.getCallbackStatus());
        Mockito.verify(manager, Mockito.never()).findByOutRefundNo(Mockito.anyString());
        Mockito.verifyNoInteractions(settle);
    }

    @Test
    void amountConflictCannotSettleOrRelease() {
        data.setRefundAmount(900L);
        Mockito.when(settle.applyChannelResult(Mockito.eq(order), Mockito.any()))
                .thenThrow(new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR,
                        "error.payment.callback.payAmountMismatch", 123L, 900L));
        assertFalse(service.refundByRelation(data, "M", "C", ProductEnum.SAND_PAY));
        assertEquals(CallbackStatusEnum.EXCEPTION, data.getCallbackStatus());
        assertEquals("error.payment.callback.payAmountMismatch", data.getCallbackErrorKey());
    }

    @Test
    void nonFinalNotificationDoesNotRelease() {
        data.setTradeStatus(null).setTradeErrorMsg("PENDING");
        assertTrue(service.refundByRelation(data, "M", "C", ProductEnum.SAND_PAY));
        assertEquals(CallbackStatusEnum.IGNORE, data.getCallbackStatus());
        Mockito.verifyNoInteractions(settle);
    }
}
