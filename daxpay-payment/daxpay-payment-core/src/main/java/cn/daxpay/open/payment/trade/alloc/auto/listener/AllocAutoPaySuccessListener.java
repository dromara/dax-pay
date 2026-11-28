package cn.daxpay.open.payment.trade.alloc.auto.listener;

import cn.daxpay.open.payment.strategy.alloc.AbsAllocStrategy;
import cn.daxpay.open.payment.strategy.alloc.AllocStrategyFactory;
import cn.daxpay.open.payment.trade.alloc.auto.dao.AllocAutoTaskManager;
import cn.daxpay.open.payment.trade.alloc.auto.entity.AllocAutoRule;
import cn.daxpay.open.payment.trade.alloc.auto.entity.AllocAutoTask;
import cn.daxpay.open.payment.trade.alloc.auto.enums.AllocAutoTaskStatusEnum;
import cn.daxpay.open.payment.trade.alloc.auto.mq.AllocAutoProducer;
import cn.daxpay.open.payment.trade.alloc.auto.service.AllocAutoRuleService;
import cn.daxpay.open.payment.trade.alloc.enums.TradeAllocStatusEnum;
import cn.daxpay.open.payment.trade.enums.PayTradeTypeEnum;
import cn.daxpay.open.payment.trade.notice.util.NoticeTxUtil;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.entity.GatewayPayOrder;
import cn.daxpay.open.payment.trade.order.entity.NormalPayOrder;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.runtime.event.GatewayPaySuccessEvent;
import cn.daxpay.open.payment.trade.runtime.event.NormalPaySuccessEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Objects;

/// # 自动分账支付成功监听器
///
/// 同步监听 [NormalPaySuccessEvent] 与 [GatewayPaySuccessEvent]
/// ([cn.daxpay.open.payment.trade.runtime.service.pay.common.PayUniHandleService#afterSuccess] 发布,
/// 覆盖回调/同步/人工确认全部成功路径), 命中启用的自动分账规则时建任务并在事务提交后投延迟消息。
///
/// 判定链路: 容器 allocation=true(下单已打标) → 交易 alloc_status=none(待分账) →
/// 按(应用号, 交易通道商户号)存在启用规则 → 建任务(交易号唯一, 重复事件不重复建)。
/// 计划时间 = 支付成功时间 + max(规则延迟, 通道最小间隔), 与手动发起"支付成功 N 秒后方可分账"同口径。
///
/// 本监听器在支付成功事务内执行: 异常一律只记日志, **不得影响支付主流程**;
/// 任务插入与支付成功同事务(回滚则不留任务), 消息在 afterCommit 投递(投递失败由兜底任务按 plan_time 补发)。
@Slf4j
@Service
@RequiredArgsConstructor
public class AllocAutoPaySuccessListener {

    private final PayTradeManager payTradeManager;
    private final AllocAutoRuleService allocAutoRuleService;
    private final AllocAutoTaskManager allocAutoTaskManager;
    private final AllocAutoProducer allocAutoProducer;

    /// 普通订单支付成功
    @EventListener
    public void onNormalPaySuccess(NormalPaySuccessEvent event) {
        NormalPayOrder order = event.getOrder();
        if (order == null) {
            return;
        }
        this.safeHandle(order.getId(), PayTradeTypeEnum.NORMAL.getCode(), order.getMchNo(),
                order.getAppId(), order.getAllocation());
    }

    /// 网关订单支付成功
    @EventListener
    public void onGatewayPaySuccess(GatewayPaySuccessEvent event) {
        GatewayPayOrder order = event.getOrder();
        if (order == null) {
            return;
        }
        this.safeHandle(order.getId(), PayTradeTypeEnum.GATEWAY.getCode(), order.getMchNo(),
                order.getAppId(), order.getAllocation());
    }

    /// 异常兜底: 自动分账是支付成功的旁路能力, 任何异常只记日志不得抛出
    private void safeHandle(Long containerId, String tradeType, String mchNo, String appId, Boolean allocation) {
        try {
            this.handle(containerId, tradeType, mchNo, appId, allocation);
        } catch (Exception e) {
            log.warn("自动分账任务创建失败, 不影响支付主流程: tradeType={}, containerId={}, appId={}",
                    tradeType, containerId, appId, e);
        }
    }

    /// 建任务并事务提交后投延迟消息
    private void handle(Long containerId, String tradeType, String mchNo, String appId, Boolean allocation) {
        // 非分账订单(下单未打标): 不可能自动分账
        if (!Boolean.TRUE.equals(allocation)) {
            return;
        }
        // 容器 → 交易: 同一个容器可能重复收到支付成功事件(回调/同步/人工确认), 后续全部幂等
        PayTrade trade = payTradeManager.findByContainerId(containerId, tradeType).orElse(null);
        if (trade == null) {
            return;
        }
        // 仅待分账可自动发起: 已人工分账/已完结/已降级统不处理
        if (!Objects.equals(trade.getAllocStatus(), TradeAllocStatusEnum.NONE.getCode())) {
            return;
        }
        // 规则判定: 按(应用号, 交易通道商户号)取启用规则, 应用与规则口径一致
        String tradeAppId = trade.getAppId() != null ? trade.getAppId() : appId;
        AllocAutoRule rule = allocAutoRuleService.findEnabled(tradeAppId, trade.getChannelMchNo());
        if (rule == null) {
            return;
        }
        // 交易号唯一索引兜底: 先查一次降噪, 并发重复事件由 DuplicateKeyException 兜住
        String tradeNo = trade.getTradeNo();
        if (allocAutoTaskManager.findByTradeNo(tradeNo).isPresent()) {
            return;
        }
        // 计划时间 = 支付成功时间 + max(规则延迟, 通道最小间隔)
        OffsetDateTime planTime = this.resolvePlanTime(trade, rule);
        AllocAutoTask task = new AllocAutoTask()
                .setTradeNo(tradeNo)
                .setChannelMchNo(trade.getChannelMchNo())
                .setRuleId(rule.getId())
                .setGroupId(rule.getGroupId())
                .setStatus(AllocAutoTaskStatusEnum.PENDING.getCode())
                .setPlanTime(planTime)
                .setExecCount(0);
        // 商户号独立赋值(父类 setter 返回 MchBaseEntity, 禁止链式)
        task.setMchNo(mchNo);
        try {
            allocAutoTaskManager.save(task);
        } catch (DuplicateKeyException e) {
            // 同一交易的并发重复事件: 唯一索引 uk_pay_alloc_auto_task_trade 已兜住
            log.debug("自动分账任务已存在, 跳过重复创建: tradeNo={}", tradeNo);
            return;
        }
        // afterCommit 投递: 支付主事务提交成功后才发任务, 避免"事务回滚但任务已消费"
        int delaySeconds = (int) Duration.between(OffsetDateTime.now(), planTime).getSeconds();
        NoticeTxUtil.afterCommit(() -> allocAutoProducer.sendDelay(tradeNo, delaySeconds));
        log.info("自动分账任务已创建: tradeNo={}, ruleId={}, groupId={}, planTime={}",
                tradeNo, rule.getId(), rule.getGroupId(), planTime);
    }

    /// 计划执行时间(支付成功时间 + max(规则延迟, 通道最小间隔))
    private OffsetDateTime resolvePlanTime(PayTrade trade, AllocAutoRule rule) {
        int ruleDelay = rule.getDelaySeconds() != null ? rule.getDelaySeconds() : 0;
        int minDelay = AllocStrategyFactory.findOptionally(trade.getChannel())
                .map(AbsAllocStrategy::getMinDelaySecondsAfterPay)
                .orElse(0);
        int delaySeconds = Math.max(Math.max(ruleDelay, minDelay), 0);
        // 支付成功时间缺失(异常数据)按当前时刻起算, 避免 null 计划时间导致补发任务永远扫不到
        OffsetDateTime base = trade.getPayTime() != null ? trade.getPayTime() : OffsetDateTime.now();
        return base.plusSeconds(delaySeconds);
    }
}
