package cn.daxpay.open.payment.trade.runtime.service.pay.common;

import cn.daxpay.open.payment.strategy.device.PaySuccessDeviceHook;
import cn.daxpay.open.payment.trade.enums.PayFundStatusEnum;
import cn.daxpay.open.payment.trade.enums.PayTradeTypeEnum;
import cn.daxpay.open.payment.trade.flow.service.FundFlowService;
import cn.daxpay.open.payment.trade.notice.service.TradeNoticeBridge;
import cn.daxpay.open.payment.trade.order.dao.GatewayPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.NormalPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.runtime.service.plugin.PayPluginAssistService;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.ApplicationEventPublisher;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/// # 交易统一处理服务单测
///
/// 覆盖人工确认成功的 CAS 守卫: 状态已被其他线程改变时必须抛业务异常, 禁止静默返回,
/// 避免异常订单调用方继续把异常单置为已确认。
@ExtendWith(MockitoExtension.class)
class PayUniHandleServiceTest {

    private static final String TRADE_NO = "T20261205001";

    @Mock
    private PayTradeManager payTradeManager;

    @Mock
    private NormalPayOrderManager payNormalOrderManager;

    @Mock
    private GatewayPayOrderManager gatewayPayOrderManager;

    @Mock
    private PayPluginAssistService payPluginAssistService;

    @Mock
    private TradeNoticeBridge tradeNoticeBridge;

    @Mock
    private PayRiskAssistService payRiskAssistService;

    @Mock
    private FundFlowService fundFlowService;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @Mock
    private ObjectProvider<PaySuccessDeviceHook> paySuccessDeviceHookProvider;

    private PayUniHandleService service;

    @BeforeEach
    void setUp() {
        service = new PayUniHandleService(payTradeManager, payNormalOrderManager, gatewayPayOrderManager,
                payPluginAssistService, tradeNoticeBridge, payRiskAssistService, fundFlowService,
                eventPublisher, paySuccessDeviceHookProvider);
    }

    @Test
    @DisplayName("人工确认成功 CAS 失败: 抛业务异常, 不静默返回")
    void confirmPaySuccessCasFailedShouldThrow() {
        PayTrade trade = new PayTrade()
                .setTradeNo(TRADE_NO)
                .setTradeType(PayTradeTypeEnum.NORMAL.getCode())
                .setContainerId(1L)
                .setAmount(10000L)
                .setStatus(PayFundStatusEnum.FAIL.getCode());
        trade.setId(1L);
        when(payNormalOrderManager.findById(1L)).thenReturn(Optional.empty());
        when(payTradeManager.casUpdateStatus(any(PayTrade.class), any())).thenReturn(false);

        assertThrows(BizInfoException.class, () -> service.confirmPaySuccess(trade));
        verify(payTradeManager).casUpdateStatus(any(PayTrade.class), any());
        verify(tradeNoticeBridge, never()).dispatchPay(any(), any());
    }
}
