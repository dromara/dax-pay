package cn.daxpay.open.payment.trade.complaint.service;

import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.merchant.dao.channel.ChannelMerchantManager;
import cn.daxpay.open.payment.merchant.entity.channel.ChannelMerchant;
import cn.daxpay.open.payment.strategy.complaint.AbsComplaintStrategy;
import cn.daxpay.open.payment.strategy.complaint.ComplaintAbility;
import cn.daxpay.open.payment.strategy.complaint.ComplaintStrategyFactory;
import cn.daxpay.open.payment.trade.complaint.dao.PayComplaintManager;
import cn.daxpay.open.payment.trade.complaint.dao.PayComplaintNotifyConfigManager;
import cn.daxpay.open.payment.trade.complaint.dao.PayComplaintSyncRecordManager;
import cn.daxpay.open.payment.trade.complaint.dao.PayComplaintSyncTaskManager;
import cn.daxpay.open.payment.trade.complaint.entity.PayComplaintSyncRecord;
import cn.daxpay.open.payment.trade.complaint.entity.PayComplaintSyncTask;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintPlatformEnum;
import cn.daxpay.open.payment.trade.complaint.exception.ComplaintBatchSyncException;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintSyncRecordStatusEnum;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintSyncStatusEnum;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintSyncTriggerEnum;
import cn.daxpay.open.payment.trade.complaint.param.ComplaintSyncParam;
import cn.daxpay.open.platform.common.config.properties.PlatformConfigProperties;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import net.javacrumbs.shedlock.core.LockConfiguration;
import net.javacrumbs.shedlock.core.LockProvider;
import net.javacrumbs.shedlock.core.SimpleLock;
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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/// # 投诉同步编排服务单测
///
/// 覆盖台账化编排 [ComplaintSyncService] 的触发、锁冲突、商户过滤与结果汇总:
/// - 拿不到分布式锁: 任务置 SKIPPED, 不扫描商户也不触发同步;
/// - 参数过滤后无渠道商户: 任务置 SKIPPED;
/// - 全部成功/部分失败/全部失败: 任务汇总状态分别为 SUCCESS/PARTIAL/FAILED;
/// - 执行过程未预期异常: 任务置 FAILED 并记录异常信息。
///
/// [ComplaintStrategyFactory] 为无状态静态工具(内部依赖 SpringUtil 构建索引),
/// 测试用 Mockito 静态 mock 直接给定通道策略, 不启动 Spring 容器;
/// 分布式锁由 mock 的 [LockProvider] 控制是否可获取, 走真实的 DefaultLockingTaskExecutor。
@ExtendWith(MockitoExtension.class)
class ComplaintSyncServiceTest {

    private static final long TASK_ID = 100L;

    private static final String MCH_NO = "M0001";

    private static final String CHANNEL_MCH_NO = "WECHAT001";

    @Mock
    private ChannelMerchantManager channelMerchantManager;

    @Mock
    private ComplaintService complaintService;

    @Mock
    private PaymentContext paymentContext;

    @Mock
    private PayComplaintSyncTaskManager payComplaintSyncTaskManager;

    @Mock
    private PayComplaintSyncRecordManager payComplaintSyncRecordManager;

    @Mock
    private ComplaintSyncRecordTxService complaintSyncRecordTxService;

    @Mock
    private ComplaintSyncGuard complaintSyncGuard;

    @Mock
    private PayComplaintNotifyConfigManager notifyConfigManager;

    @Mock
    private PlatformConfigProperties platformConfigProperties;

    @Mock
    private PayComplaintManager payComplaintManager;

    @Mock
    private LockProvider lockProvider;

    @Mock
    private SimpleLock simpleLock;

    @Mock
    private AbsComplaintStrategy channelStrategy;

    private MockedStatic<ComplaintStrategyFactory> strategyFactoryMock;

    private ComplaintSyncService complaintSyncService;

    @BeforeEach
    void setUp() {
        strategyFactoryMock = mockStatic(ComplaintStrategyFactory.class);
        complaintSyncService = new ComplaintSyncService(channelMerchantManager, complaintService, payComplaintManager,
                paymentContext, payComplaintSyncTaskManager, payComplaintSyncRecordManager,
                complaintSyncRecordTxService, complaintSyncGuard, notifyConfigManager,
                platformConfigProperties, lockProvider);
        // 限流防护默认放行, 具体用例需要时再覆盖
        lenient().when(channelStrategy.supportsProduct(anyString())).thenReturn(true);
        lenient().when(complaintSyncGuard.isDue(anyString())).thenReturn(true);
        lenient().when(complaintSyncGuard.cooldownRemainingSeconds(any(), anyString()))
                .thenReturn(Optional.empty());
        lenient().when(complaintSyncGuard.tryAcquire(any(), anyString())).thenReturn(true);
        lenient().when(notifyConfigManager.findAllEnabled(anyString(), anyString())).thenReturn(List.of());
        lenient().when(platformConfigProperties.getComplaintPollInterval()).thenReturn(Duration.ofMinutes(30));
        lenient().when(platformConfigProperties.getComplaintCallbackFallbackInterval())
                .thenReturn(Duration.ofHours(6));
    }

    @Test
    void partialTaskKeepsSavedCountAndFailedDetailForRetry() {
        var channel = ProductEnum.DOUGONG_PAY.getChannel();
        when(channelStrategy.getPlatforms()).thenReturn(Set.of(ComplaintPlatformEnum.WECHAT, ComplaintPlatformEnum.ALIPAY));
        strategyFactoryMock.when(() -> ComplaintStrategyFactory.findOptionally(channel)).thenReturn(Optional.of(channelStrategy));
        mockLockAcquired();
        when(payComplaintSyncTaskManager.findById(TASK_ID)).thenReturn(Optional.of(task()));
        when(channelMerchantManager.findAllEnabledNotTenant()).thenReturn(List.of(
                merchant(MCH_NO, ProductEnum.DOUGONG_PAY.getCode(), CHANNEL_MCH_NO)));
        mockRunAsExecutesSupplier();
        when(complaintService.syncComplaints(any(), any(), any(), any(), any(), any(), anyBoolean()))
                .thenThrow(new ComplaintBatchSyncException(2, true, "wechat"));
        complaintSyncService.execute(TASK_ID);
        var record = ArgumentCaptor.forClass(PayComplaintSyncRecord.class);
        verify(complaintSyncRecordTxService).saveRecord(record.capture());
        assertEquals(ComplaintSyncRecordStatusEnum.FAILED.getCode(), record.getValue().getStatus());
        assertEquals(2, record.getValue().getSavedCount());
        verify(complaintSyncRecordTxService).finishTask(eq(TASK_ID),
                eq(ComplaintSyncStatusEnum.PARTIAL.getCode()), eq(1), eq(0), eq(1), eq(0), eq(2), eq(2),
                anyLong(), isNull());
    }

    @Test
    void excludesOtherHuifuProductsEvenWithSharedChannelCache() {
        strategyFactoryMock.when(() -> ComplaintStrategyFactory.findOptionally("huifu")).thenReturn(Optional.of(channelStrategy));
        when(channelStrategy.getPlatforms()).thenReturn(Set.of(ComplaintPlatformEnum.WECHAT));
        when(channelStrategy.supportsProduct("huifu_ecny")).thenReturn(false);
        when(channelMerchantManager.findAllEnabledNotTenant()).thenReturn(List.of(
                merchant(MCH_NO, "dougong_pay", "D"), merchant(MCH_NO, "huifu_ecny", "E")));
        var list = complaintSyncService.listCandidates();
        assertEquals(1, list.size());
        assertEquals("D", list.getFirst().getChannelMchNo());
    }

    @AfterEach
    void tearDown() {
        strategyFactoryMock.close();
    }

    @Test
    @DisplayName("拿不到锁: 任务置跳过, 不扫描商户也不触发同步")
    void syncAll_marksSkippedWhenLockNotAcquired() {
        mockCreateTaskReturnsId();
        when(lockProvider.lock(any(LockConfiguration.class))).thenReturn(Optional.empty());

        complaintSyncService.syncAll(task -> {
            throw new AssertionError("未获得显式锁时不得启动任务运行台账");
        });

        verify(complaintSyncRecordTxService).markSkipped(eq(TASK_ID), anyString());
        verify(complaintSyncRecordTxService, never()).finishTask(any(), anyString(), anyInt(), anyInt(),
                anyInt(), anyInt(), anyInt(), anyInt(), any(), any());
        verifyNoInteractions(complaintService);
        verify(channelMerchantManager, never()).findAllEnabledNotTenant();
    }

    @Test
    @DisplayName("参数过滤后无渠道商户: 任务置跳过")
    void execute_skipsWhenNoMatchedMerchant() {
        mockLockAcquired();
        when(payComplaintSyncTaskManager.findById(TASK_ID)).thenReturn(Optional.of(task()));
        when(channelMerchantManager.findAllEnabledNotTenant()).thenReturn(List.of());

        complaintSyncService.execute(TASK_ID);

        verify(complaintSyncRecordTxService).finishTask(eq(TASK_ID),
                eq(ComplaintSyncStatusEnum.SKIPPED.getCode()), eq(0), eq(0), eq(0), eq(0), eq(0), eq(0),
                eq(0L), eq("无匹配通道商户"));
        verifyNoInteractions(complaintService);
    }

    @Test
    @DisplayName("全部成功: 任务置成功, 每个商户落成功明细, 窗口为近 7 天")
    void execute_successWhenAllMerchantsSynced() {
        String channel = ProductEnum.WECHAT_PAY.getChannel();
        String product = ProductEnum.WECHAT_PAY.getCode();
        when(channelStrategy.getPlatforms()).thenReturn(Set.of(ComplaintPlatformEnum.WECHAT));
        strategyFactoryMock.when(() -> ComplaintStrategyFactory.findOptionally(channel))
                .thenReturn(Optional.of(channelStrategy));
        mockLockAcquired();
        when(payComplaintSyncTaskManager.findById(TASK_ID)).thenReturn(Optional.of(task()));
        when(channelMerchantManager.findAllEnabledNotTenant()).thenReturn(List.of(
                merchant(MCH_NO, product, CHANNEL_MCH_NO),
                merchant("M0002", product, "WECHAT002")));
        mockRunAsExecutesSupplier();
        when(complaintService.syncComplaints(any(), any(), any(), any(), any(), any(), anyBoolean())).thenReturn(2);

        complaintSyncService.execute(TASK_ID);

        ArgumentCaptor<OffsetDateTime> startCaptor = ArgumentCaptor.forClass(OffsetDateTime.class);
        ArgumentCaptor<OffsetDateTime> endCaptor = ArgumentCaptor.forClass(OffsetDateTime.class);
        verify(complaintService, times(2)).syncComplaints(any(), any(), any(), any(),
                startCaptor.capture(), endCaptor.capture(), eq(false));
        assertEquals(Duration.ofDays(7), Duration.between(startCaptor.getValue(), endCaptor.getValue()),
                "同步窗口必须恰好 7 天");

        ArgumentCaptor<PayComplaintSyncRecord> recordCaptor = ArgumentCaptor.forClass(PayComplaintSyncRecord.class);
        verify(complaintSyncRecordTxService, times(2)).saveRecord(recordCaptor.capture());
        recordCaptor.getAllValues().forEach(record -> {
            assertEquals(ComplaintSyncRecordStatusEnum.SUCCESS.getCode(), record.getStatus());
            assertEquals(2, record.getSavedCount());
            assertNull(record.getErrorMsg());
        });

        verify(complaintSyncRecordTxService).finishTask(eq(TASK_ID),
                eq(ComplaintSyncStatusEnum.SUCCESS.getCode()), eq(2), eq(2), eq(0), eq(0), eq(4), eq(4),
                anyLong(), isNull());
    }

    @Test
    @DisplayName("回调单笔任务: 走 SYNC_ONE 单笔回查, 不再按窗口拉取")
    void execute_callbackUsesSyncOne() {
        mockSingleComplaintSync("CMP-1001");
        when(complaintService.syncOne(any(), any(), any(), any(), any(), any())).thenReturn(true);

        complaintSyncService.execute(TASK_ID);

        verify(complaintService, never()).syncComplaints(any(), any(), any(), any(), any(), any(), anyBoolean());
        verify(complaintService).syncOne(eq(MCH_NO), eq(CHANNEL_MCH_NO),
                eq(ProductEnum.WECHAT_PAY.getCode()), eq(ProductEnum.WECHAT_PAY.getChannel()),
                eq(ComplaintPlatformEnum.WECHAT.getCode()), eq("CMP-1001"));
        ArgumentCaptor<PayComplaintSyncRecord> recordCaptor = ArgumentCaptor.forClass(PayComplaintSyncRecord.class);
        verify(complaintSyncRecordTxService).saveRecord(recordCaptor.capture());
        assertEquals(ComplaintSyncRecordStatusEnum.SUCCESS.getCode(), recordCaptor.getValue().getStatus());
        assertEquals(1, recordCaptor.getValue().getSavedCount());
        verify(complaintSyncRecordTxService).finishTask(eq(TASK_ID),
                eq(ComplaintSyncStatusEnum.SUCCESS.getCode()), eq(1), eq(1), eq(0), eq(0), eq(1), eq(1),
                anyLong(), isNull());
    }

    @Test
    @DisplayName("回调单笔任务: 通道侧投诉单不存在时记跳过")
    void execute_callbackSkipsWhenComplaintMissing() {
        mockSingleComplaintSync("CMP-404");
        when(complaintService.syncOne(any(), any(), any(), any(), any(), any())).thenReturn(false);

        complaintSyncService.execute(TASK_ID);

        ArgumentCaptor<PayComplaintSyncRecord> recordCaptor = ArgumentCaptor.forClass(PayComplaintSyncRecord.class);
        verify(complaintSyncRecordTxService).saveRecord(recordCaptor.capture());
        assertEquals(ComplaintSyncRecordStatusEnum.SKIPPED.getCode(), recordCaptor.getValue().getStatus());
        assertEquals(0, recordCaptor.getValue().getSavedCount());
        assertEquals("通道侧投诉单不存在", recordCaptor.getValue().getErrorMsg());
        verify(complaintSyncRecordTxService).finishTask(eq(TASK_ID),
                eq(ComplaintSyncStatusEnum.SKIPPED.getCode()), eq(1), eq(0), eq(0), eq(1), eq(0), eq(0),
                anyLong(), eq("单笔投诉同步未落库"));
    }

    @Test
    @DisplayName("回调单笔任务: 单笔回查异常落失败明细")
    void execute_callbackFailedWhenSyncOneThrows() {
        mockSingleComplaintSync("CMP-500");
        when(complaintService.syncOne(any(), any(), any(), any(), any(), any()))
                .thenThrow(new IllegalStateException("凭证未配置"));

        complaintSyncService.execute(TASK_ID);

        ArgumentCaptor<PayComplaintSyncRecord> recordCaptor = ArgumentCaptor.forClass(PayComplaintSyncRecord.class);
        verify(complaintSyncRecordTxService).saveRecord(recordCaptor.capture());
        assertEquals(ComplaintSyncRecordStatusEnum.FAILED.getCode(), recordCaptor.getValue().getStatus());
        assertEquals("凭证未配置", recordCaptor.getValue().getErrorMsg());
        verify(complaintSyncRecordTxService).finishTask(eq(TASK_ID),
                eq(ComplaintSyncStatusEnum.FAILED.getCode()), eq(1), eq(0), eq(1), eq(0), eq(0), eq(0),
                anyLong(), isNull());
    }

    @Test
    @DisplayName("部分失败: 任务置部分成功, 失败商户落失败明细并保留异常信息")
    void execute_partialWhenSingleMerchantFails() {
        String channel = ProductEnum.WECHAT_PAY.getChannel();
        String product = ProductEnum.WECHAT_PAY.getCode();
        when(channelStrategy.getPlatforms()).thenReturn(Set.of(ComplaintPlatformEnum.WECHAT));
        strategyFactoryMock.when(() -> ComplaintStrategyFactory.findOptionally(channel))
                .thenReturn(Optional.of(channelStrategy));
        mockLockAcquired();
        when(payComplaintSyncTaskManager.findById(TASK_ID)).thenReturn(Optional.of(task()));
        when(channelMerchantManager.findAllEnabledNotTenant()).thenReturn(List.of(
                merchant(MCH_NO, product, CHANNEL_MCH_NO),
                merchant("M0002", product, "WECHAT002")));
        mockRunAsExecutesSupplier();
        when(complaintService.syncComplaints(any(), any(), any(), any(), any(), any(), anyBoolean()))
                .thenAnswer(invocation -> {
                    if (CHANNEL_MCH_NO.equals(invocation.getArgument(1))) {
                        throw new IllegalStateException("模拟通道异常");
                    }
                    return 1;
                });

        complaintSyncService.execute(TASK_ID);

        ArgumentCaptor<PayComplaintSyncRecord> recordCaptor = ArgumentCaptor.forClass(PayComplaintSyncRecord.class);
        verify(complaintSyncRecordTxService, times(2)).saveRecord(recordCaptor.capture());
        List<PayComplaintSyncRecord> records = recordCaptor.getAllValues();
        assertEquals(ComplaintSyncRecordStatusEnum.FAILED.getCode(), records.get(0).getStatus(),
                "首个商户异常须落失败明细");
        assertEquals("模拟通道异常", records.get(0).getErrorMsg(), "失败明细须保留异常原文");
        assertEquals(ComplaintSyncRecordStatusEnum.SUCCESS.getCode(), records.get(1).getStatus(),
                "第二个商户仍须继续同步");

        verify(complaintSyncRecordTxService).finishTask(eq(TASK_ID),
                eq(ComplaintSyncStatusEnum.PARTIAL.getCode()), eq(2), eq(1), eq(1), eq(0), eq(1), eq(1),
                anyLong(), isNull());
    }

    @Test
    @DisplayName("全部失败: 任务置失败")
    void execute_failedWhenAllMerchantsFail() {
        String channel = ProductEnum.WECHAT_PAY.getChannel();
        String product = ProductEnum.WECHAT_PAY.getCode();
        when(channelStrategy.getPlatforms()).thenReturn(Set.of(ComplaintPlatformEnum.WECHAT));
        strategyFactoryMock.when(() -> ComplaintStrategyFactory.findOptionally(channel))
                .thenReturn(Optional.of(channelStrategy));
        mockLockAcquired();
        when(payComplaintSyncTaskManager.findById(TASK_ID)).thenReturn(Optional.of(task()));
        when(channelMerchantManager.findAllEnabledNotTenant())
                .thenReturn(List.of(merchant(MCH_NO, product, CHANNEL_MCH_NO)));
        mockRunAsExecutesSupplier();
        when(complaintService.syncComplaints(any(), any(), any(), any(), any(), any(), anyBoolean()))
                .thenThrow(new IllegalStateException("凭证未配置"));

        complaintSyncService.execute(TASK_ID);

        verify(complaintSyncRecordTxService).finishTask(eq(TASK_ID),
                eq(ComplaintSyncStatusEnum.FAILED.getCode()), eq(1), eq(0), eq(1), eq(0), eq(0), eq(0),
                anyLong(), isNull());
    }

    @Test
    @DisplayName("执行过程未预期异常: 任务置失败并记录异常信息")
    void execute_failedWhenUnexpectedError() {
        mockLockAcquired();
        when(payComplaintSyncTaskManager.findById(TASK_ID)).thenThrow(new IllegalStateException("任务读取异常"));

        complaintSyncService.execute(TASK_ID);

        verify(complaintSyncRecordTxService).finishTask(eq(TASK_ID),
                eq(ComplaintSyncStatusEnum.FAILED.getCode()), eq(0), eq(0), eq(0), eq(0), eq(0), eq(0),
                isNull(), eq("任务读取异常"));
    }

    @Test
    @DisplayName("通道未接入投诉能力: 只计入跳过数不落明细, 任务整体置跳过")
    void execute_skipsMerchantWithoutComplaintCapability() {
        String channel = ProductEnum.UNION_PAY.getChannel();
        when(channelStrategy.getPlatforms()).thenReturn(Set.of());
        strategyFactoryMock.when(() -> ComplaintStrategyFactory.findOptionally(channel))
                .thenReturn(Optional.of(channelStrategy));
        mockLockAcquired();
        when(payComplaintSyncTaskManager.findById(TASK_ID)).thenReturn(Optional.of(task()));
        when(channelMerchantManager.findAllEnabledNotTenant())
                .thenReturn(List.of(merchant(MCH_NO, ProductEnum.UNION_PAY.getCode(), "UNION001")));

        complaintSyncService.execute(TASK_ID);

        // 不支持投诉的通道只计入跳过数, 不再落无信息量的 SKIPPED 明细
        verify(complaintSyncRecordTxService, never()).saveRecord(any(PayComplaintSyncRecord.class));
        verifyNoInteractions(complaintService);
        verify(complaintSyncRecordTxService).finishTask(eq(TASK_ID),
                eq(ComplaintSyncStatusEnum.SKIPPED.getCode()), eq(1), eq(0), eq(0), eq(1), eq(0), eq(0),
                anyLong(), eq("无可同步通道商户"));
    }

    /// 手动触发只建任务返回ID(不执行)
    @Test
    @DisplayName("手动触发: 建 MANUAL 任务快照参数并返回任务ID")
    void createManualTask_snapshotsParams() {
        ArgumentCaptor<PayComplaintSyncTask> taskCaptor = ArgumentCaptor.forClass(PayComplaintSyncTask.class);
        when(complaintSyncRecordTxService.createTask(taskCaptor.capture())).thenAnswer(invocation -> {
            PayComplaintSyncTask task = invocation.getArgument(0);
            task.setId(TASK_ID);
            return task;
        });
        // 目标校验前置: 启用渠道商户且微信具备投诉能力
        when(channelStrategy.getPlatforms()).thenReturn(Set.of(ComplaintPlatformEnum.WECHAT));
        strategyFactoryMock.when(() -> ComplaintStrategyFactory.findOptionally(ProductEnum.WECHAT_PAY.getChannel()))
                .thenReturn(Optional.of(channelStrategy));
        when(channelMerchantManager.findAllEnabledNotTenant())
                .thenReturn(List.of(merchant(MCH_NO, ProductEnum.WECHAT_PAY.getCode(), CHANNEL_MCH_NO)));

        Long taskId = complaintSyncService.createManualTask(
                new ComplaintSyncParam()
                        .setMchNo(MCH_NO)
                        .setChannelMchNo(CHANNEL_MCH_NO)
                        .setProduct(ProductEnum.WECHAT_PAY.getCode()),
                "bootx");

        assertEquals(TASK_ID, taskId);
        PayComplaintSyncTask task = taskCaptor.getValue();
        assertEquals(ComplaintSyncTriggerEnum.MANUAL.getCode(), task.getTriggerType());
        assertEquals("bootx", task.getOperator());
        assertEquals(MCH_NO, task.getMchNo());
        assertEquals(CHANNEL_MCH_NO, task.getChannelMchNo());
        assertEquals(ProductEnum.WECHAT_PAY.getCode(), task.getProduct());
        assertEquals(ComplaintSyncStatusEnum.RUNNING.getCode(), task.getStatus());
        assertEquals(7, Duration.between(task.getWindowStart(), task.getWindowEnd()).toDays());
    }

    /// 手动指定通道商户: 目标不存在或未启用时抛业务异常, 不建任务也不占同步锁
    @Test
    @DisplayName("手动指定通道商户: 目标不存在或未启用时抛业务异常, 不建任务")
    void createManualTask_throwsWhenTargetNotFound() {
        when(channelMerchantManager.findAllEnabledNotTenant()).thenReturn(List.of());

        BizInfoException exception = assertThrows(BizInfoException.class, () -> complaintSyncService.createManualTask(
                new ComplaintSyncParam().setMchNo(MCH_NO).setChannelMchNo(CHANNEL_MCH_NO), "bootx"));

        assertEquals("pay.error.complaint.syncTargetNotFound", exception.resolveMessageKey());
        verify(complaintSyncRecordTxService, never()).createTask(any());
    }

    /// 手动指定通道商户: 通道未接入投诉能力(模拟通道无投诉策略)时抛业务异常, 不建任务
    @Test
    @DisplayName("手动指定通道商户: 通道未接入投诉能力时抛业务异常, 不建任务")
    void createManualTask_throwsWhenChannelNotSupported() {
        when(channelMerchantManager.findAllEnabledNotTenant())
                .thenReturn(List.of(merchant(MCH_NO, ProductEnum.MOCK_PAY.getCode(), CHANNEL_MCH_NO)));
        strategyFactoryMock.when(() -> ComplaintStrategyFactory.findOptionally(ProductEnum.MOCK_PAY.getChannel()))
                .thenReturn(Optional.empty());

        BizInfoException exception = assertThrows(BizInfoException.class, () -> complaintSyncService.createManualTask(
                new ComplaintSyncParam().setMchNo(MCH_NO).setChannelMchNo(CHANNEL_MCH_NO), "bootx"));

        assertEquals("pay.error.complaint.channelNotSupported", exception.resolveMessageKey());
        verify(complaintSyncRecordTxService, never()).createTask(any());
    }

    /// 手动指定通道商户: 微信直连且具备投诉能力时校验通过, 正常建任务
    @Test
    @DisplayName("手动指定通道商户: 微信直连且具备投诉能力时正常建任务")
    void createManualTask_createsTaskWhenTargetSupported() {
        when(channelStrategy.getPlatforms()).thenReturn(Set.of(ComplaintPlatformEnum.WECHAT));
        strategyFactoryMock.when(() -> ComplaintStrategyFactory.findOptionally(ProductEnum.WECHAT_PAY.getChannel()))
                .thenReturn(Optional.of(channelStrategy));
        when(channelMerchantManager.findAllEnabledNotTenant())
                .thenReturn(List.of(merchant(MCH_NO, ProductEnum.WECHAT_PAY.getCode(), CHANNEL_MCH_NO)));
        mockCreateTaskReturnsId();

        Long taskId = complaintSyncService.createManualTask(
                new ComplaintSyncParam().setMchNo(MCH_NO).setChannelMchNo(CHANNEL_MCH_NO), "bootx");

        assertEquals(TASK_ID, taskId);
        verify(complaintSyncRecordTxService, times(1)).createTask(any());
    }

    /// 投诉回调: 建 CALLBACK 任务并快照通道投诉单号
    @Test
    @DisplayName("投诉回调: 建 CALLBACK 任务并快照通道投诉单号")
    void createCallbackTask_snapshotsComplaintId() {
        ArgumentCaptor<PayComplaintSyncTask> taskCaptor = ArgumentCaptor.forClass(PayComplaintSyncTask.class);
        when(complaintSyncRecordTxService.createTask(taskCaptor.capture())).thenAnswer(invocation -> {
            PayComplaintSyncTask task = invocation.getArgument(0);
            task.setId(TASK_ID);
            return task;
        });

        Long taskId = complaintSyncService.createCallbackTask(
                new ComplaintSyncParam().setMchNo(MCH_NO).setChannelMchNo(CHANNEL_MCH_NO)
                        .setChannel(ProductEnum.WECHAT_PAY.getChannel()),
                "wechat-callback", "CMP-1001");

        assertEquals(TASK_ID, taskId);
        PayComplaintSyncTask task = taskCaptor.getValue();
        assertEquals(ComplaintSyncTriggerEnum.CALLBACK.getCode(), task.getTriggerType());
        assertEquals("wechat-callback", task.getOperator());
        assertEquals("CMP-1001", task.getChannelComplaintId());
        // 单笔回查不依赖窗口, 窗口字段仅作兜底与台账展示
        assertEquals(7, Duration.between(task.getWindowStart(), task.getWindowEnd()).toDays());
    }

    /// 定时深度补拉: 建 AUTO_DEEP 任务, 窗口覆盖 30 个自然日(29 天差值, 避开微信 30 天跨度边界)
    @Test
    @DisplayName("定时深度补拉: 建 AUTO_DEEP 任务, 窗口为 29 天差值")
    void deepSyncAll_buildsDeepWindowTask() {
        ArgumentCaptor<PayComplaintSyncTask> taskCaptor = ArgumentCaptor.forClass(PayComplaintSyncTask.class);
        when(complaintSyncRecordTxService.createTask(taskCaptor.capture())).thenAnswer(invocation -> {
            PayComplaintSyncTask task = invocation.getArgument(0);
            task.setId(TASK_ID);
            return task;
        });
        when(lockProvider.lock(any(LockConfiguration.class))).thenReturn(Optional.empty());

        complaintSyncService.deepSyncAll();

        PayComplaintSyncTask task = taskCaptor.getValue();
        assertEquals(ComplaintSyncTriggerEnum.AUTO_DEEP.getCode(), task.getTriggerType());
        assertEquals(ComplaintSyncStatusEnum.RUNNING.getCode(), task.getStatus());
        assertEquals(29, Duration.between(task.getWindowStart(), task.getWindowEnd()).toDays(),
                "深度补拉窗口须为 29 天差值(覆盖 30 个自然日)");
        verify(complaintSyncRecordTxService).markSkipped(eq(TASK_ID), anyString());
    }

    /// 按明细重试: 明细不存在抛业务异常
    @Test
    @DisplayName("按明细重试: 明细不存在抛业务异常")
    void createRetryTask_throwsWhenRecordMissing() {
        when(payComplaintSyncRecordManager.findById(9L)).thenReturn(Optional.empty());

        assertThrows(DataNotExistException.class, () -> complaintSyncService.createRetryTask(9L, "bootx"));
    }

    /// 按明细重试: 沿用原任务窗口, 深度补拉失败重试不退化为 7 天
    @Test
    @DisplayName("按明细重试: 沿用原任务窗口")
    void createRetryTask_preservesOriginWindow() {
        long originTaskId = 99L;
        PayComplaintSyncRecord record = new PayComplaintSyncRecord()
                .setTaskId(originTaskId)
                .setMchNo(MCH_NO)
                .setChannelMchNo(CHANNEL_MCH_NO)
                .setChannel(ProductEnum.WECHAT_PAY.getChannel())
                .setProduct(ProductEnum.WECHAT_PAY.getCode());
        when(payComplaintSyncRecordManager.findById(9L)).thenReturn(Optional.of(record));

        OffsetDateTime originEnd = OffsetDateTime.now();
        OffsetDateTime originStart = originEnd.minusDays(29);
        PayComplaintSyncTask origin = new PayComplaintSyncTask()
                .setWindowStart(originStart)
                .setWindowEnd(originEnd)
                .setChannelComplaintId("CMP-1001");
        origin.setId(originTaskId);
        when(payComplaintSyncTaskManager.findById(originTaskId)).thenReturn(Optional.of(origin));

        ArgumentCaptor<PayComplaintSyncTask> taskCaptor = ArgumentCaptor.forClass(PayComplaintSyncTask.class);
        when(complaintSyncRecordTxService.createTask(taskCaptor.capture())).thenAnswer(invocation -> {
            PayComplaintSyncTask task = invocation.getArgument(0);
            task.setId(TASK_ID);
            return task;
        });

        Long taskId = complaintSyncService.createRetryTask(9L, "bootx");

        assertEquals(TASK_ID, taskId);
        PayComplaintSyncTask task = taskCaptor.getValue();
        assertEquals(ComplaintSyncTriggerEnum.MANUAL.getCode(), task.getTriggerType());
        assertEquals(originStart, task.getWindowStart(), "重试须沿用原任务窗口起点");
        assertEquals(originEnd, task.getWindowEnd(), "重试须沿用原任务窗口终点");
        assertEquals("CMP-1001", task.getChannelComplaintId(), "回调单笔任务重试须保留投诉单号");
    }

    /// 让 mock 的 [LockProvider] 返回可用锁, 走真实 DefaultLockingTaskExecutor 执行任务
    private void mockLockAcquired() {
        when(lockProvider.lock(any(LockConfiguration.class))).thenReturn(Optional.of(simpleLock));
    }

    /// 让 mock 的 [ComplaintSyncRecordTxService#createTask] 回填主键
    private void mockCreateTaskReturnsId() {
        when(complaintSyncRecordTxService.createTask(any())).thenAnswer(invocation -> {
            PayComplaintSyncTask task = invocation.getArgument(0);
            task.setId(TASK_ID);
            return task;
        });
    }

    /// 让 mock 的 [PaymentContext#runAs] 直接执行传入的 Supplier, 模拟真实作用域执行
    @SuppressWarnings("unchecked")
    private void mockRunAsExecutesSupplier() {
        when(paymentContext.runAs(any(Supplier.class))).thenAnswer(invocation -> {
            // 窗口同步返回 Integer, 单笔回查返回 Boolean, 统一按通配 Supplier 执行避免类型擦除后的强转
            Supplier<?> supplier = invocation.getArgument(0);
            return supplier.get();
        });
    }

    /// 构造回调单笔任务(带通道投诉单号)
    private PayComplaintSyncTask callbackTask(String channelComplaintId) {
        PayComplaintSyncTask task = task();
        task.setTriggerType(ComplaintSyncTriggerEnum.CALLBACK.getCode());
        task.setChannelComplaintId(channelComplaintId);
        return task;
    }

    /// 回调单笔任务公共 stub: 微信单平台具备 SYNC_ONE, 任务带通道投诉单号, 仅一个渠道商户
    private void mockSingleComplaintSync(String channelComplaintId) {
        when(channelStrategy.getPlatforms()).thenReturn(Set.of(ComplaintPlatformEnum.WECHAT));
        when(channelStrategy.hasAbility(ComplaintPlatformEnum.WECHAT, ComplaintAbility.SYNC_ONE)).thenReturn(true);
        strategyFactoryMock.when(() -> ComplaintStrategyFactory.findOptionally(ProductEnum.WECHAT_PAY.getChannel()))
                .thenReturn(Optional.of(channelStrategy));
        mockLockAcquired();
        when(payComplaintSyncTaskManager.findById(TASK_ID)).thenReturn(Optional.of(callbackTask(channelComplaintId)));
        when(channelMerchantManager.findAllEnabledNotTenant()).thenReturn(List.of(
                merchant(MCH_NO, ProductEnum.WECHAT_PAY.getCode(), CHANNEL_MCH_NO)));
        mockRunAsExecutesSupplier();
    }

    /// 构造 RUNNING 态任务(近 7 天窗口)
    private PayComplaintSyncTask task() {
        OffsetDateTime end = OffsetDateTime.now();
        PayComplaintSyncTask task = new PayComplaintSyncTask()
                .setTriggerType(ComplaintSyncTriggerEnum.AUTO.getCode())
                .setStatus(ComplaintSyncStatusEnum.RUNNING.getCode())
                .setWindowStart(end.minusDays(7))
                .setWindowEnd(end)
                .setStartTime(end);
        task.setId(TASK_ID);
        return task;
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
