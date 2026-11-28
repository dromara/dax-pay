package cn.daxpay.open.payment.trade.complaint.service;

import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.merchant.dao.channel.ChannelMerchantManager;
import cn.daxpay.open.payment.merchant.entity.channel.ChannelMerchant;
import cn.daxpay.open.payment.strategy.complaint.ComplaintStrategyFactory;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/// # 投诉同步编排服务
///
/// 定时轮询与运营端手动触发共用的全量同步入口: 扫描所有启用渠道商户, 仅对已注册投诉策略
/// (且策略声明了可接入投诉平台)的通道执行同步, 经通道策略拉取近 7 天增量落库。
///
/// 投诉时效约束为天级(支付宝 72 小时), 同步窗口固定拉近 7 天覆盖漏拉, 落库幂等不重复。
/// 调用线程可能无 HTTP 上下文(定时/异步), 逐商户经 [PaymentContext#runAs] 装载租户身份后同步
/// (落库读写依赖租户隔离); 单个渠道商户失败不阻断整批。
@Slf4j
@Service
@RequiredArgsConstructor
public class ComplaintSyncService {

    /// 轮询时间窗: 投诉为低频事件, 固定拉近 7 天覆盖漏推(幂等键保证不重复)
    private static final int SYNC_WINDOW_DAYS = 7;

    private final ChannelMerchantManager channelMerchantManager;
    private final ComplaintService complaintService;
    private final PaymentContext paymentContext;

    /// 全量同步启用投诉支持的渠道商户
    /// 锁在本方法: 定时任务与运营端手动触发共用同一把锁, 避免并发重复拉取与落库竞争
    @SchedulerLock(name = "lock:complaintSync:sync", lockAtMostFor = "25m", lockAtLeastFor = "30s")
    public void syncAll() {
        List<ChannelMerchant> merchants = channelMerchantManager.findAllEnabledNotTenant();
        if (merchants.isEmpty()) {
            return;
        }
        log.info("投诉同步扫描渠道商户 {} 个, 开始同步", merchants.size());
        OffsetDateTime end = OffsetDateTime.now();
        OffsetDateTime start = end.minusDays(SYNC_WINDOW_DAYS);
        // 通道 → 是否具备投诉能力: 同一通道的大量渠道商户只探测一次, 避免重复扫描 Spring 容器
        Map<String, Boolean> complaintChannelCache = new HashMap<>();
        int totalCount = 0;
        for (ChannelMerchant merchant : merchants) {
            // 产品形态映射到通道; 产品未登记/通道无投诉策略/策略未声明投诉平台均跳过
            ProductEnum product = ProductEnum.findByCodeOrNull(merchant.getProduct());
            if (product == null) {
                continue;
            }
            String channel = product.getChannel();
            boolean complaintSupported = complaintChannelCache.computeIfAbsent(channel,
                    c -> ComplaintStrategyFactory.findOptionally(c)
                            .map(strategy -> !strategy.getPlatforms().isEmpty())
                            .orElse(false));
            if (!complaintSupported) {
                continue;
            }
            try {
                int count = paymentContext.runAs(() -> {
                    paymentContext.setMchNo(merchant.getMchNo());
                    return complaintService.syncComplaints(merchant.getMchNo(), merchant.getChannelMchNo(),
                            merchant.getProduct(), channel, start, end);
                });
                if (count > 0) {
                    log.info("投诉同步渠道商户 mchNo={}, channelMchNo={}, product={}, 本轮 {} 条",
                            merchant.getMchNo(), merchant.getChannelMchNo(), merchant.getProduct(), count);
                }
                totalCount += count;
            } catch (Exception e) {
                // 单个渠道商户失败不阻断整批(凭证未配置/通道异常等)
                log.warn("投诉同步跳过 mchNo={}, channelMchNo={}", merchant.getMchNo(), merchant.getChannelMchNo(), e);
            }
        }
        log.info("投诉同步完成, 本轮新增/更新 {} 条", totalCount);
    }
}
