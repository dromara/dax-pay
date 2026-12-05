package cn.daxpay.open.payment.trade.abnormal.job;

import cn.daxpay.open.payment.trade.abnormal.service.AbnormalOrderRecheckService;
import cn.daxpay.open.platform.common.config.properties.PlatformConfigProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/// # 异常订单自动复查任务
///
/// 对待处理异常单每 6 小时批量回查通道, 只刷新通道证据与交易状态, 不自动处置;
/// 详情页据此提示「通道已确认非成功, 可忽略」等结论。单轮上限防止大商户积压拖垮通道调用。
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "daxpay.platform.config",
        name = "abnormal-recheck-enabled", havingValue = "true", matchIfMissing = true)
public class AbnormalOrderRecheckJob {

    private final AbnormalOrderRecheckService abnormalOrderRecheckService;

    private final PlatformConfigProperties platformConfigProperties;

    /// 待处理异常单批量复查(默认每 6 小时, 偏移 20 分)
    @Scheduled(cron = "${daxpay.platform.config.abnormal-recheck-cron:0 20 */6 * * ?}")
    @SchedulerLock(name = "lock:abnormalOrder:recheck", lockAtMostFor = "10m", lockAtLeastFor = "30s")
    public void recheck() {
        int count = abnormalOrderRecheckService.recheckPending(
                platformConfigProperties.getAbnormalRecheckBatchSize());
        log.info("异常订单自动复查完成: 本轮复查 {} 条", count);
    }
}
