package cn.daxpay.open.payment.trade.runtime.service.sync;

import cn.daxpay.open.payment.strategy.PaymentStrategyFactory;
import cn.daxpay.open.payment.strategy.sync.AbsSyncPayOrderStrategy;
import cn.daxpay.open.payment.trade.order.entity.GatewayPayOrder;
import cn.daxpay.open.payment.trade.order.entity.NormalPayOrder;
import cn.daxpay.open.payment.trade.abnormal.service.AbnormalOrderService;
import cn.daxpay.open.payment.trade.enums.PayFundStatusEnum;
import cn.daxpay.open.payment.trade.enums.PayTradeTypeEnum;
import cn.daxpay.open.payment.trade.order.dao.GatewayPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.NormalPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.record.entity.PaySyncRecord;
import cn.daxpay.open.payment.trade.record.service.PaySyncRecordService;
import cn.daxpay.open.payment.trade.runtime.bo.PaySyncResultBo;
import cn.daxpay.open.payment.trade.runtime.service.lookup.PayTradeLookupService;
import cn.daxpay.open.payment.trade.runtime.service.pay.common.PayUniHandleService;
import cn.daxpay.open.payment.unipay.result.trade.pay.NormalPaySyncResult;
import cn.daxpay.open.platform.common.redis.lock.LockExecutor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

/// # 支付同步核心分支单测
///
/// 覆盖 CANCEL 状态调整、查单失败不触发远程关单、空 outOrderNo 不覆写已有通道单号。
@ExtendWith(MockitoExtension.class)
class PaySyncServiceTest {

    @Mock
    private PayTradeManager payTradeManager;
    @Mock
    private NormalPayOrderManager payNormalOrderManager;
    @Mock
    private GatewayPayOrderManager gatewayPayOrderManager;
    @Mock
    private PayTradeLookupService payTradeLookupService;
    @Mock
    private PayUniHandleService payUniHandleService;
    @Mock
    private PaySyncRecordService paySyncRecordService;
    @Mock
    private AbnormalOrderService abnormalOrderService;
    @Mock
    private LockExecutor lockExecutor;

    private PaySyncService service;

    @BeforeEach
    void setUp() {
        service = new PaySyncService(
                payTradeManager,
                payNormalOrderManager,
                gatewayPayOrderManager,
                payTradeLookupService,
                payUniHandleService,
                paySyncRecordService,
                abnormalOrderService,
                lockExecutor,
                null,
                null,
                null
        );
    }

    @Test
    @DisplayName("同步返回 CANCEL 状态时调用 payUniHandleService.payClose(trade, true)")
    void syncCancelShouldCallPayCloseWithUseCancelTrue() throws Exception {
        PayTrade trade = this.processingTrade();
        PaySyncResultBo syncResult = new PaySyncResultBo()
                .setSyncSuccess(true)
                .setPayStatus(PayFundStatusEnum.CANCEL);

        NormalPaySyncResult res = invokeDoSyncPersist(trade, syncResult, OffsetDateTime.now(ZoneOffset.UTC).plusMinutes(5));

        assertTrue(res.isAdjust());
        verify(payUniHandleService).payClose(trade, true);
        verify(paySyncRecordService).saveRecord(any(PaySyncRecord.class));
    }

    @Test
    @DisplayName("查单失败时保留已有 outOrderNo 且不触发状态调整")
    void syncFailedShouldKeepOutOrderNoAndSkipAdjust() throws Exception {
        PayTrade trade = this.processingTrade();
        trade.setOutOrderNo("OUT_EXIST_123");
        PaySyncResultBo syncResult = new PaySyncResultBo()
                .setSyncSuccess(false)
                .setPayStatus(null)
                .setOutOrderNo(null)
                .setSyncErrorMsg("timeout");

        NormalPaySyncResult res = invokeDoSyncPersist(trade, syncResult, OffsetDateTime.now(ZoneOffset.UTC).minusMinutes(10));

        assertFalse(res.isAdjust());
        assertEquals("OUT_EXIST_123", trade.getOutOrderNo());
        verify(payTradeManager, never()).updateById(any());
        verifyNoInteractions(payUniHandleService);
        ArgumentCaptor<PaySyncRecord> captor = ArgumentCaptor.forClass(PaySyncRecord.class);
        verify(paySyncRecordService).saveRecord(captor.capture());
        assertFalse(captor.getValue().isAdjust());
        assertEquals("OUT_EXIST_123", captor.getValue().getOutTradeNo());
    }

    @Test
    @DisplayName("查单失败且已过期时不触发远程关单(needRemoteClose=false)")
    void syncFailedExpiredShouldNotTriggerRemoteClose() throws Exception {
        PayTrade trade = this.processingTrade();
        PaySyncResultBo syncResult = new PaySyncResultBo()
                .setSyncSuccess(false)
                .setPayStatus(null);

        boolean needClose = invokeNeedRemoteClose(trade, syncResult, OffsetDateTime.now(ZoneOffset.UTC).minusMinutes(30));

        assertFalse(needClose);
    }

    @Test
    void retryQueryFailureWritesOnlySyncHistory() {
        var trade = processingTrade().setContainerId(22L);
        var order = new NormalPayOrder().setProduct("wechat_pay").setBizOrderNo("B22");
        org.mockito.Mockito.when(payNormalOrderManager.findById(22L)).thenReturn(java.util.Optional.of(order));
        var failure = new IllegalStateException("query");
        try (var factory = org.mockito.Mockito.mockStatic(PaymentStrategyFactory.class)) {
            factory.when(() -> PaymentStrategyFactory.createByProduct("wechat_pay", AbsSyncPayOrderStrategy.class))
                    .thenThrow(failure);
            var actual = org.junit.jupiter.api.Assertions.assertThrows(IllegalStateException.class,
                    () -> service.retryLocked(trade, false));
            org.junit.jupiter.api.Assertions.assertSame(failure, actual);
        }
        var record = ArgumentCaptor.forClass(PaySyncRecord.class);
        verify(paySyncRecordService).saveRecord(record.capture());
        assertEquals("CLOSE_RETRY_QUERY_FAILED", record.getValue().getErrorCode());
        verifyNoInteractions(payUniHandleService);
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void timeoutReturnsUpdatedOrderStatus(boolean gateway) throws Exception {
        var trade = processingTrade().setContainerId(9L);
        if (gateway) {
            trade.setTradeType(PayTradeTypeEnum.GATEWAY.getCode());
            when(gatewayPayOrderManager.findById(9L)).thenReturn(Optional.of(new GatewayPayOrder().setStatus("expired")));
        } else {
            when(payNormalOrderManager.findById(9L)).thenReturn(Optional.of(new NormalPayOrder().setStatus("expired")));
        }
        doAnswer(call -> {
            trade.setStatus(PayFundStatusEnum.CLOSE.getCode());
            return null;
        }).when(payUniHandleService).payTimeout(trade);
        var result = invokeDoSyncPersist(trade, new PaySyncResultBo()
                .setPayStatus(PayFundStatusEnum.CLOSE).setRemoteClose(true), OffsetDateTime.now().minusMinutes(1));
        assertEquals("timeout", result.getOrderStatus());
        assertEquals("close", result.getFundStatus());
    }

    private PayTrade processingTrade() {
        PayTrade trade = new PayTrade()
                .setAppId("APP1")
                .setTradeNo("P001")
                .setTradeType(PayTradeTypeEnum.NORMAL.getCode())
                .setStatus(PayFundStatusEnum.PROCESSING.getCode())
                .setAmount(100L);
        trade.setMchNo("M100");
        trade.setId(1L);
        return trade;
    }

    private Object createContainerInfo(OffsetDateTime expiredTime) throws Exception {
        Class<?> clazz = Class.forName(
                "cn.daxpay.open.payment.trade.runtime.service.sync.PaySyncService$ContainerInfo");
        Constructor<?> ctor = clazz.getDeclaredConstructors()[0];
        ctor.setAccessible(true);
        return ctor.newInstance(
                "O001", "B001", "wechat_pay", "wechat", "wait_pay",
                expiredTime, "CM100", "wechat_qr", "wx1", "127.0.0.1", null, null);
    }

    private NormalPaySyncResult invokeDoSyncPersist(PayTrade trade, PaySyncResultBo syncResult,
                                                    OffsetDateTime expiredTime) throws Exception {
        Object info = createContainerInfo(expiredTime);
        Method method = PaySyncService.class.getDeclaredMethod(
                "doSyncPersist", PayTrade.class, PaySyncResultBo.class, info.getClass());
        method.setAccessible(true);
        return (NormalPaySyncResult) method.invoke(service, trade, syncResult, info);
    }

    private boolean invokeNeedRemoteClose(PayTrade trade, PaySyncResultBo syncResult,
                                          OffsetDateTime expiredTime) throws Exception {
        Object info = createContainerInfo(expiredTime);
        Method method = PaySyncService.class.getDeclaredMethod(
                "needRemoteClose", PaySyncResultBo.class, PayTrade.class, info.getClass());
        method.setAccessible(true);
        return (boolean) method.invoke(service, syncResult, trade, info);
    }
}
