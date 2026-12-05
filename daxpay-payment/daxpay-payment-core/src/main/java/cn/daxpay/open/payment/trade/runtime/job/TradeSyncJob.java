package cn.daxpay.open.payment.trade.runtime.job;

import cn.daxpay.open.payment.trade.alloc.dao.AllocOrderManager;
import cn.daxpay.open.payment.trade.alloc.entity.AllocOrder;
import cn.daxpay.open.payment.trade.alloc.enums.AllocOrderStatusEnum;
import cn.daxpay.open.payment.trade.alloc.runtime.service.AllocSyncService;
import cn.daxpay.open.payment.trade.enums.PayFundStatusEnum;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.dao.RefundOrderManager;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import cn.daxpay.open.payment.trade.runtime.service.sync.TradeSyncService;
import cn.daxpay.open.payment.trade.transfer.dao.TransferTradeManager;
import cn.daxpay.open.payment.trade.transfer.entity.TransferTrade;
import cn.daxpay.open.payment.trade.transfer.runtime.service.TransferSyncService;
import cn.daxpay.open.platform.common.config.properties.PlatformConfigProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

/// # 交易订单定时同步任务
///
/// 分层窗口扫描支付/退款中间态订单, 调通道查单纠正本地状态。
///
/// ## 设计要点
/// - **支付 PROCESSING 段**(4 窗口): 回调丢失/超时关单失败后, 查通道真实状态纠正为 SUCCESS/CLOSE/FAIL
/// - **支付 FAIL/CLOSE/CANCEL 发现段**(3 窗口): 通道实际已付款的收款证据不再自动翻转(2026-08-29 决策),
///   查证后落异常订单由运营人工确认成功或忽略
/// - **退款 PROGRESS 段**(4 窗口): 退款回调丢失后, 查通道真实退款状态
/// - **转账 FAIL 发现段**(1 窗口): 通道先回失败后实际转账成功的发现, 查证成功后走 FAIL→SUCCESS 纠正
///
/// 订单越"新"查得越勤, 越久越稀疏, 超 7 天自然淘汰(不显式置 FAIL)。
/// 与 [NormalPayTimeoutJob] / [GatewayTimeoutJob] 共享 `payment:trade:{id}` Redis 锁, 天然互斥。
/// 单笔同步异常不阻断整批, 锁冲突(RepetitiveOperationException)跳过等下一轮。
///
/// 全局开关: `daxpay.platform.config.trade-sync-enabled`(默认 true)。
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "daxpay.platform.config", name = "trade-sync-enabled", havingValue = "true", matchIfMissing = true)
public class TradeSyncJob {

    private final PayTradeManager payTradeManager;
    private final RefundOrderManager refundOrderManager;
    private final TransferTradeManager transferTradeManager;
    private final TransferSyncService transferSyncService;
    private final TradeSyncService tradeSyncService;
    private final AllocOrderManager allocOrderManager;
    private final AllocSyncService allocSyncService;
    private final PlatformConfigProperties platformConfigProperties;

    // ==================== 支付 PROCESSING 同步(分层窗口) ====================

    /// 最新窗口: 创建 1~10 分钟的 PROCESSING 订单, 每分钟同步一次
    @Scheduled(cron = "0 */1 * * * ?")
    @SchedulerLock(name = "lock:tradeSync:payProc10M", lockAtMostFor = "50s", lockAtLeastFor = "5s")
    public void syncPayProcessing10M() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        syncPayBatch(PayFundStatusEnum.PROCESSING.getCode(), now.minusMinutes(10), now.minusMinutes(1));
    }

    /// 次新窗口: 创建 10 分钟~1 小时的 PROCESSING 订单, 每 10 分钟同步一次
    @Scheduled(cron = "0 */10 * * * ?")
    @SchedulerLock(name = "lock:tradeSync:payProc1H", lockAtMostFor = "8m", lockAtLeastFor = "30s")
    public void syncPayProcessing1H() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        syncPayBatch(PayFundStatusEnum.PROCESSING.getCode(), now.minusHours(1), now.minusMinutes(10));
    }

    /// 陈旧窗口: 创建 1~24 小时的 PROCESSING 订单, 每小时同步一次
    @Scheduled(cron = "0 0 */1 * * ?")
    @SchedulerLock(name = "lock:tradeSync:payProc1D", lockAtMostFor = "50m", lockAtLeastFor = "1m")
    public void syncPayProcessing1D() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        syncPayBatch(PayFundStatusEnum.PROCESSING.getCode(), now.minusHours(24), now.minusHours(1));
    }

    /// 死单兜底: 创建 1~7 天的 PROCESSING 订单, 每天凌晨同步一次
    @Scheduled(cron = "0 10 1 * * ?")
    @SchedulerLock(name = "lock:tradeSync:payProc7D", lockAtMostFor = "30m", lockAtLeastFor = "5m")
    public void syncPayProcessing7D() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        syncPayBatch(PayFundStatusEnum.PROCESSING.getCode(), now.minusDays(7), now.minusHours(24));
    }

    // ==================== 支付 FAIL/CLOSE 发现(通道已收款转异常订单) ====================

    /// FAIL 发现窗口: 创建 1~N 分钟的 FAIL 订单, 每 10 分钟同步一次(N 由终态发现窗口配置, 默认 60)
    ///
    /// 通道瞬时失败后实际已付款的发现。FAIL 单既不被回调成功翻转(回调守卫仅 PROCESSING/INIT),
    /// 也不在 PROCESSING 同步窗口, 需独立窗口覆盖; 查证通道已收款后落异常订单人工处置。
    /// cron 偏移 20s 避免与 syncPayProcessing10M(0s)同瞬触发。
    @Scheduled(cron = "20 */10 * * * ?")
    @SchedulerLock(name = "lock:tradeSync:payFailFix", lockAtMostFor = "8m", lockAtLeastFor = "30s")
    public void syncPayFailFix() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        syncPayBatch(PayFundStatusEnum.FAIL.getCode(),
                now.minusMinutes(platformConfigProperties.getTradeTerminalDiscoverMinutes()), now.minusMinutes(1));
    }

    /// 超时关单后通道实际已付款的发现窗口: close_time 在 1~N 分钟内的 CLOSE 订单, 每 5 分钟同步一次
    ///
    /// 按 close_time(非 create_time)扫描: 默认 30min 到期的订单超时关单时 create_time 已超 30min,
    /// 若按 create_time 扫描会永久漏扫(原 bug); 改按 close_time + 终态发现窗口覆盖默认到期单。
    /// 查证通道已收款后落异常订单人工处置(不自动翻转, 2026-08-29 决策)。
    @Scheduled(cron = "0 */5 * * * ?")
    @SchedulerLock(name = "lock:tradeSync:payCloseFix", lockAtMostFor = "4m", lockAtLeastFor = "30s")
    public void syncPayCloseFix() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        List<PayTrade> trades = payTradeManager.findSyncTradesByCloseTime(
                PayFundStatusEnum.CLOSE.getCode(),
                now.minusMinutes(platformConfigProperties.getTradeTerminalDiscoverMinutes()), now.minusMinutes(1));
        if (trades.isEmpty()) {
            return;
        }
        log.info("定时同步扫描支付 CLOSE 纠正(close_time) 命中 {} 笔, 开始处理", trades.size());
        for (PayTrade trade : trades) {
            try {
                tradeSyncService.syncPayTrade(trade.getTradeNo());
            } catch (Exception e) {
                log.warn("支付同步跳过 tradeNo={}", trade.getTradeNo(), e);
            }
        }
    }

    /// 撤销后通道实际已付款的发现窗口: close_time 在 1~N 分钟内的 CANCEL 订单, 每 10 分钟同步一次
    ///
    /// 撤销(资金态 CANCEL)与 CLOSE 同样写 close_time, 复用按 close_time 扫描。
    /// 回调/手动同步路径均已覆盖 CANCEL(见 [cn.daxpay.open.payment.trade.runtime.service.sync.PaySyncService#isTerminalAbnormal]),
    /// 本窗口补齐定时发现: 撤销单通道侧又实际收款且回调丢失时, 查证后落异常订单人工处置。
    /// cron 偏移 40s 与 FAIL(20s)/CLOSE(0s)窗口错峰。
    @Scheduled(cron = "40 */10 * * * ?")
    @SchedulerLock(name = "lock:tradeSync:payCancelFix", lockAtMostFor = "8m", lockAtLeastFor = "30s")
    public void syncPayCancelFix() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        List<PayTrade> trades = payTradeManager.findSyncTradesByCloseTime(
                PayFundStatusEnum.CANCEL.getCode(),
                now.minusMinutes(platformConfigProperties.getTradeTerminalDiscoverMinutes()), now.minusMinutes(1));
        if (trades.isEmpty()) {
            return;
        }
        log.info("定时同步扫描支付 CANCEL 纠正(close_time) 命中 {} 笔, 开始处理", trades.size());
        for (PayTrade trade : trades) {
            try {
                tradeSyncService.syncPayTrade(trade.getTradeNo());
            } catch (Exception e) {
                log.warn("支付同步跳过 tradeNo={}", trade.getTradeNo(), e);
            }
        }
    }

    /// 关单/撤销后长尾复查: 每日凌晨扫描 close_time 超过常规窗口的 CLOSE/CANCEL 单
    ///
    /// 默认关闭(天数为 0); 聚合通道关单异步/回调丢失场景可按需开启, 仅查通道补证据, 不自动翻转。
    @Scheduled(cron = "0 30 2 * * ?")
    @SchedulerLock(name = "lock:tradeSync:payCloseLongTail", lockAtMostFor = "30m", lockAtLeastFor = "1m")
    public void syncPayCloseLongTail() {
        int days = platformConfigProperties.getTradeCloseLongTailDays();
        if (days <= 0) {
            return;
        }
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        OffsetDateTime start = now.minusDays(days);
        OffsetDateTime end = now.minusMinutes(platformConfigProperties.getTradeTerminalDiscoverMinutes());
        if (!start.isBefore(end)) {
            return;
        }
        for (String status : List.of(PayFundStatusEnum.CLOSE.getCode(), PayFundStatusEnum.CANCEL.getCode())) {
            List<PayTrade> trades = payTradeManager.findSyncTradesByCloseTime(status, start, end);
            if (trades.isEmpty()) {
                continue;
            }
            log.info("长尾复查扫描支付 {} 命中 {} 笔, 开始处理", status, trades.size());
            for (PayTrade trade : trades) {
                try {
                    tradeSyncService.syncPayTrade(trade.getTradeNo());
                } catch (Exception e) {
                    log.warn("长尾复查跳过 tradeNo={}", trade.getTradeNo(), e);
                }
            }
        }
    }

    // ==================== 退款 PROGRESS 同步(分层窗口) ====================
    /// 最新窗口: 创建 1~10 分钟的 PROGRESS 退款, 每分钟同步一次
    @Scheduled(cron = "0 */1 * * * ?")
    @SchedulerLock(name = "lock:tradeSync:refund10M", lockAtMostFor = "50s", lockAtLeastFor = "5s")
    public void syncRefund10M() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        syncRefundBatch(now.minusMinutes(10), now.minusMinutes(1));
    }

    /// 次新窗口: 创建 10 分钟~1 小时的 PROGRESS 退款, 每 10 分钟同步一次
    @Scheduled(cron = "0 */10 * * * ?")
    @SchedulerLock(name = "lock:tradeSync:refund1H", lockAtMostFor = "8m", lockAtLeastFor = "30s")
    public void syncRefund1H() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        syncRefundBatch(now.minusHours(1), now.minusMinutes(10));
    }

    /// 陈旧窗口: 创建 1~24 小时的 PROGRESS 退款, 每小时同步一次
    @Scheduled(cron = "0 0 */1 * * ?")
    @SchedulerLock(name = "lock:tradeSync:refund1D", lockAtMostFor = "50m", lockAtLeastFor = "1m")
    public void syncRefund1D() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        syncRefundBatch(now.minusHours(24), now.minusHours(1));
    }

    /// 死单兜底: 创建 1~7 天的 PROGRESS 退款, 每天凌晨同步一次
    @Scheduled(cron = "0 20 1 * * ?")
    @SchedulerLock(name = "lock:tradeSync:refund7D", lockAtMostFor = "30m", lockAtLeastFor = "5m")
    public void syncRefund7D() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        syncRefundBatch(now.minusDays(7), now.minusHours(24));
    }

    // ==================== 转账 PROCESSING 同步(分层窗口) ====================
    ///
    /// 转账回调丢失/延迟消息失败后, 查通道真实状态纠正为 SUCCESS/CLOSE。
    /// 与支付/退款同步共享转账凭证级 Redis 锁(payment:transfer-trade:{id}), 天然互斥。

    /// 最新窗口: 创建 1~10 分钟的 PROCESSING 转账, 每分钟同步一次
    @Scheduled(cron = "0 */1 * * * ?")
    @SchedulerLock(name = "lock:tradeSync:transfer10M", lockAtMostFor = "50s", lockAtLeastFor = "5s")
    public void syncTransfer10M() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        syncTransferBatch(PayFundStatusEnum.PROCESSING.getCode(), now.minusMinutes(10), now.minusMinutes(1));
    }

    /// 次新窗口: 创建 10 分钟~1 小时的 PROCESSING 转账, 每 10 分钟同步一次
    @Scheduled(cron = "0 */10 * * * ?")
    @SchedulerLock(name = "lock:tradeSync:transfer1H", lockAtMostFor = "8m", lockAtLeastFor = "30s")
    public void syncTransfer1H() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        syncTransferBatch(PayFundStatusEnum.PROCESSING.getCode(), now.minusHours(1), now.minusMinutes(10));
    }

    /// 陈旧窗口: 创建 1~24 小时的 PROCESSING 转账, 每小时同步一次
    @Scheduled(cron = "0 0 */1 * * ?")
    @SchedulerLock(name = "lock:tradeSync:transfer1D", lockAtMostFor = "50m", lockAtLeastFor = "1m")
    public void syncTransfer1D() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        syncTransferBatch(PayFundStatusEnum.PROCESSING.getCode(), now.minusHours(24), now.minusHours(1));
    }

    /// 死单兜底: 创建 1~7 天的 PROCESSING 转账, 每天凌晨同步一次
    @Scheduled(cron = "0 30 1 * * ?")
    @SchedulerLock(name = "lock:tradeSync:transfer7D", lockAtMostFor = "30m", lockAtLeastFor = "5m")
    public void syncTransfer7D() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        syncTransferBatch(PayFundStatusEnum.PROCESSING.getCode(), now.minusDays(7), now.minusHours(24));
    }

    /// 转账 FAIL 发现窗口: 创建 1~60 分钟的 FAIL 转账, 每 10 分钟同步一次
    ///
    /// 通道先同步返回失败(本地已 FAIL)但实际转账成功的发现: 查证成功后走 FAIL→SUCCESS 纠正
    /// (见 [cn.daxpay.open.payment.transfer.runtime.service.TransferAssistService#success] 的 CAS 支持),
    /// 回调路径同样放行该纠正, 本窗口兜底回调丢失的场景。
    /// cron 偏移 50s 与支付发现窗口错峰。
    @Scheduled(cron = "50 */10 * * * ?")
    @SchedulerLock(name = "lock:tradeSync:transferFailFix", lockAtMostFor = "8m", lockAtLeastFor = "30s")
    public void syncTransferFailFix() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        syncTransferBatch(PayFundStatusEnum.FAIL.getCode(), now.minusMinutes(60), now.minusMinutes(1));
    }

    // ==================== 分账 PROCESSING 同步(分层窗口) ====================
    ///
    /// 分账异步回调丢失/延迟消息失败后, 查通道真实状态纠正为 SUCCESS/PARTIAL/FAIL。
    /// 与分账发起/同步共享分账单维度 Redis 锁(payment:alloc-trade:{id}), 天然互斥。
    /// cron 秒偏移 10s, 与支付/退款/转账(0s)窗口错峰避免同时大批触发。

    /// 最新窗口: 创建 1~10 分钟的 PROCESSING 分账, 每分钟同步一次
    @Scheduled(cron = "10 */1 * * * ?")
    @SchedulerLock(name = "lock:tradeSync:alloc10M", lockAtMostFor = "50s", lockAtLeastFor = "5s")
    public void syncAlloc10M() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        syncAllocBatch(now.minusMinutes(10), now.minusMinutes(1));
    }

    /// 次新窗口: 创建 10 分钟~1 小时的 PROCESSING 分账, 每 10 分钟同步一次
    @Scheduled(cron = "10 */10 * * * ?")
    @SchedulerLock(name = "lock:tradeSync:alloc1H", lockAtMostFor = "8m", lockAtLeastFor = "30s")
    public void syncAlloc1H() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        syncAllocBatch(now.minusHours(1), now.minusMinutes(10));
    }

    /// 陈旧窗口: 创建 1~24 小时的 PROCESSING 分账, 每小时同步一次
    @Scheduled(cron = "10 0 */1 * * ?")
    @SchedulerLock(name = "lock:tradeSync:alloc1D", lockAtMostFor = "50m", lockAtLeastFor = "1m")
    public void syncAlloc1D() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        syncAllocBatch(now.minusHours(24), now.minusHours(1));
    }

    /// 死单兜底: 创建 1~30 天的 PROCESSING 分账, 每天凌晨同步一次
    ///
    /// 窗口拉长到 30 天覆盖异常长尾(抖音担保支付依赖确认收货, 自动确认默认发货后 7 天,
    /// 未收货先发起分账的极端场景可挂满 7 天以上)。资金类单据禁止超时自动置败
    /// (分账可能实际已成功, 自动置败会诱导商户重新发起造成双倍分账), 长尾只能查询纠正或人工介入,
    /// 故进入本档即为异常单, 逐笔 WARN 暴露以便监控发现。仍超 30 天未终态的掉出所有窗口, 属人工处理范围。
    @Scheduled(cron = "0 40 1 * * ?")
    @SchedulerLock(name = "lock:tradeSync:alloc30D", lockAtMostFor = "30m", lockAtLeastFor = "5m")
    public void syncAlloc30D() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        syncAllocBatch(now.minusDays(30), now.minusHours(24), true);
    }

    // ==================== 批量处理 ====================

    /// 支付同步批量处理(逐笔容错, 单笔锁冲突/异常不阻断整批)
    private void syncPayBatch(String status, OffsetDateTime start, OffsetDateTime end) {
        List<PayTrade> trades = payTradeManager.findSyncTrades(status, start, end);
        if (trades.isEmpty()) {
            return;
        }
        log.info("定时同步扫描支付 status={} 命中 {} 笔, 开始处理", status, trades.size());
        for (PayTrade trade : trades) {
            try {
                tradeSyncService.syncPayTrade(trade.getTradeNo());
            } catch (Exception e) {
                // 单笔失败不阻断整批(锁冲突/通道异常等), 记录后继续
                log.warn("支付同步跳过 tradeNo={}", trade.getTradeNo(), e);
            }
        }
    }

    /// 退款同步批量处理(逐笔容错)
    private void syncRefundBatch(OffsetDateTime start, OffsetDateTime end) {
        List<RefundOrder> refunds = refundOrderManager.findProgressRefunds(start, end);
        if (refunds.isEmpty()) {
            return;
        }
        log.info("定时同步扫描退款命中 {} 笔, 开始处理", refunds.size());
        for (RefundOrder refund : refunds) {
            try {
                tradeSyncService.syncRefundOrder(refund.getRefundNo());
            } catch (Exception e) {
                log.warn("退款同步跳过 refundNo={}", refund.getRefundNo(), e);
            }
        }
    }

    /// 转账同步批量处理(逐笔容错)
    private void syncTransferBatch(String status, OffsetDateTime start, OffsetDateTime end) {
        List<TransferTrade> trades = transferTradeManager.findSyncTransfers(status, start, end);
        if (trades.isEmpty()) {
            return;
        }
        log.info("定时同步扫描转账 status={} 命中 {} 笔, 开始处理", status, trades.size());
        for (TransferTrade trade : trades) {
            try {
                transferSyncService.autoSync(trade.getTradeNo());
            } catch (Exception e) {
                log.warn("转账同步跳过 tradeNo={}", trade.getTradeNo(), e);
            }
        }
    }

    /// 分账同步批量处理(逐笔容错)
    private void syncAllocBatch(OffsetDateTime start, OffsetDateTime end) {
        this.syncAllocBatch(start, end, false);
    }

    /// 分账同步批量处理(stale=true 为死单兜底档, 命中即为异常单, 逐笔 WARN 暴露)
    private void syncAllocBatch(OffsetDateTime start, OffsetDateTime end, boolean stale) {
        List<AllocOrder> allocs = allocOrderManager.findSyncAllocs(
                AllocOrderStatusEnum.PROCESSING.getCode(), start, end);
        if (allocs.isEmpty()) {
            return;
        }
        log.info("定时同步扫描分账命中 {} 笔, 开始处理", allocs.size());
        for (AllocOrder alloc : allocs) {
            if (stale) {
                log.warn("分账单长期未终态(创建于 {}), 进入死单兜底同步, 请关注, allocNo={}",
                        alloc.getCreateTime(), alloc.getAllocNo());
            }
            try {
                allocSyncService.autoSync(alloc.getAllocNo());
            } catch (Exception e) {
                log.warn("分账同步跳过 allocNo={}", alloc.getAllocNo(), e);
            }
        }
    }
}
