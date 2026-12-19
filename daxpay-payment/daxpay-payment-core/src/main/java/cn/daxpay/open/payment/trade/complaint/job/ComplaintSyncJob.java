package cn.daxpay.open.payment.trade.complaint.job;

import cn.daxpay.open.payment.trade.complaint.service.ComplaintService;
import cn.daxpay.open.payment.trade.complaint.service.ComplaintSyncService;
import cn.daxpay.open.platform.system.service.job.JobCatalog;
import cn.daxpay.open.platform.system.service.job.JobRunRecorder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/// # 投诉同步定时任务
///
/// 四个职责:
/// - **投诉增量轮询**: 每 30 分钟经 [ComplaintSyncService#syncAll] 拉取近 7 天数据落库。
/// - **深度补拉**: 每日低峰经 [ComplaintSyncService#deepSyncAll] 拉取近 30 个自然日, 覆盖停机/新商户/凭证修复后的历史投诉。
/// - **超时扫描**: 处理时限已过且未完结的投诉置超时标记(运营端列表预警), 逐条 WARN 暴露供监控发现。
/// - **未完结单刷新**: 每小时按单笔详情回查待处理/处理中的投诉, 补齐列表时间窗盲区。
///
/// 全局开关: `daxpay.platform.config.complaint-sync-enabled`(默认 true), 停自动同步(轮询/深扫/超时扫描/未完结刷新),
/// 运营端手动触发同步不受该开关影响。
/// ShedLock 方法必须返回 void(拦截器拒绝锁定返回原始类型的方法); 秒偏移 40s/10s 与交易同步任务错峰。
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "daxpay.platform.config",
        name = "complaint-sync-enabled", havingValue = "true", matchIfMissing = true)
public class ComplaintSyncJob {

    private final ComplaintSyncService complaintSyncService;
    private final ComplaintService complaintService;
    private final JobRunRecorder recorder;

    private static final String SYNC = "complaintSync:sync";
    private static final String DEEP = "complaintSync:deep";

    /// 投诉增量轮询 tick(默认每 30 分钟, 偏移 40s)
    ///
    /// tick 只负责触发; 单个商户是否真正同步由 `ComplaintSyncService` 内的 Redis due 键决定
    /// (未开回调商户按 pollInterval、已开回调商户按 callbackFallbackInterval)。
    /// 分布式锁在 [ComplaintSyncService#execute] 内显式获取, 定时与运营端手动触发共用同一把锁互斥
    @Scheduled(cron = "${daxpay.platform.config.complaint-sync-cron:40 */30 * * * ?}")
    @JobCatalog.ExplicitLock(code = SYNC, lockAtMostFor = "25m")
    public void syncComplaints() {
        complaintSyncService.syncAll(task -> recorder.recordLocked(SYNC, task));
    }

    /// 深度补拉: 每日低峰(默认 03:20:20)拉取近 30 个自然日
    ///
    /// 与常规轮询共用 `lock:complaintSync:sync` 锁, 执行期间到达的常规轮询任务记 SKIPPED 并在下一轮照常执行;
    /// 窗口与常规轮询分离, 避免把 30 分钟轮询的调用量放大。
    @Scheduled(cron = "${daxpay.platform.config.complaint-sync-deep-cron:20 20 3 * * ?}")
    @JobCatalog.ExplicitLock(code = DEEP, lockAtMostFor = "25m")
    public void deepSyncComplaints() {
        complaintSyncService.deepSyncAll(task -> recorder.recordLocked(DEEP, task));
    }

    /// 超时/临期扫描: 每 30 分钟(偏移 10s, 避开同步任务)
    ///
    /// 覆盖四种判定: 首响超时、完结超时、首响临期、完结临期; 超时置位并通知, 临期去重后通知。
    @Scheduled(cron = "10 */30 * * * ?")
    @SchedulerLock(name = "lock:complaintSync:overdue", lockAtMostFor = "5m")
    public void scanOverdue() {
        ComplaintService.ComplaintDeadlineScanResult result = complaintService.scanDeadlines();
        log.info("投诉时效扫描完成: 首响超时={}, 完结超时={}, 临期提醒={}",
                result.firstReplyOverdue(), result.finishOverdue(), result.nearExpiry());
    }

    /// 未完结单刷新: 默认每小时(偏移 20s), 按单笔详情回查待处理/处理中的投诉, 补齐列表时间窗盲区
    ///
    /// 与回调互为兜底: 回调负责时效, 本任务负责"回调漏收/历史老单"的最终一致。
    @Scheduled(cron = "${daxpay.platform.config.complaint-refresh-cron:20 15 * * * ?}")
    @SchedulerLock(name = "lock:complaintSync:refresh", lockAtMostFor = "10m")
    public void refreshUnfinished() {
        complaintSyncService.refreshUnfinished();
    }
}
