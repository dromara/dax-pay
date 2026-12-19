package cn.daxpay.open.payment.trade.inspection;

import cn.daxpay.open.platform.core.annotation.IgnoreTenant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.TreeMap;

/// 每日跨商户只读巡检，仅记录分类和数量，不修改交易或凭据。cron 设为 - 可停用。
@Slf4j
@Component
@RequiredArgsConstructor
public class TradeInspectionJob {

    private final TradeInspectionMapper mapper;

    @IgnoreTenant
    @Scheduled(cron = "${daxpay.platform.config.trade-inspection-cron:15 15 4 * * ?}", zone = "Asia/Shanghai")
    @SchedulerLock(name = "lock:tradeInspection", lockAtMostFor = "5m", lockAtLeastFor = "1m")
    public void inspect() {
        Map<String, Long> findings = new TreeMap<>();
        for (var finding : mapper.inspect()) {
            if (finding.total() > 0) {
                findings.put(finding.category(), finding.total());
            }
        }
        if (!findings.isEmpty()) {
            log.warn("交易数据巡检发现待核实记录，各项可能重叠: {}", findings);
        }
    }
}
