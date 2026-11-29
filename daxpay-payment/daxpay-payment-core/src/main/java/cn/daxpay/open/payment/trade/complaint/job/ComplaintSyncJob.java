package cn.daxpay.open.payment.trade.complaint.job;

import cn.daxpay.open.payment.trade.complaint.service.ComplaintService;
import cn.daxpay.open.payment.trade.complaint.service.ComplaintSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/// # 投诉同步定时任务
///
/// 两个职责:
/// - **投诉增量轮询**: 每 30 分钟经 [ComplaintSyncService#syncAll] 拉取增量落库。
/// - **超时扫描**: 处理时限已过且未完结的投诉置超时标记(运营端列表预警), 逐条 WARN 暴露供监控发现。
///
/// 全局开关: `daxpay.platform.config.complaint-sync-enabled`(默认 true), 仅停自动轮询,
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

    /// 投诉增量轮询: 每 30 分钟(偏移 40s)
    /// 分布式锁在 [ComplaintSyncService#execute] 内显式获取, 定时与运营端手动触发共用同一把锁互斥
    @Scheduled(cron = "40 */30 * * * ?")
    public void syncComplaints() {
        complaintSyncService.syncAll();
    }

    /// 超时扫描: 每 30 分钟(偏移 10s, 避开同步任务)
    @Scheduled(cron = "10 */30 * * * ?")
    @SchedulerLock(name = "lock:complaintSync:overdue", lockAtMostFor = "5m")
    public void scanOverdue() {
        complaintService.scanAndMarkOverdue();
    }

    /// 未完结单刷新: 每小时(偏移 20s), 按单笔详情回查待处理/处理中的投诉, 补齐列表时间窗盲区
    ///
    /// 与回调互为兜底: 回调负责时效, 本任务负责"回调漏收/历史老单"的最终一致。
    @Scheduled(cron = "20 15 * * * ?")
    @SchedulerLock(name = "lock:complaintSync:refresh", lockAtMostFor = "10m")
    public void refreshUnfinished() {
        complaintSyncService.refreshUnfinished();
    }
}
