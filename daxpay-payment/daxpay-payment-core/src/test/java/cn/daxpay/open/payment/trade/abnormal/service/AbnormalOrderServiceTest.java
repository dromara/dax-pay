package cn.daxpay.open.payment.trade.abnormal.service;

import cn.daxpay.open.payment.common.notify.NotifyMessageFacade;
import cn.daxpay.open.platform.notify.param.message.NotifyMessageSendParam;
import cn.daxpay.open.payment.trade.abnormal.dao.AbnormalOrderManager;
import cn.daxpay.open.payment.trade.abnormal.entity.AbnormalOrder;
import cn.daxpay.open.payment.trade.abnormal.enums.AbnormalHandleStatusEnum;
import cn.daxpay.open.payment.trade.abnormal.enums.AbnormalOrderTypeEnum;
import cn.daxpay.open.payment.trade.enums.PayFundStatusEnum;
import cn.daxpay.open.payment.trade.enums.PayTradeTypeEnum;
import cn.daxpay.open.payment.trade.order.dao.GatewayPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.NormalPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.entity.NormalPayOrder;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.runtime.bo.CallbackData;
import cn.daxpay.open.payment.trade.runtime.service.pay.common.PayUniHandleService;
import cn.daxpay.open.platform.core.enums.pay.notice.CallbackStatusEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.common.redis.lock.LockExecutor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/// # 异常订单服务单测
///
/// 覆盖新增证据类型与落库口径:
/// - 金额不一致(amount_mismatch): 记发现时原始资金态与通道金额, 不取 payFail 后的状态
/// - 成功后反向证据(success_conflict): 记通道证据状态, 只通知运营
/// - 幂等刷新: 已有待处理单只更新通道金额/状态
/// - 金额不一致的确认必须填写备注
/// - 确认成功守卫: success_conflict 被拒、处理中交易被拒、回调竞态已成功直接闭环
@ExtendWith(MockitoExtension.class)
class AbnormalOrderServiceTest {

    private static final String TRADE_NO = "T20261128002";
    private static final String MCH_NO = "M100";

    @Mock
    private AbnormalOrderManager abnormalOrderManager;

    @Mock
    private PayTradeManager payTradeManager;

    @Mock
    private NormalPayOrderManager normalPayOrderManager;

    @Mock
    private GatewayPayOrderManager gatewayPayOrderManager;

    @Mock
    private PayUniHandleService payUniHandleService;

    @Mock
    private LockExecutor lockExecutor;

    @Mock
    private NotifyMessageFacade notifyMessageFacade;

    @Mock
    private AbnormalOrderService self;

    private AbnormalOrderService service;

    @BeforeEach
    void setUp() {
        service = new AbnormalOrderService(abnormalOrderManager, payTradeManager, normalPayOrderManager,
                gatewayPayOrderManager, payUniHandleService, lockExecutor, notifyMessageFacade, self);
    }

    @Test
    @DisplayName("金额不一致落账: 类型/通道金额/发现时状态正确")
    void recordAmountMismatchShouldKeepObservedStatus() {
        PayTrade trade = this.trade(PayFundStatusEnum.FAIL);
        when(abnormalOrderManager.findPendingByTradeNo(TRADE_NO)).thenReturn(Optional.empty());
        when(normalPayOrderManager.findById(1L))
                .thenReturn(Optional.of(new NormalPayOrder().setBizOrderNo("B100")));

        CallbackData callbackData = new CallbackData()
                .setTradeNo(TRADE_NO)
                .setOutTradeNo("OUT1")
                .setAmount(9000L);

        when(abnormalOrderManager.save(any(AbnormalOrder.class))).thenAnswer(invocation -> {
            invocation.getArgument(0, AbnormalOrder.class).setId(101L);
            return 1;
        });
        service.recordAmountMismatchFromCallback(trade, callbackData, PayFundStatusEnum.PROCESSING.getCode());

        ArgumentCaptor<AbnormalOrder> captor = ArgumentCaptor.forClass(AbnormalOrder.class);
        verify(abnormalOrderManager).save(captor.capture());
        AbnormalOrder saved = captor.getValue();
        assertEquals(AbnormalOrderTypeEnum.AMOUNT_MISMATCH.getCode(), saved.getAbnormalType());
        assertEquals(PayFundStatusEnum.PROCESSING.getCode(), saved.getTradeStatus());
        assertEquals(PayFundStatusEnum.SUCCESS.getCode(), saved.getChannelStatus());
        assertEquals(9000L, saved.getChannelAmount());
        assertEquals(10000L, saved.getAmount());
        assertEquals(MCH_NO, saved.getMchNo());
        // 运营 + 商户各一条站内消息
        var params = ArgumentCaptor.forClass(NotifyMessageSendParam.class);
        verify(notifyMessageFacade, times(2)).notify(params.capture());
        params.getAllValues().forEach(param -> {
            assertEquals(TRADE_NO, param.getBizNo());
            assertEquals("abnormal:101", param.getDedupReference());
        });
    }

    @Test
    @DisplayName("成功后反向证据: 通道状态落 close, 只通知运营")
    void recordSuccessConflictShouldNotifyAdminOnly() {
        PayTrade trade = this.trade(PayFundStatusEnum.SUCCESS);
        when(abnormalOrderManager.findPendingByTradeNo(TRADE_NO)).thenReturn(Optional.empty());
        when(normalPayOrderManager.findById(1L))
                .thenReturn(Optional.of(new NormalPayOrder().setBizOrderNo("B100")));

        CallbackData callbackData = new CallbackData()
                .setTradeNo(TRADE_NO)
                .setOutTradeNo("OUT1")
                .setTradeStatus(CallbackStatusEnum.CLOSE.getCode());

        service.recordSuccessConflictFromCallback(trade, callbackData);

        ArgumentCaptor<AbnormalOrder> captor = ArgumentCaptor.forClass(AbnormalOrder.class);
        verify(abnormalOrderManager).save(captor.capture());
        AbnormalOrder saved = captor.getValue();
        assertEquals(AbnormalOrderTypeEnum.SUCCESS_CONFLICT.getCode(), saved.getAbnormalType());
        assertEquals(CallbackStatusEnum.CLOSE.getCode(), saved.getChannelStatus());
        assertEquals(PayFundStatusEnum.SUCCESS.getCode(), saved.getTradeStatus());
        // 成功后反向证据不通知商户
        verify(notifyMessageFacade, times(1)).notify(any());
    }

    @Test
    @DisplayName("已有待处理异常单: 只刷新通道金额, 不重复落库")
    void recordShouldRefreshPendingOrder() {
        PayTrade trade = this.trade(PayFundStatusEnum.FAIL);
        AbnormalOrder pending = new AbnormalOrder()
                .setHandleStatus(AbnormalHandleStatusEnum.PENDING.getCode())
                .setTradeNo(TRADE_NO)
                .setAbnormalType(AbnormalOrderTypeEnum.FAIL_PAID.getCode());
        when(abnormalOrderManager.findPendingByTradeNo(TRADE_NO)).thenReturn(Optional.of(pending));

        CallbackData callbackData = new CallbackData()
                .setTradeNo(TRADE_NO)
                .setOutTradeNo("OUT2")
                .setAmount(9000L);

        service.recordAmountMismatchFromCallback(trade, callbackData, PayFundStatusEnum.PROCESSING.getCode());

        verify(abnormalOrderManager).updateById(pending);
        verify(abnormalOrderManager, never()).save(any());
        assertEquals(9000L, pending.getChannelAmount());
        assertEquals("OUT2", pending.getOutOrderNo());
    }

    @Test
    @DisplayName("金额不一致的异常单确认时必须填写备注")
    void confirmAmountMismatchRequiresRemark() {
        AbnormalOrder abnormal = new AbnormalOrder()
                .setTradeNo(TRADE_NO)
                .setHandleStatus(AbnormalHandleStatusEnum.PENDING.getCode())
                .setAmount(10000L)
                .setChannelAmount(9000L);
        when(abnormalOrderManager.findById(1L)).thenReturn(Optional.of(abnormal));

        assertThrows(BizInfoException.class, () -> service.doConfirmSuccess(1L, null, "admin", null));
        verify(payUniHandleService, never()).confirmPaySuccess(any());
    }

    @Test
    @DisplayName("成功后反向证据(success_conflict)禁止确认成功")
    void confirmSuccessConflictShouldBeRejected() {
        AbnormalOrder abnormal = new AbnormalOrder()
                .setTradeNo(TRADE_NO)
                .setAbnormalType(AbnormalOrderTypeEnum.SUCCESS_CONFLICT.getCode())
                .setHandleStatus(AbnormalHandleStatusEnum.PENDING.getCode())
                .setAmount(10000L);
        when(abnormalOrderManager.findById(1L)).thenReturn(Optional.of(abnormal));

        assertThrows(BizInfoException.class, () -> service.doConfirmSuccess(1L, null, "admin", "已核实"));
        verify(payUniHandleService, never()).confirmPaySuccess(any());
        verify(abnormalOrderManager, never()).updateById(any(AbnormalOrder.class));
    }

    @Test
    @DisplayName("确认成功仅放行 FAIL/CLOSE/CANCEL: 处理中交易显式报错, 不置已确认")
    void confirmNonTerminalTradeStatusShouldThrow() {
        AbnormalOrder abnormal = new AbnormalOrder()
                .setTradeNo(TRADE_NO)
                .setAbnormalType(AbnormalOrderTypeEnum.FAIL_PAID.getCode())
                .setHandleStatus(AbnormalHandleStatusEnum.PENDING.getCode())
                .setAmount(10000L);
        when(abnormalOrderManager.findById(1L)).thenReturn(Optional.of(abnormal));
        when(payTradeManager.findByTradeNoNotTenant(TRADE_NO))
                .thenReturn(Optional.of(this.trade(PayFundStatusEnum.PROCESSING)));

        assertThrows(BizInfoException.class, () -> service.doConfirmSuccess(1L, null, "admin", null));
        verify(payUniHandleService, never()).confirmPaySuccess(any());
        verify(abnormalOrderManager, never()).updateById(any(AbnormalOrder.class));
    }

    @Test
    @DisplayName("回调竞态已翻成功: 保留直接闭环异常单, 不重复翻转交易")
    void confirmTradeAlreadySuccessShouldCloseAbnormalOnly() {
        AbnormalOrder abnormal = new AbnormalOrder()
                .setTradeNo(TRADE_NO)
                .setAbnormalType(AbnormalOrderTypeEnum.FAIL_PAID.getCode())
                .setHandleStatus(AbnormalHandleStatusEnum.PENDING.getCode())
                .setAmount(10000L);
        when(abnormalOrderManager.findById(1L)).thenReturn(Optional.of(abnormal));
        when(payTradeManager.findByTradeNoNotTenant(TRADE_NO))
                .thenReturn(Optional.of(this.trade(PayFundStatusEnum.SUCCESS)));

        when(abnormalOrderManager.updateById(abnormal)).thenReturn(1);

        service.doConfirmSuccess(1L, null, "admin", null);

        verify(payUniHandleService, never()).confirmPaySuccess(any());
        verify(abnormalOrderManager).updateById(abnormal);
        assertEquals(AbnormalHandleStatusEnum.CONFIRMED.getCode(), abnormal.getHandleStatus());
    }

    @Test
    @DisplayName("FAIL 终态可正常确认成功")
    void confirmFailTradeShouldSucceed() {
        AbnormalOrder abnormal = new AbnormalOrder()
                .setTradeNo(TRADE_NO)
                .setAbnormalType(AbnormalOrderTypeEnum.FAIL_PAID.getCode())
                .setHandleStatus(AbnormalHandleStatusEnum.PENDING.getCode())
                .setAmount(10000L);
        PayTrade trade = this.trade(PayFundStatusEnum.FAIL);
        when(abnormalOrderManager.findById(1L)).thenReturn(Optional.of(abnormal));
        when(payTradeManager.findByTradeNoNotTenant(TRADE_NO)).thenReturn(Optional.of(trade));

        when(abnormalOrderManager.updateById(abnormal)).thenReturn(1);

        service.doConfirmSuccess(1L, null, "admin", null);

        verify(payUniHandleService).confirmPaySuccess(trade);
        verify(abnormalOrderManager).updateById(abnormal);
        assertEquals(AbnormalHandleStatusEnum.CONFIRMED.getCode(), abnormal.getHandleStatus());
    }

    @Test
    void lostAbnormalUpdateDoesNotApplyPayment() {
        var abnormal = new AbnormalOrder().setTradeNo(TRADE_NO)
                .setAbnormalType(AbnormalOrderTypeEnum.FAIL_PAID.getCode())
                .setHandleStatus(AbnormalHandleStatusEnum.PENDING.getCode());
        var trade = this.trade(PayFundStatusEnum.FAIL);
        when(abnormalOrderManager.findById(1L)).thenReturn(Optional.of(abnormal));
        when(payTradeManager.findByTradeNoNotTenant(TRADE_NO)).thenReturn(Optional.of(trade));

        assertThrows(BizInfoException.class, () -> service.doConfirmSuccess(1L, null, "admin", null));

        verify(abnormalOrderManager).updateById(abnormal);
        verify(payUniHandleService, never()).confirmPaySuccess(any());
    }

    @Test
    void confirmUsesChannelOrderFromSuccessEvidence() {
        var abnormal = new AbnormalOrder().setTradeNo(TRADE_NO)
                .setAbnormalType(AbnormalOrderTypeEnum.FAIL_PAID.getCode())
                .setHandleStatus(AbnormalHandleStatusEnum.PENDING.getCode())
                .setChannelStatus(PayFundStatusEnum.SUCCESS.getCode()).setOutOrderNo("OUT1");
        var trade = this.trade(PayFundStatusEnum.FAIL);
        when(abnormalOrderManager.findById(1L)).thenReturn(Optional.of(abnormal));
        when(payTradeManager.findByTradeNoNotTenant(TRADE_NO)).thenReturn(Optional.of(trade));
        when(abnormalOrderManager.updateById(abnormal)).thenReturn(1);

        service.doConfirmSuccess(1L, null, "admin", null);

        assertEquals("OUT1", trade.getOutOrderNo());
        verify(payUniHandleService).confirmPaySuccess(trade);
    }

    @Test
    void conflictingChannelOrderPreventsConfirmation() {
        var abnormal = new AbnormalOrder().setTradeNo(TRADE_NO)
                .setAbnormalType(AbnormalOrderTypeEnum.FAIL_PAID.getCode())
                .setHandleStatus(AbnormalHandleStatusEnum.PENDING.getCode())
                .setChannelStatus(PayFundStatusEnum.SUCCESS.getCode()).setOutOrderNo("OUT1");
        var trade = this.trade(PayFundStatusEnum.FAIL).setOutOrderNo("OUT2");
        when(abnormalOrderManager.findById(1L)).thenReturn(Optional.of(abnormal));
        when(payTradeManager.findByTradeNoNotTenant(TRADE_NO)).thenReturn(Optional.of(trade));

        assertThrows(BizInfoException.class, () -> service.doConfirmSuccess(1L, null, "admin", null));

        verify(abnormalOrderManager, never()).updateById(any(AbnormalOrder.class));
        verify(payUniHandleService, never()).confirmPaySuccess(any());
    }

    private PayTrade trade(PayFundStatusEnum status) {
        PayTrade trade = new PayTrade()
                .setTradeNo(TRADE_NO)
                .setAppId("A100")
                .setTradeType(PayTradeTypeEnum.NORMAL.getCode())
                .setContainerId(1L)
                .setAmount(10000L)
                .setCurrency("CNY")
                .setStatus(status.getCode());
        // setMchNo 在父类上, 链式返回父类型, 单独赋值
        trade.setMchNo(MCH_NO);
        return trade;
    }
}
