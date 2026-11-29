package cn.daxpay.open.payment.trade.complaint.service;

import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.merchant.dao.channel.ChannelMerchantManager;
import cn.daxpay.open.payment.merchant.entity.channel.ChannelMerchant;
import cn.daxpay.open.payment.strategy.complaint.AbsComplaintStrategy;
import cn.daxpay.open.payment.strategy.complaint.ComplaintAbility;
import cn.daxpay.open.payment.strategy.complaint.ComplaintStrategyFactory;
import cn.daxpay.open.payment.trade.complaint.dao.PayComplaintManager;
import cn.daxpay.open.payment.trade.complaint.dao.PayComplaintSyncRecordManager;
import cn.daxpay.open.payment.trade.complaint.dao.PayComplaintSyncTaskManager;
import cn.daxpay.open.payment.trade.complaint.entity.PayComplaint;
import cn.daxpay.open.payment.trade.complaint.entity.PayComplaintSyncRecord;
import cn.daxpay.open.payment.trade.complaint.entity.PayComplaintSyncTask;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintPlatformEnum;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintSyncRecordStatusEnum;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintSyncStatusEnum;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintSyncTriggerEnum;
import cn.daxpay.open.payment.trade.complaint.param.ComplaintSyncParam;
import cn.daxpay.open.payment.trade.complaint.param.ComplaintSyncTaskQuery;
import cn.daxpay.open.payment.trade.complaint.result.ComplaintSyncCandidateResult;
import cn.daxpay.open.payment.trade.complaint.result.ComplaintSyncRecordResult;
import cn.daxpay.open.payment.trade.complaint.result.ComplaintSyncTaskResult;
import cn.daxpay.open.platform.common.mybatisplus.util.MpUtil;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.core.DefaultLockingTaskExecutor;
import net.javacrumbs.shedlock.core.LockConfiguration;
import net.javacrumbs.shedlock.core.LockProvider;
import net.javacrumbs.shedlock.core.LockingTaskExecutor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/// # 投诉同步编排服务
///
/// 定时轮询与运营端手动触发共用同一套台账化编排: 每次触发先建一条 [PayComplaintSyncTask],
/// 再按任务参数过滤启用的渠道商户逐个同步, 每个渠道商户落一条 [PayComplaintSyncRecord]。
/// 任务创建与执行分离——手动触发只写一行任务即返回, 执行走异步线程, 锁冲突时任务置 SKIPPED
/// 而不是静默丢弃, 运营端可按失败明细重试。
///
/// 投诉时效约束为天级(支付宝 72 小时), 同步窗口固定拉近 7 天覆盖漏拉, 落库幂等不重复。
/// 调用线程可能无 HTTP 上下文(定时/异步), 逐商户经 [PaymentContext#runAs] 装载租户身份后同步
/// (落库读写依赖租户隔离); 单个渠道商户失败不阻断整批。
///
/// 并发控制: 定时与手动触发共用 `lock:complaintSync:sync` 分布式锁(Redis), 由 [LockingTaskExecutor]
/// 显式尝试获取(不再使用 @SchedulerLock, 否则手动触发会自己和自己抢锁)。锁实现由
/// [LockProvider] 注入后在本类内构造 executor, 不改动公共 ShedLockConfiguration。
@Slf4j
@Service
public class ComplaintSyncService {

    /// 同步锁名(定时与手动触发共用)
    private static final String LOCK_NAME = "lock:complaintSync:sync";

    /// 锁最长持有时间(单轮全量同步的上限)
    private static final Duration LOCK_AT_MOST_FOR = Duration.ofMinutes(25);

    /// 锁最短持有时间: 0 表示任务结束立即释放
    ///
    /// 定时轮询间隔 30 分钟, 不存在相邻触发抖动; 若保留最小持有时间, 手动触发在上一次任务
    /// 结束后 30 秒内重试会被误判为"已有同步任务执行中"而跳过, 运营端表现为点了没反应。
    private static final Duration LOCK_AT_LEAST_FOR = Duration.ZERO;

    /// 轮询时间窗: 投诉为低频事件, 固定拉近 7 天覆盖漏推(幂等键保证不重复)
    private static final int SYNC_WINDOW_DAYS = 7;

    /// error_msg 列长度上限(varchar(500))
    private static final int ERROR_MSG_MAX_LENGTH = 500;

    /// 未完结单单轮刷新上限(投诉为低频事件, 单批足够覆盖; 超出部分下一轮继续)
    private static final int REFRESH_BATCH_SIZE = 100;

    private final ChannelMerchantManager channelMerchantManager;
    private final ComplaintService complaintService;
    private final PayComplaintManager payComplaintManager;
    private final PaymentContext paymentContext;
    private final PayComplaintSyncTaskManager payComplaintSyncTaskManager;
    private final PayComplaintSyncRecordManager payComplaintSyncRecordManager;
    private final ComplaintSyncRecordTxService complaintSyncRecordTxService;
    private final LockingTaskExecutor lockingTaskExecutor;

    /// 锁执行器由分布式锁提供方构造(工程内无公共 LockingTaskExecutor Bean, 在领域内自持更内聚)
    public ComplaintSyncService(ChannelMerchantManager channelMerchantManager,
                                ComplaintService complaintService,
                                PayComplaintManager payComplaintManager,
                                PaymentContext paymentContext,
                                PayComplaintSyncTaskManager payComplaintSyncTaskManager,
                                PayComplaintSyncRecordManager payComplaintSyncRecordManager,
                                ComplaintSyncRecordTxService complaintSyncRecordTxService,
                                LockProvider lockProvider) {
        this.channelMerchantManager = channelMerchantManager;
        this.complaintService = complaintService;
        this.payComplaintManager = payComplaintManager;
        this.paymentContext = paymentContext;
        this.payComplaintSyncTaskManager = payComplaintSyncTaskManager;
        this.payComplaintSyncRecordManager = payComplaintSyncRecordManager;
        this.complaintSyncRecordTxService = complaintSyncRecordTxService;
        this.lockingTaskExecutor = new DefaultLockingTaskExecutor(lockProvider);
    }

    // ==================== 触发入口 ====================

    /// 定时全量同步入口: 建 AUTO 任务后立即执行(锁在同一执行方法内)
    public void syncAll() {
        PayComplaintSyncTask task = buildTask(ComplaintSyncTriggerEnum.AUTO, null, new ComplaintSyncParam());
        complaintSyncRecordTxService.createTask(task);
        execute(task.getId());
    }

    // ==================== 未完结单刷新 ====================

    /// 未完结单定向刷新: 对待处理/处理中的投诉按通道投诉单号回查单笔并落库
    ///
    /// 列表轮询按投诉时间过滤, 超过时间窗的历史投诉状态变更拉不到; 本方法按单笔详情回查补齐,
    /// 与投诉回调互为兜底。通道未实现 [ComplaintAbility#SYNC_ONE] 时跳过, 单条失败不影响其余。
    public void refreshUnfinished() {
        List<PayComplaint> complaints = payComplaintManager.findUnfinished(REFRESH_BATCH_SIZE);
        if (complaints.isEmpty()) {
            return;
        }
        log.info("未完结投诉刷新开始: 候选 {} 条", complaints.size());
        // 通道 → 是否具备单笔回查能力(同通道只探测一次)
        Map<String, Boolean> abilityCache = new HashMap<>();
        int success = 0;
        int skip = 0;
        int fail = 0;
        for (PayComplaint complaint : complaints) {
            String channel = complaint.getChannel();
            ComplaintPlatformEnum platform = ComplaintPlatformEnum.findByCodeOrNull(complaint.getPlatform());
            boolean supported = platform != null && abilityCache.computeIfAbsent(channel,
                    c -> ComplaintStrategyFactory.findOptionally(c)
                            .map(strategy -> strategy.hasAbility(platform, ComplaintAbility.SYNC_ONE))
                            .orElse(false));
            if (!supported) {
                skip++;
                continue;
            }
            try {
                paymentContext.runAs(() -> {
                    paymentContext.setMchNo(complaint.getMchNo());
                    complaintService.syncOne(complaint.getMchNo(), complaint.getChannelMchNo(),
                            complaint.getProduct(), channel, complaint.getPlatform(),
                            complaint.getChannelComplaintId());
                    return null;
                });
                success++;
            } catch (Exception e) {
                fail++;
                log.warn("未完结投诉刷新失败: complaintNo={}, channel={}, channelComplaintId={}",
                        complaint.getComplaintNo(), channel, complaint.getChannelComplaintId(), e);
            }
        }
        log.info("未完结投诉刷新完成: 成功 {} / 失败 {} / 跳过 {}", success, fail, skip);
    }

    /// 运营端手动触发: 只建任务返回ID(毫秒级), 实际执行由调用方再调 [#executeAsync]
    public Long createManualTask(ComplaintSyncParam param, String operator) {
        ComplaintSyncParam safeParam = param == null ? new ComplaintSyncParam() : param;
        PayComplaintSyncTask task = buildTask(ComplaintSyncTriggerEnum.MANUAL, operator, safeParam);
        return complaintSyncRecordTxService.createTask(task).getId();
    }

    /// 投诉回调触发: 只建任务返回ID, 实际执行由调用方再调 [#executeAsync]
    ///
    /// 回调是"薄通知"(仅投诉单号+动作类型), 这里按商户/渠道商户定向触发一次窗口同步,
    /// 数据仍由通道查询接口拉取并幂等落库。
    public Long createCallbackTask(ComplaintSyncParam param, String operator) {
        ComplaintSyncParam safeParam = param == null ? new ComplaintSyncParam() : param;
        PayComplaintSyncTask task = buildTask(ComplaintSyncTriggerEnum.CALLBACK, operator, safeParam);
        return complaintSyncRecordTxService.createTask(task).getId();
    }

    /// 按失败明细重试: 复用明细的商户/通道/产品参数建 MANUAL 任务
    ///
    /// @param recordId 明细ID(不存在时抛业务异常)
    /// @param operator 操作人
    /// @return 新建任务ID
    public Long createRetryTask(Long recordId, String operator) {
        // 同步明细不存在
        PayComplaintSyncRecord record = payComplaintSyncRecordManager.findById(recordId)
                .orElseThrow(DataNotExistException::new);
        ComplaintSyncParam param = new ComplaintSyncParam()
                .setMchNo(record.getMchNo())
                .setChannelMchNo(record.getChannelMchNo())
                .setChannel(record.getChannel())
                .setProduct(record.getProduct());
        PayComplaintSyncTask task = buildTask(ComplaintSyncTriggerEnum.MANUAL, operator, param);
        return complaintSyncRecordTxService.createTask(task).getId();
    }

    /// 异步执行任务(供运营端手动触发; 必须由外部 Bean 调用 @Async 才生效)
    @Async
    public void executeAsync(Long taskId) {
        execute(taskId);
    }

    // ==================== 任务查询 ====================

    /// 任务分页(管理端)
    public PageResult<ComplaintSyncTaskResult> page(PageParam pageParam, ComplaintSyncTaskQuery query) {
        PageResult<ComplaintSyncTaskResult> pageResult =
                MpUtil.toPageResult(payComplaintSyncTaskManager.page(pageParam, query));
        this.fillTaskMerchantNames(pageResult.getRecords());
        return pageResult;
    }

    /// 任务详情(管理端)
    public ComplaintSyncTaskResult findTaskById(Long id) {
        // 同步任务不存在
        ComplaintSyncTaskResult result = payComplaintSyncTaskManager.findById(id)
                .orElseThrow(DataNotExistException::new)
                .toResult();
        this.fillTaskMerchantNames(List.of(result));
        return result;
    }

    /// 任务明细列表(按执行顺序升序)
    public List<ComplaintSyncRecordResult> listRecords(Long taskId) {
        List<ComplaintSyncRecordResult> results = payComplaintSyncRecordManager.findByTaskId(taskId).stream()
                .map(PayComplaintSyncRecord::toResult)
                .toList();
        this.fillRecordMerchantNames(results);
        return results;
    }

    /// 回填任务台账的通道商户名称(批量查询, 已删除商户保持为空由前端回退号码)
    private void fillTaskMerchantNames(List<ComplaintSyncTaskResult> results) {
        Map<String, String> nameMap = this.queryMerchantNames(results.stream()
                .map(ComplaintSyncTaskResult::getChannelMchNo)
                .toList());
        results.forEach(result -> result.setChannelMerchantName(nameMap.get(result.getChannelMchNo())));
    }

    /// 回填明细台账的通道商户名称(同上)
    private void fillRecordMerchantNames(List<ComplaintSyncRecordResult> results) {
        Map<String, String> nameMap = this.queryMerchantNames(results.stream()
                .map(ComplaintSyncRecordResult::getChannelMchNo)
                .toList());
        results.forEach(result -> result.setChannelMerchantName(nameMap.get(result.getChannelMchNo())));
    }

    /// 通道商户号 → 名称(跨租户批量查询, 空白号码与已删除商户不入映射)
    private Map<String, String> queryMerchantNames(List<String> channelMchNos) {
        List<String> validNos = channelMchNos.stream()
                .filter(StrUtil::isNotBlank)
                .distinct()
                .toList();
        if (validNos.isEmpty()) {
            return Map.of();
        }
        return channelMerchantManager.findByChannelMchNoInNotTenant(validNos).stream()
                .filter(merchant -> StrUtil.isNotBlank(merchant.getChannelMerchantName()))
                .collect(Collectors.toMap(ChannelMerchant::getChannelMchNo,
                        ChannelMerchant::getChannelMerchantName, (a, b) -> a));
    }

    /// 手动触发的渠道商户下拉候选(启用渠道商户, 产品未登记无法推导通道或通道未接入投诉能力的不返回)
    public List<ComplaintSyncCandidateResult> listCandidates() {
        // 通道 → 是否具备投诉能力缓存(同通道大量通道商户只探测一次)
        Map<String, Boolean> complaintChannelCache = new HashMap<>();
        return channelMerchantManager.findAllEnabledNotTenant().stream()
                .filter(merchant -> ProductEnum.findByCodeOrNull(merchant.getProduct()) != null)
                .filter(merchant -> {
                    String channel = resolveChannel(merchant.getProduct());
                    return channel != null && complaintSupported(channel, complaintChannelCache);
                })
                .map(merchant -> new ComplaintSyncCandidateResult()
                        .setMchNo(merchant.getMchNo())
                        .setChannelMchNo(merchant.getChannelMchNo())
                        .setChannelMerchantName(merchant.getChannelMerchantName())
                        .setChannel(resolveChannel(merchant.getProduct()))
                        .setProduct(merchant.getProduct()))
                .toList();
    }

    // ==================== 执行编排 ====================

    /// 任务执行核心: 显式抢锁, 拿不到锁把任务置 SKIPPED 后正常返回(不抛异常)
    public void execute(Long taskId) {
        LockConfiguration lockConfig = new LockConfiguration(
                Instant.now(), this.resolveLockName(taskId), LOCK_AT_MOST_FOR, LOCK_AT_LEAST_FOR);
        try {
            LockingTaskExecutor.TaskResult<Void> result = lockingTaskExecutor.executeWithLock(() -> {
                // 锁执行器会吞掉回调异常(不向外抛), 必须在回调内自行兜底把任务收尾为 FAILED
                try {
                    doExecute(taskId);
                } catch (Throwable e) {
                    log.error("投诉同步任务执行异常: taskId={}, error={}", taskId, e.getMessage(), e);
                    complaintSyncRecordTxService.finishTask(taskId, ComplaintSyncStatusEnum.FAILED.getCode(),
                            0, 0, 0, 0, 0, 0, null, e.getMessage());
                }
                return null;
            }, lockConfig);
            if (!result.wasExecuted()) {
                log.info("投诉同步任务未获取到锁, 置跳过: taskId={}", taskId);
                complaintSyncRecordTxService.markSkipped(taskId, "已有同步任务执行中");
            }
        } catch (Throwable e) {
            // 抢锁本身异常: 任务置 FAILED, 已落库的明细保留(每个商户写入走独立事务)
            log.error("投诉同步任务执行异常: taskId={}, error={}", taskId, e.getMessage(), e);
            complaintSyncRecordTxService.finishTask(taskId, ComplaintSyncStatusEnum.FAILED.getCode(),
                    0, 0, 0, 0, 0, 0, null, e.getMessage());
        }
    }

    /// 解析锁名: 回调任务按商户+渠道商户独立加锁(可与全量轮询并行), 其余共用全局锁
    ///
    /// 回调追求时效, 若复用全局锁会在 30 分钟轮询执行期间被置 SKIPPED, 等于丢掉本次通知;
    /// 单商户定向同步与全量同步并发写同一投诉单时, 幂等键与单条异常隔离保证收敛。
    private String resolveLockName(Long taskId) {
        try {
            PayComplaintSyncTask task = payComplaintSyncTaskManager.findById(taskId).orElse(null);
            if (task != null
                    && ComplaintSyncTriggerEnum.CALLBACK.getCode().equals(task.getTriggerType())
                    && StrUtil.isNotBlank(task.getMchNo())
                    && StrUtil.isNotBlank(task.getChannelMchNo())) {
                return LOCK_NAME + ":" + task.getMchNo() + ":" + task.getChannelMchNo();
            }
        } catch (Exception e) {
            // 任务读取失败时退回全局锁, 由 doExecute 的统一异常分支把任务收尾为 FAILED
            log.warn("投诉同步任务读取失败, 使用全局锁: taskId={}", taskId, e);
        }
        return LOCK_NAME;
    }

    /// 实际执行: 按任务参数过滤渠道商户, 逐商户经租户上下文同步并落明细, 最后汇总任务状态
    private void doExecute(Long taskId) {
        PayComplaintSyncTask task = payComplaintSyncTaskManager.findById(taskId).orElse(null);
        if (task == null) {
            log.warn("投诉同步任务不存在, 跳过执行: taskId={}", taskId);
            return;
        }
        List<ChannelMerchant> merchants = filterMerchants(task);
        int totalCount = merchants.size();
        if (totalCount == 0) {
            complaintSyncRecordTxService.finishTask(taskId, ComplaintSyncStatusEnum.SKIPPED.getCode(),
                    0, 0, 0, 0, 0, 0, 0L, "无匹配通道商户");
            return;
        }
        log.info("投诉同步任务开始: taskId={}, 匹配渠道商户 {} 个", taskId, totalCount);
        // 通道 → 是否具备投诉能力: 同一通道的大量渠道商户只探测一次, 避免重复扫描 Spring 容器
        Map<String, Boolean> complaintChannelCache = new HashMap<>();
        int successCount = 0;
        int failCount = 0;
        int skipCount = 0;
        int fetchedCount = 0;
        int savedCount = 0;
        for (ChannelMerchant merchant : merchants) {
            // 产品未登记时无法推导通道, 该商户无法同步也不落明细(明细列要求通道非空)
            String channel = resolveChannel(merchant.getProduct());
            if (channel == null) {
                skipCount++;
                continue;
            }
            if (!complaintSupported(channel, complaintChannelCache)) {
                // 通道未接入投诉能力: 只计入跳过数不落明细, 避免每轮为大量通道商户写无信息量的台账
                skipCount++;
                continue;
            }
            long begin = System.currentTimeMillis();
            try {
                int count = paymentContext.runAs(() -> {
                    paymentContext.setMchNo(merchant.getMchNo());
                    return complaintService.syncComplaints(merchant.getMchNo(), merchant.getChannelMchNo(),
                            merchant.getProduct(), channel, task.getWindowStart(), task.getWindowEnd());
                });
                saveRecord(taskId, merchant, channel, ComplaintSyncRecordStatusEnum.SUCCESS,
                        count, System.currentTimeMillis() - begin, null);
                successCount++;
                // 现有同步方法只回传落库条数, 拉取条数按同值记录
                fetchedCount += count;
                savedCount += count;
            } catch (Exception e) {
                // 单个渠道商户失败不阻断整批(凭证未配置/通道异常等), 失败原因落明细供重试
                log.warn("投诉同步失败: taskId={}, mchNo={}, channelMchNo={}",
                        taskId, merchant.getMchNo(), merchant.getChannelMchNo(), e);
                saveRecord(taskId, merchant, channel, ComplaintSyncRecordStatusEnum.FAILED, 0,
                        System.currentTimeMillis() - begin, errorMessage(e));
                failCount++;
            }
        }
        ComplaintSyncStatusEnum status = resolveStatus(successCount, failCount);
        Long costMs = Duration.between(task.getStartTime(), OffsetDateTime.now()).toMillis();
        complaintSyncRecordTxService.finishTask(taskId, status.getCode(), totalCount, successCount, failCount,
                skipCount, fetchedCount, savedCount, costMs,
                status == ComplaintSyncStatusEnum.SKIPPED ? "无可同步通道商户" : null);
        log.info("投诉同步任务完成: taskId={}, status={}, 成功 {} / 失败 {} / 跳过 {}, 落库 {} 条",
                taskId, status.getCode(), successCount, failCount, skipCount, savedCount);
    }

    /// 按任务参数快照过滤启用的渠道商户(空字段不参与过滤, 多条件取交集)
    private List<ChannelMerchant> filterMerchants(PayComplaintSyncTask task) {
        return channelMerchantManager.findAllEnabledNotTenant().stream()
                .filter(merchant -> StrUtil.isBlank(task.getMchNo()) || task.getMchNo().equals(merchant.getMchNo()))
                .filter(merchant -> StrUtil.isBlank(task.getChannelMchNo())
                        || task.getChannelMchNo().equals(merchant.getChannelMchNo()))
                .filter(merchant -> StrUtil.isBlank(task.getProduct())
                        || task.getProduct().equals(merchant.getProduct()))
                .filter(merchant -> StrUtil.isBlank(task.getChannel())
                        || task.getChannel().equals(resolveChannel(merchant.getProduct())))
                .toList();
    }

    /// 产品编码推导支付通道(产品未登记返回 null)
    private String resolveChannel(String product) {
        ProductEnum productEnum = ProductEnum.findByCodeOrNull(product);
        return productEnum == null ? null : productEnum.getChannel();
    }

    /// 通道是否具备投诉能力(已注册投诉策略且声明了可接入的投诉平台)
    private boolean complaintSupported(String channel, Map<String, Boolean> cache) {
        return cache.computeIfAbsent(channel, c -> ComplaintStrategyFactory.findOptionally(c)
                .map(strategy -> !strategy.getPlatforms().isEmpty())
                .orElse(false));
    }

    /// 汇总任务状态: 全部跳过为 SKIPPED, 无失败为 SUCCESS, 无成功为 FAILED, 其余 PARTIAL
    private ComplaintSyncStatusEnum resolveStatus(int successCount, int failCount) {
        if (successCount == 0 && failCount == 0) {
            return ComplaintSyncStatusEnum.SKIPPED;
        }
        if (failCount == 0) {
            return ComplaintSyncStatusEnum.SUCCESS;
        }
        if (successCount == 0) {
            return ComplaintSyncStatusEnum.FAILED;
        }
        return ComplaintSyncStatusEnum.PARTIAL;
    }

    /// 落一条渠道商户明细(异常 message 原文截断到列上限)
    private void saveRecord(Long taskId, ChannelMerchant merchant, String channel,
                            ComplaintSyncRecordStatusEnum status, int count, long costMs, String errorMsg) {
        PayComplaintSyncRecord record = new PayComplaintSyncRecord()
                .setTaskId(taskId)
                .setMchNo(merchant.getMchNo())
                .setChannelMchNo(merchant.getChannelMchNo())
                .setChannel(channel)
                .setProduct(merchant.getProduct())
                .setStatus(status.getCode())
                .setFetchedCount(count)
                .setSavedCount(count)
                .setCostMs(costMs)
                .setErrorMsg(truncate(errorMsg));
        complaintSyncRecordTxService.saveRecord(record);
    }

    /// 构造任务实体(参数快照 + 近 7 天窗口 + RUNNING 初始态)
    private PayComplaintSyncTask buildTask(ComplaintSyncTriggerEnum trigger, String operator,
                                           ComplaintSyncParam param) {
        OffsetDateTime end = OffsetDateTime.now();
        OffsetDateTime start = end.minusDays(SYNC_WINDOW_DAYS);
        return new PayComplaintSyncTask()
                .setTriggerType(trigger.getCode())
                .setOperator(StrUtil.blankToDefault(operator, null))
                .setMchNo(StrUtil.blankToDefault(param.getMchNo(), null))
                .setChannelMchNo(StrUtil.blankToDefault(param.getChannelMchNo(), null))
                .setChannel(StrUtil.blankToDefault(param.getChannel(), null))
                .setProduct(StrUtil.blankToDefault(param.getProduct(), null))
                .setWindowStart(start)
                .setWindowEnd(end)
                .setStartTime(end)
                .setStatus(ComplaintSyncStatusEnum.RUNNING.getCode())
                .setTotalCount(0)
                .setSuccessCount(0)
                .setFailCount(0)
                .setSkipCount(0)
                .setFetchedCount(0)
                .setSavedCount(0);
    }

    /// 异常摘要: 优先 message, 空 message 退化为异常类简单名
    private String errorMessage(Exception e) {
        return StrUtil.isBlank(e.getMessage()) ? e.getClass().getSimpleName() : e.getMessage();
    }

    /// 错误信息截断到列长度上限, 空白归一为 null
    private String truncate(String errorMsg) {
        if (StrUtil.isBlank(errorMsg)) {
            return null;
        }
        return errorMsg.length() <= ERROR_MSG_MAX_LENGTH
                ? errorMsg
                : errorMsg.substring(0, ERROR_MSG_MAX_LENGTH);
    }
}
