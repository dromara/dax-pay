package cn.daxpay.open.payment.trade.runtime.service.pay.normal;

import cn.daxpay.open.payment.common.util.PayBarCodeUtil;
import cn.daxpay.open.payment.trade.runtime.mq.PayArtemisConstants;
import cn.daxpay.open.platform.common.artemis.service.ArtemisTemplateService;
import cn.daxpay.open.platform.common.config.properties.PlatformConfigProperties;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/// 普通支付首分钟补查。消息仅携带交易号，禁止携带付款码。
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
        for (int seconds : DELAYS) {
            try {
                artemis.sendDelay(PayArtemisConstants.NORMAL_SHORT_SYNC_QUEUE, tradeNo, seconds);
            } catch (Exception e) {
                // 发送失败时停止本次批量投递，常规定时任务仍会扫描，不能改变下单结果。
                log.warn("支付补查消息投递失败，等待常规同步，tradeNo={}", tradeNo, e);
                return;
            }
        }
    }
}
