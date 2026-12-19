package cn.daxpay.open.payment.trade.alloc.runtime.service;

import cn.daxpay.open.payment.common.context.MerchantContextLoader;
import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.merchant.dao.channel.ChannelMerchantManager;
import cn.daxpay.open.payment.merchant.entity.channel.ChannelMerchant;
import cn.daxpay.open.payment.strategy.alloc.AbsAllocStrategy;
import cn.daxpay.open.payment.strategy.alloc.AllocStrategyFactory;
import cn.daxpay.open.payment.trade.alloc.dao.AllocOrderManager;
import cn.daxpay.open.payment.trade.alloc.entity.AllocOrder;
import cn.daxpay.open.payment.trade.alloc.enums.AllocCapabilityEnum;
import cn.daxpay.open.payment.trade.alloc.group.dao.AllocGroupManager;
import cn.daxpay.open.payment.trade.alloc.group.dao.AllocGroupMemberManager;
import cn.daxpay.open.payment.trade.alloc.group.entity.AllocGroup;
import cn.daxpay.open.payment.trade.alloc.group.entity.AllocGroupMember;
import cn.daxpay.open.payment.trade.alloc.group.facade.AllocReceiverArchiveService;
import cn.daxpay.open.payment.trade.alloc.group.facade.AllocReceiverArchiveView;
import cn.daxpay.open.payment.trade.alloc.group.service.AllocGroupService;
import cn.daxpay.open.payment.trade.alloc.param.AllocParam;
import cn.daxpay.open.payment.trade.order.dao.NormalPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.dao.RefundOrderManager;
import cn.daxpay.open.payment.trade.order.entity.NormalPayOrder;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/// # 分账预览与建单复核
class AllocPreviewServiceTest {

    private final AllocAssistService assist = mock(AllocAssistService.class);
    private final AllocCapabilityService capability = mock(AllocCapabilityService.class);
    private final AllocReceiverArchiveService archives = mock(AllocReceiverArchiveService.class);
    private final AllocGroupManager groups = mock(AllocGroupManager.class);
    private final AllocGroupMemberManager members = mock(AllocGroupMemberManager.class);
    private final ChannelMerchantManager merchants = mock(ChannelMerchantManager.class);
    private final AllocOrderManager allocations = mock(AllocOrderManager.class);
    private final RefundOrderManager refunds = mock(RefundOrderManager.class);
    private final PayTradeManager trades = mock(PayTradeManager.class);
    private final NormalPayOrderManager orders = mock(NormalPayOrderManager.class);
    private final PaymentContext context = mock(PaymentContext.class);
    private final AbsAllocStrategy strategy = mock(AbsAllocStrategy.class);
    private final AllocGroupService groupService = new AllocGroupService(groups, members, merchants, capability,
            archives, null);
    private final AllocStartService service = new AllocStartService(assist, capability, groupService, allocations,
            refunds, archives, trades, orders, null, mock(MerchantContextLoader.class), context, null, null, null);
    private final PayTrade trade = new PayTrade().setTradeNo("T").setStatus("success").setAllocStatus("none")
            .setChannel("mock").setChannelMchNo("C").setContainerId(1L).setAmount(10000L).setRefundableBalance(9000L);
    private final NormalPayOrder order = new NormalPayOrder().setProduct("mock_pay").setAllocation(true)
            .setChannelAppId("APP");
    private final AllocParam.AllocReceiverParam receiver = new AllocParam.AllocReceiverParam()
            .setReceiverType("MERCHANT_ID").setReceiverAccount("account1234").setReceiverName("张三").setAmount(2000L);
    private final AllocParam param = new AllocParam().setMchNo("M").setTradeNo("T").setBizAllocNo("B")
            .setTitle("分账").setReceivers(List.of(receiver));

    @BeforeEach
    void setUp() {
        trade.setMchNo("M");
        order.setMchNo("M");
        when(context.getMchNo()).thenReturn("M");
        when(trades.findByTradeNoAndMch("T", "M")).thenReturn(Optional.of(trade));
        when(orders.findById(1L)).thenReturn(Optional.of(order));
        when(capability.supports(ProductEnum.MOCK_PAY)).thenReturn(true);
        when(strategy.getMaxReceiversPerRequest()).thenReturn(50);
    }

    private MockedStatic<AllocStrategyFactory> mockStrategy() {
        var factory = mockStatic(AllocStrategyFactory.class);
        factory.when(() -> AllocStrategyFactory.create("mock")).thenReturn(strategy);
        return factory;
    }

    @Test
    void previewOnlySplitsPendingRefundOnceAndPreservesMultiMode() {
        trade.setAllocStatus("allocated").setAllocatedAmount(100L);
        param.setFinishMode("manual");
        when(capability.supports("mock", AllocCapabilityEnum.MULTI)).thenReturn(true);
        when(allocations.sumProcessingAmountByTradeNo("T")).thenReturn(50L);
        when(refunds.sumProcessingAmount("T", "M")).thenReturn(300L);
        try (var ignored = mockStrategy()) {
            var preview = service.preview(param);
            assertEquals(700, preview.getRefundedAmount());
            assertEquals(300, preview.getPendingRefundAmount());
            assertEquals(100, preview.getAllocatedAmount());
            assertEquals(50, preview.getPendingAllocAmount());
            assertEquals(8850, preview.getAvailableAmount());
            assertEquals(6850, preview.getRetainedAmount());
            assertEquals("manual", preview.getFinishMode());
            assertEquals("****1234", preview.getItems().getFirst().receiverAccount());
            assertEquals("张*", preview.getItems().getFirst().receiverName());
            verify(strategy).doValidateParam(any());
            verify(strategy, never()).doAlloc(any());
            verify(assist, never()).createOrder(any(), any());
        }
    }

    @Test
    void confirmationRejectsRefundOrUnboundArchiveBeforeWriting() {
        receiver.setReceiverRefId(5L);
        var archive = new AllocReceiverArchiveView().setId(5L).setStatus("bound").setReceiverType("MERCHANT_ID")
                .setReceiverAccount("account1234").setReceiverName("张三");
        when(archives.listByChannelMchNo("C", ProductEnum.MOCK_PAY)).thenReturn(List.of(archive));
        try (var ignored = mockStrategy()) {
            param.setPreviewVersion(service.preview(param).getPreviewVersion());
            trade.setRefundableBalance(8900L);
            assertStale();
            trade.setRefundableBalance(9000L);
            archive.setStatus("unbound");
            assertStale();
            archive.setStatus("bound");
            receiver.setReceiverAccount("different1234");
            assertStale();
            receiver.setReceiverAccount("account1234");
            var created = service.createOrder(param);
            assertEquals(2000L, created.getAllocOrder().getAmount());
            assertNotNull(created.getAllocOrder().getAllocNo());
            verify(assist).createOrder(created.getAllocOrder(), created.getDetails());
        }
    }

    @Test
    void groupPreservesRemainderAndRechecksChangesInParticipants() {
        trade.setRefundableBalance(101L);
        param.setReceivers(null).setGroupNo("G");
        var group = new AllocGroup().setGroupNo("G");
        group.setId(10L);
        group.setMchNo("M");
        when(groups.findByGroupNoAndChannelMchNo("G", "C")).thenReturn(Optional.of(group));
        when(merchants.findByChannelMchNo("C")).thenReturn(Optional.of(new ChannelMerchant().setProduct("mock_pay")));
        when(members.findAllByGroupId(10L)).thenReturn(List.of(
                member(1L, 5000), member(2L, 4900), member(3L, 1), member(4L, 0), member(5L, 30),
                member(6L, 30).setReceiverType("PERSONAL_OPENID").setChannelAppId("OTHER")));
        var second = bound(2L);
        when(archives.listByChannelMchNo("C", ProductEnum.MOCK_PAY)).thenReturn(
                List.of(bound(1L), second, bound(3L), bound(4L), bound(6L)));
        try (var ignored = mockStrategy()) {
            var preview = service.preview(param);
            assertEquals("auto", preview.getFinishMode());
            assertEquals(99L, preview.getAmount());
            assertEquals(2L, preview.getRetainedAmount());
            assertEquals(List.of(50L, 49L), preview.getItems().stream().map(item -> item.amount()).toList());
            assertEquals(List.of("rounded_zero", "zero_ratio", "not_bound", "app_mismatch"),
                    preview.getSkipped().stream().map(item -> item.reason()).toList());
            param.setPreviewVersion(preview.getPreviewVersion());
            second.setStatus("unbound");
            assertStale();
        }
    }

    @Test
    void rejectsHistoricalTerminalProcessingDuplicateAndOtherMerchant() {
        for (var state : List.of("done", "finished", "processing")) {
            trade.setAllocStatus(state);
            assertThrows(BizInfoException.class, () -> service.preview(param));
        }
        trade.setAllocStatus("none");
        order.setMchNo("OTHER");
        assertEquals("pay.error.orderNotBelong",
                assertThrows(BizInfoException.class, () -> service.preview(param)).getMessageKey());
        when(assist.findByBizAllocNo("B", "M")).thenReturn(Optional.of(new AllocOrder()));
        assertEquals("pay.error.alloc.noDuplicate",
                assertThrows(BizInfoException.class, () -> service.startHandle(param)).getMessageKey());
        assertEquals("pay.error.alloc.noDuplicate",
                assertThrows(BizInfoException.class, () -> service.preview(param)).getMessageKey());
        verifyNoInteractions(refunds, strategy);
        verify(assist, never()).createOrder(any(), any());
    }

    @Test
    void legacyCallerCanStillCreateWithoutPreview() {
        trade.setRefundableBalance(null);
        try (var ignored = mockStrategy()) {
            assertEquals("auto", service.createOrder(param).getAllocOrder().getFinishMode());
            verify(assist).createOrder(any(), any());
            verifyNoInteractions(refunds, archives);
        }
    }

    private void assertStale() {
        assertEquals("pay.alloc.previewChanged",
                assertThrows(BizInfoException.class, () -> service.createOrder(param)).getMessageKey());
        verify(assist, never()).createOrder(any(), any());
    }

    private AllocGroupMember member(long id, int ratio) {
        return new AllocGroupMember().setReceiverRefId(id).setReceiverType("MERCHANT_ID")
                .setReceiverAccount("account" + id).setRatio(ratio);
    }

    private AllocReceiverArchiveView bound(long id) {
        return new AllocReceiverArchiveView().setId(id).setStatus("bound");
    }
}
