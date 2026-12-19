package cn.daxpay.open.payment.trade.abnormal.service;

import cn.daxpay.open.payment.trade.abnormal.dao.AbnormalOrderManager;
import cn.daxpay.open.payment.trade.abnormal.entity.AbnormalOrder;
import cn.daxpay.open.payment.trade.runtime.service.sync.TradeSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

/// # 异常订单自动复查
///
/// 对待处理异常单按最近复查时间轮转回查通道, 只刷新交易/异常证据, 不自动处置。
/// 复查复用 [TradeSyncService#syncPayTrade] 的租户上下文装载与 Redis 锁,
/// 与交易定时同步共用同一条通道查单链路, 避免另写一套同步逻辑。
@Slf4j
@Service
@RequiredArgsConstructor
public class AbnormalOrderRecheckService {

    private final AbnormalOrderManager abnormalOrderManager;

    private final TradeSyncService tradeSyncService;

    /// 批量复查待处理异常单
    ///
    /// 单轮限量由调用方传入; 单条失败不阻断整批, 失败也推进复查时间避免长期占用名额。
    ///
    /// @param limit 单轮最大条数
    /// @return 本轮实际复查条数
    public int recheckPending(int limit) {
        if (limit <= 0) {
            return 0;
        }
        List<AbnormalOrder> list = abnormalOrderManager.findPendingForRecheck(limit);
        int count = 0;
        for (AbnormalOrder abnormal : list) {
            try {
                tradeSyncService.syncPayTrade(abnormal.getTradeNo());
                count++;
            } catch (Exception e) {
                log.warn("异常单自动复查失败: tradeNo={}", abnormal.getTradeNo(), e);
            } finally {
                try {
                    abnormalOrderManager.markRechecked(abnormal.getId(), OffsetDateTime.now(ZoneOffset.UTC));
                } catch (Exception e) {
                    log.warn("推进异常单复查时间失败, tradeNo={}", abnormal.getTradeNo(), e);
                }
            }
        }
        return count;
    }
}
