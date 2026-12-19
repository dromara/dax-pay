package cn.daxpay.open.payment.trade.runtime.consumer;

import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.trade.enums.PayFundStatusEnum;
import cn.daxpay.open.payment.trade.enums.PayTradeTypeEnum;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.runtime.mq.PayArtemisConstants;
import cn.daxpay.open.payment.trade.runtime.service.sync.PaySyncService;
import cn.daxpay.open.platform.common.config.properties.PlatformConfigProperties;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;

/// 仅补查仍在处理中的普通交易。失败、关闭及撤销交易由原有终态发现任务独立处理。
@Slf4j
@Component
@RequiredArgsConstructor
public class NormalShortSyncConsumer {

    private final PayTradeManager trades;
    private final PaymentContext context;
    private final PaySyncService sync;
    private final PlatformConfigProperties config;

    @JmsListener(destination = PayArtemisConstants.NORMAL_SHORT_SYNC_QUEUE)
    public void onMessage(String tradeNo) {
        if (!config.isTradeSyncEnabled() || !config.isTradeShortSyncEnabled() || StrUtil.isBlank(tradeNo)) {
            return;
        }
        try {
            var trade = trades.findByTradeNoNotTenant(tradeNo).orElse(null);
            if (trade == null || !PayTradeTypeEnum.NORMAL.getCode().equals(trade.getTradeType())
                    || !PayFundStatusEnum.PROCESSING.getCode().equals(trade.getStatus())
                    || StrUtil.isBlank(trade.getMchNo()) || trade.getCreateTime() == null
                    || !trade.getCreateTime().isAfter(OffsetDateTime.now().minusMinutes(1))) {
                return;
            }
            // 只信任数据库中的商户标识。与常规定时同步共用交易锁、暂停判断和事务。
            context.runAs(() -> {
                context.setMchNo(trade.getMchNo());
                sync.syncPayOrderFromJob(trade);
            });
        } catch (Exception e) {
            log.warn("首分钟补查失败，等待下一次同步，tradeNo={}", tradeNo, e);
        }
    }
}
