package cn.daxpay.open.payment.trade.alloc.auto.mq;

import cn.daxpay.open.payment.trade.runtime.mq.PayArtemisConstants;
import cn.daxpay.open.platform.common.artemis.service.ArtemisTemplateService;
import cn.daxpay.open.platform.common.json.util.JacksonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/// # 自动分账任务消息发送助手
///
/// 两条投递路径共用: 支付成功监听器建任务后按计划时间延时投递; 兜底任务补发时按 0 秒即时投递。
///
/// **失败策略: 全链 try-catch 吞掉, 任何异常仅 log.warn, 绝不影响支付主链路**;
/// 漏投由任务表与兜底定时任务(plan_time 已过仍待执行的补发)兜底, 不依赖 MQ 至少一次投递。
@Slf4j
@Service
@RequiredArgsConstructor
public class AllocAutoProducer {

    private final ArtemisTemplateService artemisTemplateService;

    /// 发送自动分账任务延时消息(失败仅告警, 由兜底补发任务重投)
    ///
    /// @param tradeNo      原支付资金交易号
    /// @param delaySeconds 延迟秒数(0 表示即时投递)
    public void sendDelay(String tradeNo, int delaySeconds) {
        try {
            AllocAutoMessage message = new AllocAutoMessage().setTradeNo(tradeNo);
            artemisTemplateService.sendDelay(PayArtemisConstants.ALLOC_AUTO_QUEUE,
                    JacksonUtil.toJson(message), Math.max(delaySeconds, 0));
        } catch (Exception e) {
            // 消息投递失败不阻断支付成功链路, 漏投由兜底任务按 plan_time 补发
            log.warn("自动分账任务消息投递失败, 由兜底任务补发: tradeNo={}, delay={}s", tradeNo, delaySeconds, e);
        }
    }
}
