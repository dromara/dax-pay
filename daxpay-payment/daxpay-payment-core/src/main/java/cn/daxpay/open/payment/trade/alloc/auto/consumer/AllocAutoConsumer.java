package cn.daxpay.open.payment.trade.alloc.auto.consumer;

import cn.daxpay.open.payment.trade.alloc.auto.mq.AllocAutoMessage;
import cn.daxpay.open.payment.trade.alloc.auto.service.AllocAutoService;
import cn.daxpay.open.payment.trade.runtime.mq.PayArtemisConstants;
import cn.daxpay.open.platform.common.json.util.JacksonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

/// # 自动分账任务消息消费者
///
/// 幂等保障: [AllocAutoService#execute] 以任务状态条件更新(pending → processing)抢占,
/// 重复投递/补发并发到达时只有一个线程能推进, 其余直接返回。
/// 异常处理: 消费失败只记 error 日志, 不向上抛出, 避免触发 JMS 默认重试风暴;
/// 漏投与执行中超时由兜底定时任务([cn.daxpay.open.payment.trade.alloc.auto.job.AllocAutoTaskJob])恢复重投。
/// 全局开关: `daxpay.platform.config.alloc-auto-task-enabled`(默认 true, 与兜底任务同开关)。
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "daxpay.platform.config",
        name = "alloc-auto-task-enabled", havingValue = "true", matchIfMissing = true)
public class AllocAutoConsumer {

    private final AllocAutoService allocAutoService;

    @JmsListener(destination = PayArtemisConstants.ALLOC_AUTO_QUEUE)
    public void onMessage(String json) {
        AllocAutoMessage message;
        try {
            // 统一 Text 传输, 消费端手动反序列化为目标类型
            message = JacksonUtil.toBean(json, AllocAutoMessage.class);
        } catch (Exception e) {
            // 消息体解析失败属于毒消息, 直接丢弃避免无限重试
            log.warn("自动分账任务消息解析失败, 丢弃: json={}, error={}", json, e.getMessage());
            return;
        }
        try {
            allocAutoService.execute(message.getTradeNo());
        } catch (Exception e) {
            // 不向上抛出, 避免 JMS 重试风暴; 漏单由定时任务兜底
            log.error("自动分账任务处理失败, tradeNo={}", message.getTradeNo(), e);
        }
    }
}
