package cn.daxpay.open.payment.trade.runtime.service.pay.normal;

import cn.daxpay.open.payment.common.util.PayBarCodeUtil;
import cn.daxpay.open.payment.trade.runtime.mq.CloseRecoverySyncMessage;
import cn.daxpay.open.payment.trade.runtime.mq.PayArtemisConstants;
import cn.daxpay.open.platform.common.artemis.service.ArtemisTemplateService;
import cn.daxpay.open.platform.common.config.properties.PlatformConfigProperties;
import cn.daxpay.open.platform.common.json.util.JacksonUtil;
import cn.daxpay.open.platform.core.enums.pay.pay.CloseTypeEnum;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/// 普通支付和网关支付短周期补查。消息以交易号定位，禁止携带付款码。
@Slf4j
@Service
@RequiredArgsConstructor
public class NormalShortSync {

    private static final int[] DELAYS = {5, 15, 30};
    private final ArtemisTemplateService artemis;
    private final PlatformConfigProperties config;

    public void scheduleBarcode(String tradeNo, String method, boolean complete) {
        if (!complete && PayBarCodeUtil.isBarcodeMethod(method)) {
            schedule(tradeNo);
        }
    }

    public void schedule(String tradeNo) {
        if (!config.isTradeSyncEnabled() || !config.isTradeShortSyncEnabled() || StrUtil.isBlank(tradeNo)) {
            return;
        }
        sendProbes(PayArtemisConstants.NORMAL_SHORT_SYNC_QUEUE, tradeNo, tradeNo);
    }

    /// 关单结果查证沿用补查开关，消息的时效从本次关单失败算起。
    public void scheduleCloseRecovery(String tradeNo, CloseTypeEnum channelAction) {
        if (!config.isTradeSyncEnabled() || !config.isTradeShortSyncEnabled() || StrUtil.isBlank(tradeNo)) {
            return;
        }
        try {
            var message = new CloseRecoverySyncMessage(tradeNo, OffsetDateTime.now(ZoneOffset.UTC), channelAction);
            sendProbes(PayArtemisConstants.CLOSE_RECOVERY_SYNC_QUEUE, JacksonUtil.toJson(message), tradeNo);
        } catch (Exception e) {
            log.warn("关单补查消息准备失败，等待常规同步，tradeNo={}", tradeNo, e);
        }
    }

    private void sendProbes(String address, String body, String tradeNo) {
        for (int seconds : DELAYS) {
            try {
                artemis.sendDelay(address, body, seconds);
            } catch (Exception e) {
                // 发送失败时停止本次批量投递，常规定时任务仍会扫描，不能改变下单结果。
                log.warn("支付补查消息投递失败，等待常规同步，tradeNo={}", tradeNo, e);
                return;
            }
        }
    }
}
