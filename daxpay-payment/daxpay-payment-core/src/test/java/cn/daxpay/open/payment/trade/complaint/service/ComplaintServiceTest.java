package cn.daxpay.open.payment.trade.complaint.service;

import cn.daxpay.open.payment.strategy.complaint.AbsComplaintStrategy;
import cn.daxpay.open.payment.strategy.complaint.ComplaintAbility;
import cn.daxpay.open.payment.strategy.complaint.ComplaintStrategyFactory;
import cn.daxpay.open.payment.strategy.complaint.ComplaintSyncContext;
import cn.daxpay.open.payment.strategy.complaint.DownloadImageContext;
import cn.daxpay.open.payment.strategy.complaint.FinishContext;
import cn.daxpay.open.payment.strategy.complaint.ReplyContext;
import cn.daxpay.open.payment.strategy.complaint.SingleComplaintContext;
import cn.daxpay.open.payment.strategy.complaint.UploadImageContext;
import cn.daxpay.open.payment.trade.complaint.bo.ComplaintNegoSyncBo;
import cn.daxpay.open.payment.trade.complaint.bo.ComplaintSyncBo;
import cn.daxpay.open.payment.trade.complaint.dao.PayComplaintManager;
import cn.daxpay.open.payment.trade.complaint.dao.PayComplaintNegoManager;
import cn.daxpay.open.payment.trade.complaint.dao.PayComplaintNotifyRecordManager;
import cn.daxpay.open.payment.trade.complaint.entity.PayComplaint;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintApiScopeEnum;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintPlatformEnum;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintStatusEnum;
import cn.daxpay.open.payment.trade.complaint.exception.ComplaintBatchSyncException;
import cn.daxpay.open.payment.trade.complaint.exception.ComplaintRateLimitException;
import cn.daxpay.open.payment.trade.complaint.exception.ComplaintWriteUncertainException;
import cn.daxpay.open.payment.trade.complaint.result.ComplaintResult;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.platform.capability.auth.util.SecurityUtil;
import cn.daxpay.open.platform.common.translate.service.TransService;
import cn.daxpay.open.platform.core.entity.UserDetail;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.daxpay.open.platform.core.exception.business.UnsupportedAbilityException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/// # 投诉领域服务单测
///
/// 覆盖 [ComplaintService] 的状态机与能力校验:
/// - 回复/完结: 已完结投诉的拒绝与幂等语义、能力未声明时抛不支持异常;
/// - 正常路径: 先通道后本地落库的调用顺序(通道调用在事务外);
/// - 凭证图片上传/下载的能力校验与通道返回值透传;
/// - 实体查询不存在时抛明确业务异常。
///
/// [ComplaintStrategyFactory] 与 [SecurityUtil] 均为静态工具, 用 Mockito 静态 mock 隔离
/// Spring 容器与 Sa-Token 会话环境; 通道策略实例本身用普通 mock 注入。
@ExtendWith(MockitoExtension.class)
class ComplaintServiceTest {

    private static final Long COMPLAINT_ID = 1001L;

    private static final String CHANNEL = "wechat";

    private static final String PLATFORM = ComplaintPlatformEnum.WECHAT.getCode();

    private static final List<String> IMAGE_TOKENS = List.of("media-1", "media-2");

    @Mock
    private PayComplaintManager payComplaintManager;

    @Mock
    private PayComplaintNegoManager payComplaintNegoManager;

    @Mock
    private PayComplaintNotifyRecordManager payComplaintNotifyRecordManager;

    @Mock
    private PayTradeManager payTradeManager;

    @Mock
    private cn.daxpay.open.payment.trade.abnormal.dao.AbnormalOrderManager abnormalOrderManager;

    @Mock
    private ComplaintSyncTxService complaintSyncTxService;

    @Mock
    private ComplaintSyncGuard complaintSyncGuard;

    @Mock
    private ComplaintEventNotifier complaintEventNotifier;

    @Mock
    private cn.daxpay.open.platform.common.config.properties.PlatformConfigProperties platformConfigProperties;

    @Mock
    private TransService transService;

    @Mock
    private AbsComplaintStrategy channelStrategy;

    private MockedStatic<ComplaintStrategyFactory> strategyFactoryMock;

    private MockedStatic<SecurityUtil> securityUtilMock;

    private ComplaintService complaintService;

    @BeforeEach
    void setUp() {
        strategyFactoryMock = mockStatic(ComplaintStrategyFactory.class);
        securityUtilMock = mockStatic(SecurityUtil.class);
        complaintService = new ComplaintService(payComplaintManager, payComplaintNegoManager,
                payComplaintNotifyRecordManager, payTradeManager, abnormalOrderManager, complaintSyncTxService,
                complaintSyncGuard, complaintEventNotifier, platformConfigProperties, transService);
        // 反馈限流防护默认放行, 具体用例需要时再覆盖
        lenient().when(complaintSyncGuard.cooldownRemainingSeconds(any(), anyString()))
                .thenReturn(Optional.empty());
        lenient().when(complaintSyncGuard.tryAcquire(any(), anyString())).thenReturn(true);
        lenient().when(channelStrategy.supportsProduct(anyString())).thenReturn(true);
        // 回复幂等键默认放行
        lenient().when(complaintSyncGuard.tryMarkOnce(anyString(), any())).thenReturn(true);
        lenient().when(platformConfigProperties.getComplaintNearExpiryWindow())
                .thenReturn(java.time.Duration.ofHours(6));
    }

    @AfterEach
    void tearDown() {
        securityUtilMock.close();
        strategyFactoryMock.close();
    }

    // ==================== 回复 ====================

    @Test
    @DisplayName("回复: 已完结投诉拒绝回复, 不触达通道")
    void reply_throwsWhenComplaintAlreadyFinished() {
        givenComplaint(complaint(ComplaintStatusEnum.FINISHED.getCode()));

        BizInfoException exception = assertThrows(BizInfoException.class,
                () -> complaintService.reply(COMPLAINT_ID, "回复内容", IMAGE_TOKENS));

        assertEquals("pay.error.complaint.alreadyFinished", exception.resolveMessageKey(), "已完结投诉须拒绝回复");
        verifyNoInteractions(channelStrategy);
        verify(complaintSyncTxService, never()).saveReply(any(), any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("回复: 通道未声明 REPLY 能力时抛不支持异常, 不触达通道")
    void reply_throwsWhenReplyAbilityNotDeclared() {
        givenComplaint(complaint(ComplaintStatusEnum.PENDING.getCode()));
        givenStrategy();
        when(channelStrategy.hasAbility(ComplaintPlatformEnum.WECHAT, ComplaintAbility.REPLY)).thenReturn(false);

        UnsupportedAbilityException exception = assertThrows(UnsupportedAbilityException.class,
                () -> complaintService.reply(COMPLAINT_ID, "回复内容", IMAGE_TOKENS));

        assertEquals("pay.error.unsupportedAbilityWithDetail", exception.resolveMessageKey(), "能力校验失败须抛不支持异常");
        verify(channelStrategy, never()).doReply(any());
        verify(complaintSyncTxService, never()).saveReply(any(), any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("回复: 投诉平台缺失/非法时抛明确业务异常")
    void reply_throwsWhenPlatformUnknown() {
        PayComplaint complaint = complaint(ComplaintStatusEnum.PENDING.getCode())
                .setPlatform("unknown_platform");
        givenComplaint(complaint);
        givenStrategy();

        BizInfoException exception = assertThrows(BizInfoException.class,
                () -> complaintService.reply(COMPLAINT_ID, "回复内容", IMAGE_TOKENS));

        assertEquals("error.common.enumUnknown", exception.resolveMessageKey(), "未知投诉平台须抛明确业务异常");
        verify(channelStrategy, never()).doReply(any());
        verify(complaintSyncTxService, never()).saveReply(any(), any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("回复: 先通道回复后本地落库, 携带操作人信息")
    void reply_callsChannelThenPersistsLocalNego() {
        givenComplaint(complaint(ComplaintStatusEnum.PENDING.getCode()));
        givenStrategy();
        when(channelStrategy.hasAbility(ComplaintPlatformEnum.WECHAT, ComplaintAbility.REPLY)).thenReturn(true);
        UserDetail user = new UserDetail().setId(9L).setName("运营员");
        securityUtilMock.when(SecurityUtil::getCurrentUser).thenReturn(Optional.of(user));

        complaintService.reply(COMPLAINT_ID, "已核实并退款", IMAGE_TOKENS);

        ArgumentCaptor<ReplyContext> contextCaptor = ArgumentCaptor.forClass(ReplyContext.class);
        InOrder inOrder = inOrder(channelStrategy, complaintSyncTxService);
        inOrder.verify(channelStrategy).doReply(contextCaptor.capture());
        inOrder.verify(complaintSyncTxService)
                .saveReply(eq(COMPLAINT_ID), eq("已核实并退款"), eq(IMAGE_TOKENS), eq(9L), eq("运营员"),
                        eq(cn.daxpay.open.payment.trade.complaint.enums.ComplaintNegoDirectionEnum.PLATFORM.getCode()));

        assertEquals("已核实并退款", contextCaptor.getValue().getContent(), "通道回复须携带回复内容");
        assertEquals(IMAGE_TOKENS, contextCaptor.getValue().getImageIds(), "通道回复须携带凭证图片 ID");
        assertEquals(COMPLAINT_ID, contextCaptor.getValue().getComplaint().getId(), "通道回复须携带投诉单实体");
    }

    // ==================== 完结 ====================

    @Test
    @DisplayName("完结: 已完结幂等返回, 不再触达通道与落库")
    void finish_isIdempotentWhenAlreadyFinished() {
        givenComplaint(complaint(ComplaintStatusEnum.FINISHED.getCode()));

        complaintService.finish(COMPLAINT_ID);

        verifyNoInteractions(channelStrategy);
        verify(complaintSyncTxService, never()).markFinished(any());
    }

    @Test
    @DisplayName("完结: 通道未声明 FINISH 能力时抛不支持异常")
    void finish_throwsWhenFinishAbilityNotDeclared() {
        givenComplaint(complaint(ComplaintStatusEnum.PROCESSING.getCode()));
        givenStrategy();
        when(channelStrategy.hasAbility(ComplaintPlatformEnum.WECHAT, ComplaintAbility.FINISH)).thenReturn(false);

        UnsupportedAbilityException exception = assertThrows(UnsupportedAbilityException.class,
                () -> complaintService.finish(COMPLAINT_ID));

        assertEquals("pay.error.unsupportedAbilityWithDetail", exception.resolveMessageKey(), "能力校验失败须抛不支持异常");
        verify(channelStrategy, never()).doFinish(any());
        verify(complaintSyncTxService, never()).markFinished(any());
    }

    @Test
    @DisplayName("完结: 先通道完结后本地置终态")
    void finish_callsChannelThenMarksFinished() {
        givenComplaint(complaint(ComplaintStatusEnum.PROCESSING.getCode()));
        givenStrategy();
        when(channelStrategy.hasAbility(ComplaintPlatformEnum.WECHAT, ComplaintAbility.FINISH)).thenReturn(true);

        complaintService.finish(COMPLAINT_ID);

        InOrder inOrder = inOrder(channelStrategy, complaintSyncTxService);
        inOrder.verify(channelStrategy).doFinish(any(FinishContext.class));
        inOrder.verify(complaintSyncTxService).markFinished(COMPLAINT_ID);
    }

    // ==================== 凭证图片 ====================

    @Test
    @DisplayName("上传凭证: 通道未声明 UPLOAD 能力时抛不支持异常")
    void uploadImage_throwsWhenUploadAbilityNotDeclared() {
        givenComplaint(complaint(ComplaintStatusEnum.PENDING.getCode()));
        givenStrategy();
        when(channelStrategy.hasAbility(ComplaintPlatformEnum.WECHAT, ComplaintAbility.UPLOAD)).thenReturn(false);

        UnsupportedAbilityException exception = assertThrows(UnsupportedAbilityException.class,
                () -> complaintService.uploadImage(COMPLAINT_ID, "proof.png", "aGVsbG8="));

        assertEquals("pay.error.unsupportedAbilityWithDetail", exception.resolveMessageKey(), "能力校验失败须抛不支持异常");
        verify(channelStrategy, never()).doUploadImage(any());
    }

    @Test
    @DisplayName("上传凭证: 通道返回凭证 ID 时原样透出, 上下文携带商户要素")
    void uploadImage_returnsChannelImageToken() {
        PayComplaint complaint = complaint(ComplaintStatusEnum.PENDING.getCode());
        complaint.setMchNo("M0001");
        givenComplaint(complaint);
        givenStrategy();
        when(channelStrategy.hasAbility(ComplaintPlatformEnum.WECHAT, ComplaintAbility.UPLOAD)).thenReturn(true);
        ArgumentCaptor<UploadImageContext> contextCaptor = ArgumentCaptor.forClass(UploadImageContext.class);
        when(channelStrategy.doUploadImage(contextCaptor.capture())).thenReturn("media-token-1");

        String token = complaintService.uploadImage(COMPLAINT_ID, "proof.png", "aGVsbG8=");

        assertEquals("media-token-1", token, "须返回通道侧凭证 ID");
        assertEquals("M0001", contextCaptor.getValue().getMchNo(), "上传上下文须携带商户号");
        assertEquals("WECHAT001", contextCaptor.getValue().getChannelMchNo(), "上传上下文须携带通道商户号");
        assertEquals(ProductEnum.WECHAT_PAY.getCode(), contextCaptor.getValue().getProduct(), "上传上下文须携带产品编码");
        assertEquals("proof.png", contextCaptor.getValue().getFileName(), "上传上下文须携带文件名");
        assertEquals("aGVsbG8=", contextCaptor.getValue().getFileBase64(), "上传上下文须携带图片 Base64");
    }

    @Test
    @DisplayName("上传凭证: 通道未返回可用凭证 ID 时抛业务异常")
    void uploadImage_throwsWhenChannelReturnsBlankToken() {
        givenComplaint(complaint(ComplaintStatusEnum.PENDING.getCode()));
        givenStrategy();
        when(channelStrategy.hasAbility(ComplaintPlatformEnum.WECHAT, ComplaintAbility.UPLOAD)).thenReturn(true);
        when(channelStrategy.doUploadImage(any(UploadImageContext.class))).thenReturn(" ");

        BizInfoException exception = assertThrows(BizInfoException.class,
                () -> complaintService.uploadImage(COMPLAINT_ID, "proof.png", "aGVsbG8="));

        assertEquals("pay.error.complaint.uploadImageInvalid", exception.resolveMessageKey(), "空凭证 ID 须视为上传失败");
    }

    @Test
    @DisplayName("下载凭证: 通道未声明 IMAGE 能力时抛不支持异常")
    void downloadImage_throwsWhenImageAbilityNotDeclared() {
        givenComplaint(complaint(ComplaintStatusEnum.PENDING.getCode()));
        givenStrategy();
        when(channelStrategy.hasAbility(ComplaintPlatformEnum.WECHAT, ComplaintAbility.IMAGE)).thenReturn(false);

        UnsupportedAbilityException exception = assertThrows(UnsupportedAbilityException.class,
                () -> complaintService.downloadImage(COMPLAINT_ID, "media-1"));

        assertEquals("pay.error.unsupportedAbilityWithDetail", exception.resolveMessageKey(), "能力校验失败须抛不支持异常");
        verify(channelStrategy, never()).doDownloadImage(any());
    }

    @Test
    @DisplayName("下载凭证: 能力校验通过时原样返回通道图片字节")
    void downloadImage_returnsChannelImageBytes() {
        PayComplaint complaint = complaint(ComplaintStatusEnum.PENDING.getCode());
        givenComplaint(complaint);
        givenStrategy();
        when(channelStrategy.hasAbility(ComplaintPlatformEnum.WECHAT, ComplaintAbility.IMAGE)).thenReturn(true);
        byte[] bytes = new byte[]{1, 2, 3};
        ArgumentCaptor<DownloadImageContext> contextCaptor = ArgumentCaptor.forClass(DownloadImageContext.class);
        when(channelStrategy.doDownloadImage(contextCaptor.capture())).thenReturn(bytes);

        byte[] result = complaintService.downloadImage(COMPLAINT_ID, "media-1");

        assertArrayEquals(bytes, result, "须原样返回通道图片字节");
        assertEquals("media-1", contextCaptor.getValue().getMediaId(), "下载上下文须携带媒体 ID");
        assertSame(complaint, contextCaptor.getValue().getComplaint(), "下载上下文须携带投诉单实体");
    }

    // ==================== 查询 ====================

    @Test
    @DisplayName("实体查询: 投诉单不存在时抛数据不存在异常")
    void findByIdEntity_throwsWhenComplaintNotFound() {
        when(payComplaintManager.findById(99L)).thenReturn(Optional.empty());

        DataNotExistException exception = assertThrows(DataNotExistException.class,
                () -> complaintService.findByIdEntity(99L));

        assertEquals("pay.error.complaint.notFound", exception.resolveMessageKey(), "投诉单不存在须抛明确业务异常");
    }

    // ==================== 同步 ====================

    @Test
    @DisplayName("同步: 单条落库失败被隔离, 其余条目继续落库")
    void syncComplaints_isolatesSinglePersistenceFailure() {
        givenStrategy();
        ComplaintSyncBo first = new ComplaintSyncBo().setChannelComplaintId("C1");
        ComplaintSyncBo second = new ComplaintSyncBo().setChannelComplaintId("C2");
        when(channelStrategy.doSyncList(any(ComplaintSyncContext.class))).thenReturn(List.of(first, second));
        doThrow(new IllegalStateException("模拟落库失败"))
                .when(complaintSyncTxService).saveOrUpdateSync(any(), any(), any(), any(), eq(first));

        int count = complaintService.syncComplaints("M0001", "WECHAT001", ProductEnum.WECHAT_PAY.getCode(),
                CHANNEL, OffsetDateTime.now().minusDays(7), OffsetDateTime.now(), true);

        assertEquals(1, count, "单条落库失败时仅统计成功条目");
        verify(complaintSyncTxService, times(2)).saveOrUpdateSync(any(), any(), any(), any(), any());
    }

    // ==================== 单笔同步刷新 ====================

    @Test
    @DisplayName("单笔刷新: 通道未声明 SYNC_ONE 能力时抛不支持异常, 不触达通道")
    void syncOneById_throwsWhenSyncOneAbilityNotDeclared() {
        givenComplaint(complaint(ComplaintStatusEnum.PENDING.getCode()));
        givenStrategy();
        when(channelStrategy.hasAbility(ComplaintPlatformEnum.WECHAT, ComplaintAbility.SYNC_ONE)).thenReturn(false);

        UnsupportedAbilityException exception = assertThrows(UnsupportedAbilityException.class,
                () -> complaintService.syncOneById(COMPLAINT_ID));

        assertEquals("pay.error.unsupportedAbilityWithDetail", exception.resolveMessageKey(), "能力校验失败须抛不支持异常");
        verify(channelStrategy, never()).doSyncOne(any());
        verifyNoInteractions(complaintSyncTxService);
    }

    @Test
    @DisplayName("单笔刷新: 详情接口冷却中直接拒绝, 不触达通道")
    void syncOneById_throwsWhenDetailCooldownActive() {
        givenComplaint(complaint(ComplaintStatusEnum.PENDING.getCode()));
        givenStrategy();
        when(channelStrategy.hasAbility(ComplaintPlatformEnum.WECHAT, ComplaintAbility.SYNC_ONE)).thenReturn(true);
        when(complaintSyncGuard.cooldownRemainingSeconds(
                ComplaintApiScopeEnum.DETAIL, "WECHAT001")).thenReturn(Optional.of(30L));

        ComplaintRateLimitException exception = assertThrows(ComplaintRateLimitException.class,
                () -> complaintService.syncOneById(COMPLAINT_ID));

        assertEquals(ComplaintApiScopeEnum.DETAIL, exception.getScope(), "冷却拒绝须归属详情接口范围");
        verify(channelStrategy, never()).doSyncOne(any());
    }

    @Test
    @DisplayName("单笔刷新: 详情接口分钟限流超限时拒绝, 不触达通道")
    void syncOneById_throwsWhenDetailMinuteLimitExceeded() {
        givenComplaint(complaint(ComplaintStatusEnum.PENDING.getCode()));
        givenStrategy();
        when(channelStrategy.hasAbility(ComplaintPlatformEnum.WECHAT, ComplaintAbility.SYNC_ONE)).thenReturn(true);
        when(complaintSyncGuard.tryAcquire(ComplaintApiScopeEnum.DETAIL, "WECHAT001")).thenReturn(false);

        ComplaintRateLimitException exception = assertThrows(ComplaintRateLimitException.class,
                () -> complaintService.syncOneById(COMPLAINT_ID));

        assertEquals(ComplaintApiScopeEnum.DETAIL, exception.getScope(), "分钟限流拒绝须归属详情接口范围");
        verify(channelStrategy, never()).doSyncOne(any());
    }

    @Test
    @DisplayName("单笔刷新: 通道侧投诉单不存在时抛明确业务异常")
    void syncOneById_throwsWhenChannelSideComplaintNotFound() {
        givenComplaint(complaint(ComplaintStatusEnum.PENDING.getCode()));
        givenStrategy();
        when(channelStrategy.hasAbility(ComplaintPlatformEnum.WECHAT, ComplaintAbility.SYNC_ONE)).thenReturn(true);
        when(channelStrategy.doSyncOne(any(SingleComplaintContext.class))).thenReturn(null);

        BizInfoException exception = assertThrows(BizInfoException.class,
                () -> complaintService.syncOneById(COMPLAINT_ID));

        assertEquals("pay.error.complaint.channelSideNotFound", exception.resolveMessageKey(),
                "通道侧已不存在须给出明确提示");
        verify(complaintSyncTxService, never()).saveOrUpdateSync(any(), any(), any(), any(), any());
        // 通道调用本身成功(仅无此单), 限流计数正常复位
        verify(complaintSyncGuard).resetRateLimit(ComplaintApiScopeEnum.DETAIL, "WECHAT001");
    }

    @Test
    @DisplayName("单笔刷新: 回查成功落库并返回刷新后的详情")
    void syncOneById_persistsAndReturnsRefreshedDetail() {
        PayComplaint complaint = complaint(ComplaintStatusEnum.PENDING.getCode());
        complaint.setChannelComplaintId("WX-COMPLAINT-1");
        givenComplaint(complaint);
        givenStrategy();
        when(channelStrategy.hasAbility(ComplaintPlatformEnum.WECHAT, ComplaintAbility.SYNC_ONE)).thenReturn(true);
        when(channelStrategy.getAbilities(ComplaintPlatformEnum.WECHAT))
                .thenReturn(EnumSet.of(ComplaintAbility.SYNC_ONE, ComplaintAbility.REPLY));
        strategyFactoryMock.when(() -> ComplaintStrategyFactory.findOptionally(CHANNEL))
                .thenReturn(Optional.of(channelStrategy));
        ComplaintSyncBo bo = new ComplaintSyncBo().setChannelComplaintId("WX-COMPLAINT-1");
        ArgumentCaptor<SingleComplaintContext> contextCaptor = ArgumentCaptor.forClass(SingleComplaintContext.class);
        when(channelStrategy.doSyncOne(contextCaptor.capture())).thenReturn(bo);

        ComplaintResult result = complaintService.syncOneById(COMPLAINT_ID);

        assertEquals(COMPLAINT_ID, result.getId(), "须返回刷新后的投诉单详情");
        assertEquals(List.of(ComplaintAbility.SYNC_ONE.name(), ComplaintAbility.REPLY.name()),
                result.getAbilities(), "详情须携带能力集供前端渲染");
        assertEquals("M0001", contextCaptor.getValue().getMchNo(), "回查上下文须携带商户号");
        assertEquals("WECHAT001", contextCaptor.getValue().getChannelMchNo(), "回查上下文须携带通道商户号");
        assertEquals("WX-COMPLAINT-1", contextCaptor.getValue().getChannelComplaintId(), "回查上下文须携带通道投诉单号");
        verify(complaintSyncTxService).saveOrUpdateSync("M0001", CHANNEL, "WECHAT001",
                ProductEnum.WECHAT_PAY.getCode(), bo);
        verify(complaintSyncGuard).resetRateLimit(ComplaintApiScopeEnum.DETAIL, "WECHAT001");
    }

    // ==================== 回复幂等 / 完结约束 ====================

    @Test
    @DisplayName("回复: 同内容 60 秒内重复提交按成功返回, 不再触达通道")
    void reply_isIdempotentWhenDuplicateWithinWindow() {
        givenComplaint(complaint(ComplaintStatusEnum.PENDING.getCode()));
        givenStrategy();
        when(channelStrategy.hasAbility(ComplaintPlatformEnum.WECHAT, ComplaintAbility.REPLY)).thenReturn(true);
        when(complaintSyncGuard.tryMarkOnce(anyString(), any())).thenReturn(false);

        complaintService.reply(COMPLAINT_ID, "重复内容", IMAGE_TOKENS);

        verify(channelStrategy, never()).doReply(any());
        verify(complaintSyncTxService, never()).saveReply(any(), any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("回复: 通道失败时释放幂等键, 允许立即修正后重试")
    void reply_releasesDedupeKeyWhenChannelFails() {
        givenComplaint(complaint(ComplaintStatusEnum.PENDING.getCode()));
        givenStrategy();
        when(channelStrategy.hasAbility(ComplaintPlatformEnum.WECHAT, ComplaintAbility.REPLY)).thenReturn(true);
        doThrow(new IllegalStateException("通道异常")).when(channelStrategy).doReply(any());

        assertThrows(IllegalStateException.class,
                () -> complaintService.reply(COMPLAINT_ID, "回复内容", IMAGE_TOKENS));

        verify(complaintSyncGuard).clearOnce(anyString());
        verify(complaintSyncTxService, never()).saveReply(any(), any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("完结: 通道声明的完结阻断原因直接拒绝, 不触达通道")
    void finish_throwsWhenChannelBlocksFinish() {
        givenComplaint(complaint(ComplaintStatusEnum.PENDING.getCode()));
        givenStrategy();
        when(channelStrategy.hasAbility(ComplaintPlatformEnum.WECHAT, ComplaintAbility.FINISH)).thenReturn(true);
        when(channelStrategy.finishBlockReason(ComplaintPlatformEnum.WECHAT,
                ComplaintStatusEnum.PENDING.getCode(), null)).thenReturn("pay.error.complaint.finishBlockNeedReply");

        BizInfoException exception = assertThrows(BizInfoException.class,
                () -> complaintService.finish(COMPLAINT_ID));

        assertEquals("pay.error.complaint.finishBlockNeedReply", exception.resolveMessageKey(),
                "完结前置约束不满足须拒绝");
        verify(channelStrategy, never()).doFinish(any());
        verify(complaintSyncTxService, never()).markFinished(any());
    }

    @Test
    @DisplayName("完结: 结果码与说明透传到通道完结上下文")
    void finish_passesResultCodeAndContentToChannel() {
        givenComplaint(complaint(ComplaintStatusEnum.PROCESSING.getCode()));
        givenStrategy();
        when(channelStrategy.hasAbility(ComplaintPlatformEnum.WECHAT, ComplaintAbility.FINISH)).thenReturn(true);
        ArgumentCaptor<FinishContext> contextCaptor = ArgumentCaptor.forClass(FinishContext.class);

        complaintService.finish(COMPLAINT_ID, "OTHER", "已线下退款");

        verify(channelStrategy).validateFinish(ComplaintPlatformEnum.WECHAT, "OTHER", "已线下退款");
        verify(channelStrategy).doFinish(contextCaptor.capture());
        assertEquals("OTHER", contextCaptor.getValue().getResultCode(), "结果码须透传到通道");
        assertEquals("已线下退款", contextCaptor.getValue().getContent(), "处理说明须透传到通道");
        verify(complaintSyncTxService).markFinished(COMPLAINT_ID);
    }

    @Test
    @DisplayName("详情: 下发完结约束、阻断原因与回复上限")
    void findById_exposesFinishConstraintAndReplyLimit() {
        givenComplaint(complaint(ComplaintStatusEnum.PENDING.getCode()));
        strategyFactoryMock.when(() -> ComplaintStrategyFactory.findOptionally(CHANNEL))
                .thenReturn(Optional.of(channelStrategy));
        when(channelStrategy.getAbilities(ComplaintPlatformEnum.WECHAT))
                .thenReturn(EnumSet.of(ComplaintAbility.REPLY));
        when(channelStrategy.finishBlockReason(ComplaintPlatformEnum.WECHAT,
                ComplaintStatusEnum.PENDING.getCode(), null)).thenReturn("pay.error.complaint.finishBlockNeedReply");
        when(channelStrategy.getReplyLimit(ComplaintPlatformEnum.WECHAT))
                .thenReturn(new cn.daxpay.open.payment.strategy.complaint.ComplaintReplyLimit(500, 3));

        ComplaintResult result = complaintService.findById(COMPLAINT_ID);

        assertEquals(Boolean.FALSE, result.getFinishable(), "存在阻断原因时不可完结");
        org.junit.jupiter.api.Assertions.assertNotNull(result.getFinishBlockReason(), "阻断原因须随详情下发");
        assertEquals(Integer.valueOf(500), result.getReplyMaxLength(), "回复字数上限由通道策略下发");
        assertEquals(Integer.valueOf(3), result.getReplyMaxImages(), "回复图片上限由通道策略下发");
    }

    // ==================== 待办汇总 / 时效扫描 ====================

    @Test
    @DisplayName("待办汇总: 商户端按四项计数聚合")
    void todoSummary_aggregatesFourCounters() {
        when(payComplaintManager.countPending()).thenReturn(2L);
        when(payComplaintManager.countNear(any(), any())).thenReturn(3L);
        when(payComplaintManager.countOverdue()).thenReturn(1L);
        when(abnormalOrderManager.countPending()).thenReturn(4L);

        cn.daxpay.open.payment.trade.complaint.result.ComplaintTodoSummaryResult result =
                complaintService.todoSummary();

        assertEquals(2L, result.getPendingCount(), "待处理投诉数");
        assertEquals(3L, result.getNearExpiryCount(), "临期投诉数");
        assertEquals(1L, result.getOverdueCount(), "超时投诉数");
        assertEquals(4L, result.getAbnormalPendingCount(), "异常订单待处理数");
    }

    @Test
    @DisplayName("时效扫描: 首响/完结超时置位并通知, 临期去重后通知")
    void scanDeadlines_marksOverdueAndNotifiesNearDeadline() {
        PayComplaint firstOverdue = complaint(ComplaintStatusEnum.PENDING.getCode());
        PayComplaint finishOverdue = complaint(ComplaintStatusEnum.PROCESSING.getCode());
        PayComplaint nearReply = complaint(ComplaintStatusEnum.PENDING.getCode());
        when(payComplaintManager.findFirstReplyOverdue(any())).thenReturn(List.of(firstOverdue));
        when(payComplaintManager.scanAndMarkOverdue(any())).thenReturn(List.of(finishOverdue));
        when(payComplaintManager.findNearFirstReply(any(), any())).thenReturn(List.of(nearReply));
        when(payComplaintManager.findNearFinish(any(), any())).thenReturn(List.of());
        when(complaintSyncGuard.markAlertOnce(anyString(), any())).thenReturn(true);

        ComplaintService.ComplaintDeadlineScanResult result = complaintService.scanDeadlines();

        assertEquals(1, result.firstReplyOverdue(), "首响超时计数");
        assertEquals(1, result.finishOverdue(), "完结超时计数");
        assertEquals(1, result.nearExpiry(), "临期提醒计数");
        assertEquals(Boolean.TRUE, firstOverdue.getFirstReplyOverdue(), "首响超时须置位");
        verify(payComplaintManager).updateById(firstOverdue);
        verify(complaintEventNotifier).overdue(firstOverdue, true);
        verify(complaintEventNotifier).overdue(finishOverdue, false);
        verify(complaintEventNotifier).nearDeadline(eq(nearReply), eq(true), any());
    }

    @Test
    void partialSyncKeepsSavedRowsWhenLaterPageFails() {
        strategyFactoryMock.when(() -> ComplaintStrategyFactory.create("huifu")).thenReturn(channelStrategy);
        when(channelStrategy.getPlatforms()).thenReturn(EnumSet.of(ComplaintPlatformEnum.WECHAT,
                ComplaintPlatformEnum.ALIPAY));
        when(channelStrategy.doSyncList(any())).thenAnswer(invocation -> {
            ComplaintSyncContext ctx = invocation.getArgument(0);
            if ("wechat".equals(ctx.getPlatform())) {
                ctx.getResultConsumer().accept(new ComplaintSyncBo().setPlatform("wechat").setChannelComplaintId("W"));
                throw new IllegalStateException("page 2");
            }
            return List.of(new ComplaintSyncBo().setPlatform("alipay").setChannelComplaintId("A"));
        });
        var error = assertThrows(ComplaintBatchSyncException.class, () ->
                complaintService.syncComplaints("M", "D", "dougong_pay", "huifu", OffsetDateTime.now().minusDays(1),
                        OffsetDateTime.now(), true));
        assertEquals(2, error.getSavedCount());
        verify(complaintSyncTxService, times(2)).saveOrUpdateSync(eq("M"), eq("huifu"), eq("D"),
                eq("dougong_pay"), any());
    }

    @Test
    void unconfirmedFinishOnlyQueriesOnRetry() {
        givenAggregated(ComplaintAbility.FINISH);
        when(complaintSyncGuard.markAlertOnce(anyString(), any())).thenReturn(true, false);
        doThrow(new ComplaintWriteUncertainException(null)).when(channelStrategy).doFinish(any());
        var confirmed = new ComplaintSyncBo().setStatus("finished").setPlatform("wechat").setChannelComplaintId("C");
        when(channelStrategy.doSyncOne(any())).thenReturn(null, confirmed);
        var error = assertThrows(BizInfoException.class, () -> complaintService.finish(COMPLAINT_ID));
        assertEquals("pay.complaintExtension.finishPending", error.resolveMessageKey());
        verifyNoInteractions(complaintSyncTxService);
        complaintService.finish(COMPLAINT_ID);
        verify(channelStrategy).doFinish(any());
        verify(complaintSyncTxService).saveOrUpdateSync("M0001", "yee_pay", "Y", "yee_pay", confirmed);
    }

    @Test
    void previousReplyIsNotEvidenceForUnknownResult() {
        givenAggregated(ComplaintAbility.REPLY);
        when(complaintSyncGuard.markAlertOnce(anyString(), any())).thenReturn(true, false);
        doThrow(new ComplaintWriteUncertainException(null)).when(channelStrategy).doReply(any());
        when(channelStrategy.doSyncOne(any())).thenReturn(new ComplaintSyncBo().setPlatform("wechat")
                .setChannelComplaintId("C").setNegos(List.of(new ComplaintNegoSyncBo().setContent("abc")
                        .setDirection("merchant").setNegoTime(OffsetDateTime.now().minusHours(1)))));
        for (int attempt = 0; attempt < 2; attempt++) {
            var error = assertThrows(BizInfoException.class, () -> complaintService.reply(COMPLAINT_ID, "abc", List.of()));
            assertEquals("pay.complaintExtension.replyPending", error.resolveMessageKey());
        }
        verify(channelStrategy).doReply(any());
        verify(complaintSyncGuard, never()).clearOnce(anyString());
        verifyNoInteractions(complaintSyncTxService);
    }

    @Test
    void acceptsVerifiedReplyAfterTimeout() {
        givenAggregated(ComplaintAbility.REPLY);
        when(complaintSyncGuard.markAlertOnce(anyString(), any())).thenReturn(true);
        doThrow(new ComplaintWriteUncertainException(null)).when(channelStrategy).doReply(any());
        var confirmed = new ComplaintSyncBo().setPlatform("wechat").setChannelComplaintId("C")
                .setNegos(List.of(new ComplaintNegoSyncBo().setContent("abc").setDirection("merchant")
                        .setNegoTime(OffsetDateTime.now().plusMinutes(1))));
        when(channelStrategy.doSyncOne(any())).thenReturn(confirmed);
        complaintService.reply(COMPLAINT_ID, "abc", List.of());
        verify(complaintSyncTxService).saveOrUpdateSync("M0001", "yee_pay", "Y", "yee_pay", confirmed);
        verify(complaintSyncGuard).shortenOnce(anyString(), any());
    }

    private void givenAggregated(ComplaintAbility ability) {
        givenComplaint(complaint("processing").setChannel("yee_pay").setProduct("yee_pay")
                .setChannelMchNo("Y").setChannelComplaintId("C"));
        strategyFactoryMock.when(() -> ComplaintStrategyFactory.create("yee_pay")).thenReturn(channelStrategy);
        when(channelStrategy.hasAbility(ComplaintPlatformEnum.WECHAT, ability)).thenReturn(true);
    }

    // ==================== 测试夹具 ====================

    /// 构造投诉单(通道/平台/状态为断言关注点, 其余字段按默认值)
    private PayComplaint complaint(String status) {
        PayComplaint complaint = new PayComplaint()
                .setChannel(CHANNEL)
                .setPlatform(PLATFORM)
                .setProduct(ProductEnum.WECHAT_PAY.getCode())
                .setChannelMchNo("WECHAT001")
                .setStatus(status)
                .setReplyCount(0);
        complaint.setId(COMPLAINT_ID);
        // 父类 setter 返回父类型, 单独赋值
        complaint.setMchNo("M0001");
        return complaint;
    }

    /// 给定投诉单查询结果
    private void givenComplaint(PayComplaint complaint) {
        when(payComplaintManager.findById(COMPLAINT_ID)).thenReturn(Optional.of(complaint));
    }

    /// 给定通道策略(工厂按通道选型返回 mock 策略)
    private void givenStrategy() {
        strategyFactoryMock.when(() -> ComplaintStrategyFactory.create(CHANNEL)).thenReturn(channelStrategy);
    }
}
