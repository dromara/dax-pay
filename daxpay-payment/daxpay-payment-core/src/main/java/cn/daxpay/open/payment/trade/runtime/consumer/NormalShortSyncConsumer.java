package cn.daxpay.open.payment.trade.runtime.consumer;

import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.trade.enums.PayFundStatusEnum;
import cn.daxpay.open.payment.trade.enums.PayTradeTypeEnum;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.runtime.mq.CloseRecoverySyncMessage;
import cn.daxpay.open.payment.trade.runtime.mq.PayArtemisConstants;
import cn.daxpay.open.payment.trade.runtime.service.sync.PaySyncService;
import cn.daxpay.open.platform.common.config.properties.PlatformConfigProperties;
import cn.daxpay.open.platform.common.json.util.JacksonUtil;
import cn.daxpay.open.platform.core.enums.pay.pay.CloseTypeEnum;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;

/// 仅补查仍在处理中的普通和网关交易。失败、关闭及撤销交易由原有终态发现任务独立处理。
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
        if (!enabled()) {
            return;
        }
        probe(tradeNo, null);
    }

    @JmsListener(destination = PayArtemisConstants.CLOSE_RECOVERY_SYNC_QUEUE)
    public void onCloseRecoveryMessage(String body) {
        if (!enabled() || StrUtil.isBlank(body)) {
            return;
        }
        try {
            var message = JacksonUtil.toBean(body, CloseRecoverySyncMessage.class);
            if (message != null && message.createdAt() != null
                    && (message.channelAction() == CloseTypeEnum.CLOSE || message.channelAction() == CloseTypeEnum.CANCEL)
                    && message.createdAt().isAfter(OffsetDateTime.now().minusMinutes(1))) {
                probe(message.tradeNo(), message.channelAction());
            }
        } catch (Exception e) {
            log.warn("关单补查消息解析失败，等待常规同步", e);
        }
    }

    private boolean enabled() {
        return config.isTradeSyncEnabled() && config.isTradeShortSyncEnabled();
    }

    private void probe(String tradeNo, CloseTypeEnum channelAction) {
        if (StrUtil.isBlank(tradeNo)) {
            return;
        }
        boolean closeRecovery = channelAction != null;
        try {
            var trade = trades.findByTradeNoNotTenant(tradeNo).orElse(null);
            if (trade == null || (!PayTradeTypeEnum.NORMAL.getCode().equals(trade.getTradeType())
                    && !PayTradeTypeEnum.GATEWAY.getCode().equals(trade.getTradeType()))
                    || !PayFundStatusEnum.PROCESSING.getCode().equals(trade.getStatus())
                    || StrUtil.isBlank(trade.getMchNo())) {
                return;
            }
            if (!closeRecovery && (trade.getCreateTime() == null
                    || !trade.getCreateTime().isAfter(OffsetDateTime.now().minusMinutes(1)))) {
                return;
            }
            // 只信任数据库中的商户标识。与常规定时同步共用交易锁、暂停判断和事务。
            context.runAs(() -> {
                context.setMchNo(trade.getMchNo());
                if (closeRecovery) {
                    sync.syncCloseResult(trade, channelAction);
                } else {
                    sync.syncPayOrderFromJob(trade);
                }
            });
        } catch (Exception e) {
            log.warn("交易补查失败，等待下一次同步，tradeNo={}, closeRecovery={}", tradeNo, closeRecovery, e);
        }
    }
}
