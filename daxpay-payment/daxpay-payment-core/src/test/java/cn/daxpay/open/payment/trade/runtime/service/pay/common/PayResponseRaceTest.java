package cn.daxpay.open.payment.trade.runtime.service.pay.common;

import cn.daxpay.open.payment.common.lock.TradeLockKeys;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.trade.enums.GatewayOrderStatusEnum;
import cn.daxpay.open.payment.trade.enums.NormalPayOrderStatusEnum;
import cn.daxpay.open.payment.trade.enums.PayFundStatusEnum;
import cn.daxpay.open.payment.trade.enums.PayTradeTypeEnum;
import cn.daxpay.open.payment.trade.notice.service.TradeNoticeBridge;
import cn.daxpay.open.payment.trade.flow.service.FundFlowService;
import cn.daxpay.open.payment.trade.runtime.service.plugin.PayPluginAssistService;
import cn.daxpay.open.platform.common.redis.lock.LockExecutor;
import cn.daxpay.open.platform.core.exception.ChannelResultUnknownException;
import cn.daxpay.open.platform.core.exception.ChannelUnavailableException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.ApplicationEventPublisher;
import cn.daxpay.open.payment.trade.order.dao.GatewayPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.NormalPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.entity.GatewayPayOrder;
import cn.daxpay.open.payment.trade.order.entity.NormalPayOrder;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.runtime.bo.PayTradeResultBo;
import cn.daxpay.open.payment.trade.runtime.service.pay.gateway.GatewayPayHandleService;
import cn.daxpay.open.payment.trade.runtime.service.pay.gateway.support.GatewayRoutePinStore;
import cn.daxpay.open.payment.trade.runtime.service.pay.normal.NormalPayAssistService;
import cn.daxpay.open.payment.trade.runtime.service.pay.normal.NormalPayService;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.converter.HttpMessageConversionException;
import org.springframework.http.converter.HttpMessageNotWritableException;
import org.springframework.web.client.RestClientException;

import javax.sql.DataSource;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class PayResponseRaceTest {
    private final PayTradeManager trades = mock(PayTradeManager.class);
    private final NormalPayOrderManager normal = mock(NormalPayOrderManager.class);
    private final GatewayPayOrderManager gateway = mock(GatewayPayOrderManager.class);
    private final TradeNoticeBridge notices = mock(TradeNoticeBridge.class);
    private final PayUniHandleService handler = new PayUniHandleService(trades, normal, gateway,
            null, notices, null, null, null, null);

    private PayTrade trade(PayTradeTypeEnum type, PayFundStatusEnum status) {
        var trade = new PayTrade().setTradeNo("T1").setContainerId(1L).setTradeType(type.getCode())
                .setAmount(100L).setStatus(status.getCode());
        trade.setId(2L);
        return trade;
    }

    @Test
    void normalResponseUsesSuccessAlreadyCommittedByCallback() {
        var assist = new NormalPayAssistService(null, null, normal, trades, null, null, null, null, null);
        var service = new NormalPayService(assist, null, handler, null, null, null, null, null, null, null, normal, null);
        var order = new NormalPayOrder().setOrderNo("ORD1").setStatus(NormalPayOrderStatusEnum.PAID.getCode());
        when(normal.findById(1L)).thenReturn(Optional.of(order));
        when(trades.findById(2L)).thenReturn(Optional.of(trade(PayTradeTypeEnum.NORMAL, PayFundStatusEnum.SUCCESS)));
        var response = service.paySuccess(trade(PayTradeTypeEnum.NORMAL, PayFundStatusEnum.PROCESSING),
                new PayTradeResultBo().setComplete(false)).getResult();
        assertEquals("success", response.getStatus());
        assertEquals("success", response.getFundStatus());
        verify(normal, never()).updateById(any());
        verifyNoInteractions(notices);
    }

    @Test
    void gatewayResponseCannotClaimSuccessWhenTimeoutWon() {
        var service = new GatewayPayHandleService(null, gateway, trades, null, null, null, handler,
                null, null, null, null, null, null, null, mock(GatewayRoutePinStore.class), null);
        var order = new GatewayPayOrder().setOrderNo("ORD1").setStatus(GatewayOrderStatusEnum.EXPIRED.getCode());
        order.setId(1L);
        when(gateway.findById(1L)).thenReturn(Optional.of(order));
        when(trades.findById(2L)).thenReturn(Optional.of(trade(PayTradeTypeEnum.GATEWAY, PayFundStatusEnum.CLOSE)));
        var response = service.paySuccess(order, trade(PayTradeTypeEnum.GATEWAY, PayFundStatusEnum.PROCESSING),
                new PayTradeResultBo().setComplete(true));
        assertEquals("timeout", response.getStatus());
        assertEquals("close", response.getFundStatus());
        verify(gateway, never()).updateById(any());
        verifyNoInteractions(notices);
    }

    @Test
    void missingTradeAfterConflictCannotReturnLocalSnapshot() {
        var trade = trade(PayTradeTypeEnum.NORMAL, PayFundStatusEnum.PROCESSING);
        assertThrows(BizInfoException.class, () -> handler.payAfterHandel(trade, new PayTradeResultBo()));
        verify(trades).findById(2L);
    }

    @Test
    void containerUpdateConflictStopsPaymentSideEffects() {
        var trade = trade(PayTradeTypeEnum.GATEWAY, PayFundStatusEnum.PROCESSING);
        var order = new GatewayPayOrder();
        when(trades.casUpdateStatus(any(), any())).thenReturn(true);
        when(gateway.findById(1L)).thenReturn(Optional.of(order));
        assertThrows(BizInfoException.class, () -> handler.payAfterHandel(trade, new PayTradeResultBo()));
        verifyNoInteractions(notices);
    }

    @Test
    void immediateAlipayPaymentWithIncorrectTotalRemainsProcessing() {
        var trade = trade(PayTradeTypeEnum.NORMAL, PayFundStatusEnum.PROCESSING).setChannel("alipay");
        var order = new NormalPayOrder();
        when(trades.casUpdateStatus(any(), any())).thenReturn(true);
        when(normal.findById(1L)).thenReturn(Optional.of(order));
        when(normal.updateById(order)).thenReturn(1);
        var result = new PayTradeResultBo().setComplete(true).setTotalAmount(80L).setOutOrderNo("A1");
        assertEquals(PayFundStatusEnum.PROCESSING.getCode(), handler.payAfterHandel(trade, result).getStatus());
        verifyNoInteractions(notices);
    }

    @ParameterizedTest
    @CsvSource({"80, W1", "100,", ", W1"})
    void immediateWechatPaymentWithoutValidEvidenceRemainsProcessing(Long total, String outOrderNo) {
        var trade = trade(PayTradeTypeEnum.NORMAL, PayFundStatusEnum.PROCESSING).setChannel("wechat");
        var order = new NormalPayOrder();
        when(trades.casUpdateStatus(any(), any())).thenReturn(true);
        when(normal.findById(1L)).thenReturn(Optional.of(order));
        when(normal.updateById(order)).thenReturn(1);
        var result = new PayTradeResultBo().setComplete(true).setTotalAmount(total).setOutOrderNo(outOrderNo);
        assertEquals(PayFundStatusEnum.PROCESSING.getCode(), handler.payAfterHandel(trade, result).getStatus());
        verifyNoInteractions(notices);
    }

    @ParameterizedTest
    @ValueSource(strings = {"alipay", "wechat"})
    void immediatePaymentWithDiscountUsesOriginalTotal(String channel) {
        var service = new PayUniHandleService(trades, normal, gateway,
                mock(PayPluginAssistService.class), notices, mock(PayRiskAssistService.class),
                mock(FundFlowService.class), mock(ApplicationEventPublisher.class), mock(ObjectProvider.class));
        var trade = trade(PayTradeTypeEnum.NORMAL, PayFundStatusEnum.PROCESSING).setChannel(channel);
        var order = new NormalPayOrder();
        when(trades.casUpdateStatus(any(), any())).thenReturn(true);
        when(normal.findById(1L)).thenReturn(Optional.of(order));
        when(normal.updateById(order)).thenReturn(1);
        var result = new PayTradeResultBo().setComplete(true).setTotalAmount(100L)
                .setBuyerPayAmount(80L).setOutOrderNo("A1");
        assertEquals(PayFundStatusEnum.SUCCESS.getCode(), service.payAfterHandel(trade, result).getStatus());
        assertEquals(NormalPayOrderStatusEnum.PAID.getCode(), order.getStatus());
    }

    @Test
    void missingOrUnreadableSubmissionReceiptLeavesResultUnknown() {
        assertThrows(ChannelResultUnknownException.class, () -> DaxResult.readChannelSubmission(() -> null));
        assertThrows(ChannelResultUnknownException.class,
                () -> DaxResult.readChannelSubmission(() -> new DaxResult<>(0, null, "OK")));
        var conversionFailure = new RestClientException("Error while extracting response");
        var error = assertThrows(ChannelResultUnknownException.class,
                () -> DaxResult.readChannelSubmission(() -> {
                    throw conversionFailure;
                }));
        assertSame(conversionFailure, error.getCause());
        var invalidBodyType = new HttpMessageConversionException("Invalid response body type definition");
        var invalidTypeError = assertThrows(ChannelResultUnknownException.class,
                () -> DaxResult.readChannelSubmission(() -> {
                    throw invalidBodyType;
                }));
        assertSame(invalidBodyType, invalidTypeError.getCause());
    }

    @Test
    void explicitRejectionAndUnsentRequestKeepTheirResult() {
        var rejection = new DaxResult<>(10007, "Rejected");
        assertSame(rejection, DaxResult.readChannelSubmission(() -> rejection));

        var unavailable = new ChannelUnavailableException("pay.error.channelUnavailable");
        assertSame(unavailable, assertThrows(ChannelUnavailableException.class,
                () -> DaxResult.readChannelSubmission(() -> {
                    throw unavailable;
                })));
        var unwritable = new HttpMessageNotWritableException("Cannot encode request");
        assertSame(unwritable, assertThrows(HttpMessageNotWritableException.class,
                () -> DaxResult.readChannelSubmission(() -> {
                    throw unwritable;
                })));
    }

    @Test
    void existingProcessingOrderCannotSubmitToChannelAgain() {
        var locks = mock(LockExecutor.class);
        when(locks.execute(eq(TradeLockKeys.trade(2L)), eq(TradeLockKeys.LONG_EXPIRE),
                eq(TradeLockKeys.LONG_WAIT), any(), any())).thenAnswer(invocation ->
                        invocation.<Supplier<?>>getArgument(3).get());
        var trade = trade(PayTradeTypeEnum.NORMAL, PayFundStatusEnum.PROCESSING);
        when(trades.findById(2L)).thenReturn(Optional.of(trade));
        var guard = new PayOrderGuard(normal, gateway, trades, locks, mock(DataSource.class));
        Function<PayTrade, String> channel = mock();
        assertThrows(ChannelResultUnknownException.class, () -> guard.submit(trade, false, channel));
        verifyNoInteractions(channel);
    }

    @Test
    void uncontestedPaymentDoesNotRequireExtraTradeLookup() {
        var trade = trade(PayTradeTypeEnum.NORMAL, PayFundStatusEnum.PROCESSING);
        when(trades.casUpdateStatus(any(), any())).thenReturn(true);
        var order = new NormalPayOrder();
        when(normal.findById(1L)).thenReturn(Optional.of(order));
        when(normal.updateById(order)).thenReturn(1);
        assertSame(trade, handler.payAfterHandel(trade, new PayTradeResultBo()));
        verify(trades, never()).findById(any());
    }
}
