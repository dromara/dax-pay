package cn.daxpay.open.payment.trade.alloc.auto.job;

import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.trade.alloc.auto.dao.AllocAutoTaskManager;
import cn.daxpay.open.payment.trade.alloc.auto.entity.AllocAutoTask;
import cn.daxpay.open.payment.trade.alloc.auto.enums.AllocAutoTaskStatusEnum;
import cn.daxpay.open.payment.trade.alloc.auto.mq.AllocAutoProducer;
import cn.daxpay.open.payment.trade.alloc.auto.service.AllocAutoService;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.platform.common.i18n.util.I18nUtil;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;

/// # 自动分账兜底定时任务
///
/// 延迟消息可能丢失、消费线程可能中途退出, 任务表是"应分未分"的唯一真相源。
/// 本任务与延迟消息互为冗余(消息正常时不产生任何动作, 只有失联/超时才会命中):
///
/// 1. **补发**(每 5 分钟): 计划时间已过 2 分钟仍为待执行的任务重投消息(0 秒延迟即时投递);
/// 2. **回滚**(每 5 分钟): 执行中超过 5 分钟的任务回滚为待执行并重投, 累计超 5 次置跳过;
/// 3. **超时解冻**(每天一次): 支付成功超过 7 天的待分账订单发起完结解冻。
///    天数必须小于通道冻结期(30 天), 平台不主动完结的话通道到期自动解冻后平台仍显示待分账。
///
/// 单次批量上限 200 笔防长事务, 单笔异常不阻断整批。
/// 全局开关: `daxpay.platform.config.alloc-auto-task-enabled`(默认 true)。
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "daxpay.platform.config",
        name = "alloc-auto-task-enabled", havingValue = "true", matchIfMissing = true)
public class AllocAutoTaskJob {

    /// 单次批量上限(补发/回滚/解冻共用, 防长事务与内存膨胀)
    private static final int BATCH_LIMIT = 200;

    /// 补发阈值: 计划时间已过多久仍待执行才算漏投(给延迟消息留出正常投递窗口)
    private static final int RESEND_AFTER_MINUTES = 2;

    /// 执行中回滚阈值(分钟): 超过该时长仍是执行中视为消费线程异常退出
    private static final int PROCESSING_TIMEOUT_MINUTES = 5;

    /// 最大执行次数(改期/回滚累计超过则放弃自动分账)
    private static final int MAX_EXEC_COUNT = 5;

    /// 超时解冻天数(须小于通道冻结期 30 天)
    private static final int UNFREEZE_DAYS = 7;

    private final AllocAutoTaskManager allocAutoTaskManager;
    private final AllocAutoService allocAutoService;
    private final AllocAutoProducer allocAutoProducer;
    private final PayTradeManager payTradeManager;
    private final PaymentContext paymentContext;

    /// 每 5 分钟: 回滚执行中超时任务 + 补发漏投的待执行任务
    ///
    /// cron 秒偏移 30s, 与交易同步/分账同步(0s/10s/20s/40s)错峰避免同时大批触发。
    @Scheduled(cron = "30 */5 * * * ?")
    @SchedulerLock(name = "lock:allocAutoTask:resend", lockAtMostFor = "4m", lockAtLeastFor = "30s")
    public void resendAndRollback() {
        OffsetDateTime now = OffsetDateTime.now();
        int rollbackCount = this.rollbackStaleProcessing(now);
        int resendCount = this.resendPending(now);
        if (rollbackCount + resendCount > 0) {
            log.info("自动分账兜底扫描完成: 回滚 {} 笔, 补发 {} 笔", rollbackCount, resendCount);
        }
    }

    /// 每天 02:30: 超时解冻(支付成功超过 7 天仍待分账的订单发起完结)
    @Scheduled(cron = "0 30 2 * * ?")
    @SchedulerLock(name = "lock:allocAutoTask:unfreeze", lockAtMostFor = "30m", lockAtLeastFor = "1m")
    public void unfreezeTimedOut() {
        OffsetDateTime payTimeBefore = OffsetDateTime.now().minusDays(UNFREEZE_DAYS);
        List<PayTrade> trades = payTradeManager.findTimeoutAllocTrades(payTimeBefore, BATCH_LIMIT);
        if (trades.isEmpty()) {
            return;
        }
        log.info("自动分账超时解冻扫描命中 {} 笔(支付时间早于 {}), 开始处理", trades.size(), payTimeBefore);
        int created = 0;
        for (PayTrade trade : trades) {
            if (StrUtil.isBlank(trade.getMchNo())) {
                log.error("待分账订单缺少商户号, 跳过超时解冻: tradeNo={}", trade.getTradeNo());
                continue;
            }
            try {
                // 无 HTTP 上下文: 逐笔装载租户身份后发起完结(单号确定 + 幂等查重, 重复扫描不重复完结)
                boolean finished = paymentContext.runAs(() -> {
                    paymentContext.setMchNo(trade.getMchNo());
                    return allocAutoService.finishTimedOutAlloc(trade);
                });
                if (finished) {
                    created++;
                }
            } catch (Exception e) {
                // 单笔失败不阻断整批(通道不支持独立完结/通道异常等), 下一轮继续
                log.warn("自动分账超时解冻失败: tradeNo={}", trade.getTradeNo(), e);
            }
        }
        log.info("自动分账超时解冻完成: 命中 {} 笔, 新发起完结 {} 笔", trades.size(), created);
    }

    // ===== 内部方法 =====

    /// 执行中超时回滚: 超时任务回滚为待执行并重投, 累计超次置跳过
    private int rollbackStaleProcessing(OffsetDateTime now) {
        List<AllocAutoTask> stale = allocAutoTaskManager.findStaleProcessing(
                now.minusMinutes(PROCESSING_TIMEOUT_MINUTES), BATCH_LIMIT);
        int count = 0;
        for (AllocAutoTask task : stale) {
            if (StrUtil.isBlank(task.getMchNo())) {
                log.error("自动分账任务缺少商户号, 跳过超时回滚: tradeNo={}", task.getTradeNo());
                continue;
            }
            try {
                // 扫描跨商户，状态更新必须逐笔装载任务所属商户。
                boolean rolledBack = paymentContext.runAs(() -> {
                    paymentContext.setMchNo(task.getMchNo());
                    int execCount = (task.getExecCount() != null ? task.getExecCount() : 0) + 1;
                    if (execCount > MAX_EXEC_COUNT) {
                        if (allocAutoTaskManager.casToFinish(task.getId(), AllocAutoTaskStatusEnum.SKIPPED, null,
                                I18nUtil.get("pay.error.alloc.autoTradeNotAllocatable", Locale.CHINA))) {
                            log.warn("自动分账任务执行超时且重试次数已满, 置跳过: tradeNo={}", task.getTradeNo());
                        }
                        return false;
                    }
                    // 回滚为待执行(改期说明留空, 由执行侧写入具体跳过/失败原因)
                    return allocAutoTaskManager.rollbackToPending(task.getId(), now, execCount, null);
                });
                if (rolledBack) {
                    allocAutoProducer.sendDelay(task.getTradeNo(), 0);
                    count++;
                }
            } catch (Exception e) {
                log.warn("自动分账执行中超时回滚失败: tradeNo={}", task.getTradeNo(), e);
            }
        }
        return count;
    }

    /// 补发: 计划时间已过阈值的待执行任务重投消息(即时投递)
    private int resendPending(OffsetDateTime now) {
        List<AllocAutoTask> pendings = allocAutoTaskManager.findResendTasks(
                now.minusMinutes(RESEND_AFTER_MINUTES), BATCH_LIMIT);
        int count = 0;
        for (AllocAutoTask task : pendings) {
            try {
                allocAutoProducer.sendDelay(task.getTradeNo(), 0);
                count++;
            } catch (Exception e) {
                log.warn("自动分账任务补发失败: tradeNo={}", task.getTradeNo(), e);
            }
        }
        return count;
    }
}
