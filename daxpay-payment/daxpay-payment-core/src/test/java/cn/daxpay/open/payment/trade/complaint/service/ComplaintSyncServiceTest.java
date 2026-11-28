package cn.daxpay.open.payment.trade.complaint.service;

import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.merchant.dao.channel.ChannelMerchantManager;
import cn.daxpay.open.payment.merchant.entity.channel.ChannelMerchant;
import cn.daxpay.open.payment.strategy.complaint.AbsComplaintStrategy;
import cn.daxpay.open.payment.strategy.complaint.ComplaintStrategyFactory;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintPlatformEnum;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/// # 投诉同步编排服务单测
///
/// 覆盖 [ComplaintSyncService#syncAll] 的前置过滤与调用编排:
/// - 启用渠道商户为空: 不装载租户上下文、不触发同步;
/// - 产品未登记 / 通道无投诉策略 / 策略未声明投诉平台: 逐级跳过;
/// - 正常商户: 在 [PaymentContext#runAs] 内按 mchNo+channelMchNo+product+channel 同步近 7 天窗口;
/// - 单个商户异常: 被捕获隔离, 不阻断后续商户。
///
/// [ComplaintStrategyFactory] 为无状态静态工具(内部依赖 SpringUtil 构建索引),
/// 测试用 Mockito 静态 mock 直接给定通道策略, 不启动 Spring 容器。
@ExtendWith(MockitoExtension.class)
class ComplaintSyncServiceTest {

    private static final String MCH_NO = "M0001";

    private static final String CHANNEL_MCH_NO = "WECHAT001";

    @Mock
    private ChannelMerchantManager channelMerchantManager;

    @Mock
    private ComplaintService complaintService;

    @Mock
    private PaymentContext paymentContext;

    @Mock
    private AbsComplaintStrategy channelStrategy;

    private MockedStatic<ComplaintStrategyFactory> strategyFactoryMock;

    private ComplaintSyncService complaintSyncService;

    @BeforeEach
    void setUp() {
        strategyFactoryMock = mockStatic(ComplaintStrategyFactory.class);
        complaintSyncService = new ComplaintSyncService(channelMerchantManager, complaintService, paymentContext);
    }

    @AfterEach
    void tearDown() {
        strategyFactoryMock.close();
    }

    @Test
    @DisplayName("启用渠道商户为空: 直接返回, 不装载租户上下文也不触发同步")
    void syncAll_doesNothingWhenNoEnabledMerchants() {
        when(channelMerchantManager.findAllEnabledNotTenant()).thenReturn(List.of());

        complaintSyncService.syncAll();

        verify(paymentContext, never()).runAs(any(Supplier.class));
        verify(complaintService, never()).syncComplaints(any(), any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("产品未登记: 跳过该商户, 不探测策略也不装载上下文")
    void syncAll_skipsMerchantWithUnknownProduct() {
        when(channelMerchantManager.findAllEnabledNotTenant())
                .thenReturn(List.of(merchant(MCH_NO, "not_registered_product", "UNKNOWN001")));

        complaintSyncService.syncAll();

        verify(paymentContext, never()).runAs(any(Supplier.class));
        verify(complaintService, never()).syncComplaints(any(), any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("通道无投诉策略: 跳过该商户")
    void syncAll_skipsMerchantWhenChannelHasNoStrategy() {
        String channel = ProductEnum.ALIPAY.getChannel();
        when(channelMerchantManager.findAllEnabledNotTenant())
                .thenReturn(List.of(merchant(MCH_NO, ProductEnum.ALIPAY.getCode(), "ALIPAY001")));
        strategyFactoryMock.when(() -> ComplaintStrategyFactory.findOptionally(channel))
                .thenReturn(Optional.empty());

        complaintSyncService.syncAll();

        verify(paymentContext, never()).runAs(any(Supplier.class));
        verify(complaintService, never()).syncComplaints(any(), any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("策略未声明投诉平台: 跳过该商户")
    void syncAll_skipsChannelWithoutComplaintPlatforms() {
        String channel = ProductEnum.UNION_PAY.getChannel();
        when(channelStrategy.getPlatforms()).thenReturn(Set.of());
        when(channelMerchantManager.findAllEnabledNotTenant())
                .thenReturn(List.of(merchant(MCH_NO, ProductEnum.UNION_PAY.getCode(), "UNION001")));
        strategyFactoryMock.when(() -> ComplaintStrategyFactory.findOptionally(channel))
                .thenReturn(Optional.of(channelStrategy));

        complaintSyncService.syncAll();

        verify(paymentContext, never()).runAs(any(Supplier.class));
        verify(complaintService, never()).syncComplaints(any(), any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("正常商户: 租户上下文内按近 7 天窗口同步")
    void syncAll_syncsSevenDayWindowWithinTenantContext() {
        String channel = ProductEnum.WECHAT_PAY.getChannel();
        String product = ProductEnum.WECHAT_PAY.getCode();
        when(channelStrategy.getPlatforms()).thenReturn(Set.of(ComplaintPlatformEnum.WECHAT));
        when(channelMerchantManager.findAllEnabledNotTenant())
                .thenReturn(List.of(merchant(MCH_NO, product, CHANNEL_MCH_NO)));
        strategyFactoryMock.when(() -> ComplaintStrategyFactory.findOptionally(channel))
                .thenReturn(Optional.of(channelStrategy));
        mockRunAsExecutesSupplier();
        when(complaintService.syncComplaints(any(), any(), any(), any(), any(), any())).thenReturn(2);

        complaintSyncService.syncAll();

        ArgumentCaptor<String> mchNoCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> channelMchNoCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> productCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> channelCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<OffsetDateTime> startCaptor = ArgumentCaptor.forClass(OffsetDateTime.class);
        ArgumentCaptor<OffsetDateTime> endCaptor = ArgumentCaptor.forClass(OffsetDateTime.class);
        verify(complaintService).syncComplaints(mchNoCaptor.capture(), channelMchNoCaptor.capture(),
                productCaptor.capture(), channelCaptor.capture(), startCaptor.capture(), endCaptor.capture());

        assertEquals(MCH_NO, mchNoCaptor.getValue(), "同步须使用渠道商户所属商户号");
        assertEquals(CHANNEL_MCH_NO, channelMchNoCaptor.getValue(), "同步须使用通道商户号");
        assertEquals(product, productCaptor.getValue(), "同步须透传产品编码");
        assertEquals(channel, channelCaptor.getValue(), "同步须透传产品映射的通道编码");

        OffsetDateTime start = startCaptor.getValue();
        OffsetDateTime end = endCaptor.getValue();
        assertEquals(Duration.ofDays(7), Duration.between(start, end), "同步窗口必须恰好 7 天");
        assertTrue(Duration.between(end, OffsetDateTime.now()).abs().toSeconds() < 60,
                "同步窗口终点应贴近当前时间");

        verify(paymentContext).runAs(any(Supplier.class));
        verify(paymentContext).setMchNo(MCH_NO);
    }

    @Test
    @DisplayName("单商户同步异常: 被捕获隔离, 后续商户继续同步")
    void syncAll_continuesWhenSingleMerchantFails() {
        String channel = ProductEnum.WECHAT_PAY.getChannel();
        String product = ProductEnum.WECHAT_PAY.getCode();
        when(channelStrategy.getPlatforms()).thenReturn(Set.of(ComplaintPlatformEnum.WECHAT));
        when(channelMerchantManager.findAllEnabledNotTenant()).thenReturn(List.of(
                merchant(MCH_NO, product, CHANNEL_MCH_NO),
                merchant("M0002", product, "WECHAT002")));
        strategyFactoryMock.when(() -> ComplaintStrategyFactory.findOptionally(channel))
                .thenReturn(Optional.of(channelStrategy));
        mockRunAsExecutesSupplier();
        when(complaintService.syncComplaints(any(), any(), any(), any(), any(), any()))
                .thenAnswer(invocation -> {
                    if (CHANNEL_MCH_NO.equals(invocation.getArgument(1))) {
                        throw new IllegalStateException("模拟通道异常");
                    }
                    return 1;
                });

        complaintSyncService.syncAll();

        // 第一个商户抛异常后, 第二个商户仍应被调用
        verify(complaintService, times(2)).syncComplaints(any(), any(), any(), any(), any(), any());
        verify(complaintService).syncComplaints(eq("M0002"), eq("WECHAT002"), any(), any(), any(), any());
    }

    /// 让 mock 的 [PaymentContext#runAs] 直接执行传入的 Supplier, 模拟真实作用域执行
    @SuppressWarnings("unchecked")
    private void mockRunAsExecutesSupplier() {
        when(paymentContext.runAs(any(Supplier.class))).thenAnswer(invocation -> {
            Supplier<Integer> supplier = invocation.getArgument(0);
            return supplier.get();
        });
    }

    /// 构造启用渠道商户(通道编码由产品推导, 此处只关心商户号/产品/通道商户号)
    private ChannelMerchant merchant(String mchNo, String product, String channelMchNo) {
        ChannelMerchant merchant = new ChannelMerchant()
                .setProduct(product)
                .setChannelMchNo(channelMchNo);
        // 父类 setter 返回父类型, 单独赋值
        merchant.setMchNo(mchNo);
        return merchant;
    }
}
