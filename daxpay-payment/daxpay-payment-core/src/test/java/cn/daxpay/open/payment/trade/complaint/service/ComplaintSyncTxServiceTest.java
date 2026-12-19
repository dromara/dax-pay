package cn.daxpay.open.payment.trade.complaint.service;

import cn.daxpay.open.payment.strategy.complaint.AbsComplaintStrategy;
import cn.daxpay.open.payment.strategy.complaint.ComplaintStrategyFactory;
import cn.daxpay.open.payment.strategy.complaint.ComplaintTimeLimit;
import cn.daxpay.open.payment.trade.complaint.bo.ComplaintNegoSyncBo;
import cn.daxpay.open.payment.trade.complaint.bo.ComplaintSyncBo;
import cn.daxpay.open.payment.trade.complaint.dao.PayComplaintManager;
import cn.daxpay.open.payment.trade.complaint.dao.PayComplaintNegoManager;
import cn.daxpay.open.payment.trade.complaint.entity.PayComplaint;
import cn.daxpay.open.payment.trade.complaint.entity.PayComplaintNego;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintPlatformEnum;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintStatusEnum;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.platform.common.config.properties.PlatformConfigProperties;
import cn.daxpay.open.platform.core.exception.BizInfoException;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/// # 投诉落库事务服务单测
///
/// 覆盖落库时的时效推导与事件通知:
/// - 微信等不返回截止时间的通道按策略声明推导首响/完结截止, 平台配置可按通道覆盖;
/// - 通道已返回截止时间时不覆盖;
/// - 本地完结宽限期内同步到非终态不回退本地完结状态;
/// - 新投诉/用户追加留言/退款类投诉按近 24 小时窗口投递站内消息, 历史补拉不重复轰炸。
@ExtendWith(MockitoExtension.class)
class ComplaintSyncTxServiceTest {

    private static final String CHANNEL = "wechat";

    private static final String CHANNEL_MCH_NO = "WECHAT001";

    private static final String PRODUCT = "wechat_pay";

    private static final String MCH_NO = "M0001";

    private static final String CHANNEL_COMPLAINT_ID = "WX-C-1";

    @Mock
    private PayComplaintManager payComplaintManager;

    @Mock
    private PayComplaintNegoManager payComplaintNegoManager;

    @Mock
    private PayTradeManager payTradeManager;

    @Mock
    private PlatformConfigProperties platformConfigProperties;

    @Mock
    private ComplaintEventNotifier complaintEventNotifier;

    @Mock
    private AbsComplaintStrategy strategy;

    private MockedStatic<ComplaintStrategyFactory> strategyFactoryMock;

    private ComplaintSyncTxService service;

    @BeforeEach
    void setUp() {
        strategyFactoryMock = mockStatic(ComplaintStrategyFactory.class);
        service = new ComplaintSyncTxService(payComplaintManager, payComplaintNegoManager, payTradeManager,
                platformConfigProperties, complaintEventNotifier);
        lenient().when(platformConfigProperties.getComplaintFirstReplyHours()).thenReturn(new HashMap<>());
        lenient().when(platformConfigProperties.getComplaintFinishHours()).thenReturn(new HashMap<>());
        lenient().when(platformConfigProperties.getComplaintFinishGrace()).thenReturn(Duration.ofMinutes(30));
    }

    @Test
    void refusesToOverwriteAnotherMerchantsAggregatedComplaint() {
        var existing = new PayComplaint().setChannel("huifu").setChannelMchNo("D1").setProduct("dougong_pay");
        existing.setMchNo("OTHER");
        when(payComplaintManager.findByChannelAndPlatformAndChannelComplaintId("huifu", "wechat", CHANNEL_COMPLAINT_ID))
                .thenReturn(Optional.of(existing));
        var row = bo("pending", OffsetDateTime.now());
        assertThrows(BizInfoException.class, () ->
                service.saveOrUpdateSync(MCH_NO, "huifu", "D1", "dougong_pay", row));
        verify(payComplaintManager, never()).saveOrUpdate(any());
    }

    @AfterEach
    void tearDown() {
        strategyFactoryMock.close();
    }

    @Test
    @DisplayName("时限推导: 微信按策略声明推导首响 24h/完结 72h")
    void deriveDeadlinesFromStrategyTimeLimit() {
        this.givenNoExistingComplaint();
        this.givenStrategyTimeLimit(ComplaintTimeLimit.of(24, 72));
        OffsetDateTime complaintTime = OffsetDateTime.now().minusHours(1);
        ComplaintSyncBo bo = this.bo(ComplaintStatusEnum.PENDING.getCode(), complaintTime);

        service.saveOrUpdateSync(MCH_NO, CHANNEL, CHANNEL_MCH_NO, PRODUCT, bo);

        PayComplaint saved = this.captureSaved();
        assertEquals(complaintTime.plusHours(24), saved.getFirstReplyDeadline(), "首响截止=投诉时间+24h");
        assertEquals(complaintTime.plusHours(72), saved.getDeadline(), "完结截止=投诉时间+72h");
        assertEquals(complaintTime, saved.getComplaintTime(), "投诉时间取通道返回值");
        assertEquals(Boolean.FALSE, saved.getFirstReplyOverdue(), "新投诉首响超时标记初始为 false");
        verify(complaintEventNotifier).created(saved);
    }

    @Test
    @DisplayName("时限推导: 平台配置可按通道覆盖首响/完结小时数")
    void deriveDeadlinesWithPlatformOverride() {
        this.givenNoExistingComplaint();
        this.givenStrategyTimeLimit(ComplaintTimeLimit.of(24, 72));
        when(platformConfigProperties.getComplaintFirstReplyHours()).thenReturn(Map.of(CHANNEL, 12));
        when(platformConfigProperties.getComplaintFinishHours()).thenReturn(Map.of(CHANNEL, 48));
        OffsetDateTime complaintTime = OffsetDateTime.now().minusHours(1);

        service.saveOrUpdateSync(MCH_NO, CHANNEL, CHANNEL_MCH_NO, PRODUCT,
                this.bo(ComplaintStatusEnum.PENDING.getCode(), complaintTime));

        PayComplaint saved = this.captureSaved();
        assertEquals(complaintTime.plusHours(12), saved.getFirstReplyDeadline(), "平台覆盖首响时限");
        assertEquals(complaintTime.plusHours(48), saved.getDeadline(), "平台覆盖完结时限");
    }

    @Test
    @DisplayName("时限推导: 通道已返回完结截止时不覆盖")
    void keepChannelDeadlineWhenPresent() {
        this.givenNoExistingComplaint();
        this.givenStrategyTimeLimit(ComplaintTimeLimit.of(24, 72));
        OffsetDateTime complaintTime = OffsetDateTime.now().minusHours(1);
        OffsetDateTime channelDeadline = complaintTime.plusHours(100);
        ComplaintSyncBo bo = this.bo(ComplaintStatusEnum.PENDING.getCode(), complaintTime);
        bo.setDeadline(channelDeadline);

        service.saveOrUpdateSync(MCH_NO, CHANNEL, CHANNEL_MCH_NO, PRODUCT, bo);

        PayComplaint saved = this.captureSaved();
        assertEquals(channelDeadline, saved.getDeadline(), "通道返回的截止时间优先");
        assertEquals(complaintTime.plusHours(24), saved.getFirstReplyDeadline(), "首响截止仍按策略推导");
    }

    @Test
    @DisplayName("完结宽限期: 本地已完结后同步到非终态不回退状态")
    void keepLocalFinishedStatusWithinGrace() {
        PayComplaint existing = new PayComplaint()
                .setComplaintNo("CN-1")
                .setChannel(CHANNEL)
                .setPlatform(ComplaintPlatformEnum.WECHAT.getCode())
                .setStatus(ComplaintStatusEnum.FINISHED.getCode())
                .setFinishTime(OffsetDateTime.now().minusMinutes(10))
                .setReplyCount(1)
                .setFirstReplyOverdue(false);
        existing.setId(1L);
        existing.setMchNo(MCH_NO);
        when(payComplaintManager.findByChannelAndPlatformAndChannelComplaintId(CHANNEL,
                ComplaintPlatformEnum.WECHAT.getCode(), CHANNEL_COMPLAINT_ID))
                .thenReturn(Optional.of(existing));
        this.givenStrategyTimeLimit(ComplaintTimeLimit.of(24, 72));

        service.saveOrUpdateSync(MCH_NO, CHANNEL, CHANNEL_MCH_NO, PRODUCT,
                this.bo(ComplaintStatusEnum.PROCESSING.getCode(), OffsetDateTime.now().minusDays(1)));

        PayComplaint saved = this.captureSaved();
        assertEquals(ComplaintStatusEnum.FINISHED.getCode(), saved.getStatus(),
                "宽限期内不回退本地完结状态");
        verify(complaintEventNotifier, never()).created(any());
        verify(complaintEventNotifier, never()).messageAdded(any(), any());
    }

    @Test
    @DisplayName("事件通知: 超 24 小时的历史投诉补拉不投递站内消息")
    void skipNotificationForOldComplaint() {
        this.givenNoExistingComplaint();
        this.givenStrategyTimeLimit(ComplaintTimeLimit.of(24, 72));

        service.saveOrUpdateSync(MCH_NO, CHANNEL, CHANNEL_MCH_NO, PRODUCT,
                this.bo(ComplaintStatusEnum.PENDING.getCode(), OffsetDateTime.now().minusDays(10)));

        assertNotNull(this.captureSaved(), "历史投诉仍正常落库");
        verify(complaintEventNotifier, never()).created(any());
    }

    @Test
    @DisplayName("事件通知: 退款类新投诉同时投递退款申请事件")
    void notifyRefundRequestedForRefundComplaint() {
        this.givenNoExistingComplaint();
        this.givenStrategyTimeLimit(ComplaintTimeLimit.of(24, 72));
        ComplaintSyncBo bo = this.bo(ComplaintStatusEnum.PENDING.getCode(), OffsetDateTime.now().minusMinutes(5));
        bo.setComplaintType("退款纠纷");

        service.saveOrUpdateSync(MCH_NO, CHANNEL, CHANNEL_MCH_NO, PRODUCT, bo);

        PayComplaint saved = this.captureSaved();
        verify(complaintEventNotifier).created(saved);
        verify(complaintEventNotifier).refundRequested(saved);
    }

    @Test
    @DisplayName("事件通知: 用户追加留言投递留言事件")
    void notifyMessageAddedForNewUserNego() {
        PayComplaint existing = new PayComplaint()
                .setComplaintNo("CN-2")
                .setChannel(CHANNEL)
                .setPlatform(ComplaintPlatformEnum.WECHAT.getCode())
                .setStatus(ComplaintStatusEnum.PROCESSING.getCode())
                .setReplyCount(1)
                .setFirstReplyTime(OffsetDateTime.now().minusHours(2))
                .setFirstReplyOverdue(false);
        existing.setId(2L);
        existing.setMchNo(MCH_NO);
        when(payComplaintManager.findByChannelAndPlatformAndChannelComplaintId(CHANNEL,
                ComplaintPlatformEnum.WECHAT.getCode(), CHANNEL_COMPLAINT_ID))
                .thenReturn(Optional.of(existing));
        this.givenStrategyTimeLimit(ComplaintTimeLimit.of(24, 72));
        ComplaintSyncBo bo = this.bo(ComplaintStatusEnum.PROCESSING.getCode(), OffsetDateTime.now().minusHours(1));
        bo.setNegos(List.of(new ComplaintNegoSyncBo()
                .setChannelNegoId("NEGO-2")
                .setDirection("user")
                .setContent("补充说明")
                .setNegoTime(OffsetDateTime.now().minusMinutes(5))));

        when(payComplaintNegoManager.save(any(PayComplaintNego.class))).thenAnswer(invocation -> {
            invocation.getArgument(0, PayComplaintNego.class).setId(123L);
            return 1;
        });
        service.saveOrUpdateSync(MCH_NO, CHANNEL, CHANNEL_MCH_NO, PRODUCT, bo);
        when(payComplaintNegoManager.findByChannelNegoId(2L, "NEGO-2")).thenReturn(new PayComplaintNego());
        service.saveOrUpdateSync(MCH_NO, CHANNEL, CHANNEL_MCH_NO, PRODUCT, bo);

        verify(complaintEventNotifier).messageAdded(existing, 123L);
        verify(payComplaintNegoManager).save(any());
    }

    // ==================== 测试夹具 ====================

    /// 构造同步 BO
    private ComplaintSyncBo bo(String status, OffsetDateTime complaintTime) {
        return new ComplaintSyncBo()
                .setChannelComplaintId(CHANNEL_COMPLAINT_ID)
                .setPlatform(ComplaintPlatformEnum.WECHAT.getCode())
                .setStatus(status)
                .setComplaintTime(complaintTime);
    }

    /// 无同键历史投诉(新增路径)
    private void givenNoExistingComplaint() {
        when(payComplaintManager.findByChannelAndPlatformAndChannelComplaintId(CHANNEL,
                ComplaintPlatformEnum.WECHAT.getCode(), CHANNEL_COMPLAINT_ID))
                .thenReturn(Optional.empty());
    }

    /// 给定通道策略时限声明
    private void givenStrategyTimeLimit(ComplaintTimeLimit limit) {
        strategyFactoryMock.when(() -> ComplaintStrategyFactory.findOptionally(CHANNEL))
                .thenReturn(Optional.of(strategy));
        when(strategy.getTimeLimit(ComplaintPlatformEnum.WECHAT)).thenReturn(limit);
    }

    /// 捕获落库实体
    private PayComplaint captureSaved() {
        ArgumentCaptor<PayComplaint> captor = ArgumentCaptor.forClass(PayComplaint.class);
        verify(payComplaintManager).saveOrUpdate(captor.capture());
        return captor.getValue();
    }
}
