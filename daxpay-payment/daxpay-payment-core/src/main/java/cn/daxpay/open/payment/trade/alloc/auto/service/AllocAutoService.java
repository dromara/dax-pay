package cn.daxpay.open.payment.trade.alloc.auto.service;

import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.strategy.alloc.AbsAllocStrategy;
import cn.daxpay.open.payment.strategy.alloc.AllocStrategyFactory;
import cn.daxpay.open.payment.trade.alloc.auto.dao.AllocAutoRuleManager;
import cn.daxpay.open.payment.trade.alloc.auto.dao.AllocAutoTaskManager;
import cn.daxpay.open.payment.trade.alloc.auto.entity.AllocAutoRule;
import cn.daxpay.open.payment.trade.alloc.auto.entity.AllocAutoTask;
import cn.daxpay.open.payment.trade.alloc.auto.enums.AllocAutoTaskStatusEnum;
import cn.daxpay.open.payment.trade.alloc.auto.mq.AllocAutoProducer;
import cn.daxpay.open.payment.trade.alloc.entity.AllocOrder;
import cn.daxpay.open.payment.trade.alloc.enums.AllocFinishModeEnum;
import cn.daxpay.open.payment.trade.alloc.enums.AllocOrderStatusEnum;
import cn.daxpay.open.payment.trade.alloc.enums.TradeAllocStatusEnum;
import cn.daxpay.open.payment.trade.alloc.group.bo.AllocGroupAllocItemBo;
import cn.daxpay.open.payment.trade.alloc.group.dao.AllocGroupManager;
import cn.daxpay.open.payment.trade.alloc.group.entity.AllocGroup;
import cn.daxpay.open.payment.trade.alloc.group.service.AllocGroupService;
import cn.daxpay.open.payment.trade.alloc.param.AllocFinishParam;
import cn.daxpay.open.payment.trade.alloc.param.AllocParam;
import cn.daxpay.open.payment.trade.alloc.runtime.bo.AllocatableContainer;
import cn.daxpay.open.payment.trade.alloc.runtime.service.AllocAssistService;
import cn.daxpay.open.payment.trade.alloc.runtime.service.AllocCapabilityService;
import cn.daxpay.open.payment.trade.alloc.runtime.service.AllocFinishService;
import cn.daxpay.open.payment.trade.alloc.runtime.service.AllocStartService;
import cn.daxpay.open.payment.trade.enums.PayFundStatusEnum;
import cn.daxpay.open.payment.trade.enums.PayTradeTypeEnum;
import cn.daxpay.open.payment.trade.order.dao.GatewayPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.NormalPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.dao.RefundOrderManager;
import cn.daxpay.open.payment.trade.order.entity.GatewayPayOrder;
import cn.daxpay.open.payment.trade.order.entity.NormalPayOrder;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.platform.common.i18n.util.BizErrorMessageUtil;
import cn.daxpay.open.platform.common.i18n.util.I18nUtil;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.exception.BizException;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.ChannelResultUnknownException;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/// # 自动分账执行服务
///
/// 由延迟消息消费([cn.daxpay.open.payment.trade.alloc.auto.consumer.AllocAutoConsumer])
/// 与兜底定时任务([cn.daxpay.open.payment.trade.alloc.auto.job.AllocAutoTaskJob])共同驱动。
///
/// ## 执行流程
/// 1. 任务 CAS: pending → processing(非待执行直接返回, 重复消息/补发并发只推进一次);
/// 2. 执行前校验(不满足即收敛, 均写 reason):
///    a. 交易不存在/非成功 → 跳过; b. alloc_status 非 none(已人工分账/完结) → 跳过;
///    c. 存在在途退款 → 改期 5 分钟(超过 5 次放弃); d. 已全额退款 → 先完结解冻再跳过;
///    e. 规则停用/删除 → 跳过; f. 组已删/成员全失效 → 先完结解冻再跳过; g. 可分金额不足 → 先完结解冻再跳过;
///    h. 通道最小间隔未到 → 改期到满足间隔的时刻;
/// 3. 按组解析有效明细(复用 [AllocGroupService#resolveForAlloc]);
/// 4. 调内核 [AllocStartService#start] 建单并调通道(锁/幂等/校验/延迟同步全部沿用);
/// 5. 任务收敛: 已发起 → 完成(结果成功/失败/未知由分账单状态机负责); 建单前或通道明确拒绝 → 失败。
///
/// ## 上下文
/// MQ/定时任务线程无登录态, 入口按任务的 mchNo 装载租户身份后执行
/// (与 [cn.daxpay.open.payment.trade.alloc.runtime.service.AllocSyncService#autoSync] 同范式)。
@Slf4j
@Service
@RequiredArgsConstructor
public class AllocAutoService {

    /// 在途退款改期间隔(分钟)
    private static final int REFUND_RESCHEDULE_MINUTES = 5;

    /// 最大执行次数(改期/回滚累计超过则放弃自动分账)
    private static final int MAX_EXEC_COUNT = 5;

    /// 自动分账单号前缀(确定性单号配合 bizAllocNo 幂等查重保证同单不重复建单)
    private static final String AUTO_BIZ_ALLOC_PREFIX = "AUTO-";

    /// 自动完结单号前缀(超时解冻/全额退款/无接收方收尾, 确定性单号保证幂等)
    private static final String AUTO_END_BIZ_ALLOC_PREFIX = "AUTOEND-";

    /// 处理说明字段长度上限(pay_alloc_auto_task.reason varchar(255))
    private static final int REASON_MAX_LENGTH = 240;

    /// 商户分账单号长度上限(pay_alloc_order.biz_alloc_no varchar(100))
    private static final int BIZ_ALLOC_NO_MAX_LENGTH = 100;

    private final AllocAutoTaskManager allocAutoTaskManager;
    private final AllocAutoRuleManager allocAutoRuleManager;
    private final AllocGroupManager allocGroupManager;
    private final AllocGroupService allocGroupService;
    private final AllocStartService allocStartService;
    private final AllocFinishService allocFinishService;
    private final AllocAssistService allocAssistService;
    private final AllocCapabilityService allocCapabilityService;
    private final AllocAutoProducer allocAutoProducer;
    private final PayTradeManager payTradeManager;
    private final NormalPayOrderManager normalPayOrderManager;
    private final GatewayPayOrderManager gatewayPayOrderManager;
    private final RefundOrderManager refundOrderManager;
    private final PaymentContext paymentContext;

    /// 执行自动分账任务(延迟消息/兜底补发入口, 无 HTTP 上下文)
    ///
    /// @param tradeNo 原支付资金交易号
    public void execute(String tradeNo) {
        if (StrUtil.isBlank(tradeNo)) {
            return;
        }
        AllocAutoTask task = allocAutoTaskManager.findByTradeNoNotTenant(tradeNo).orElse(null);
        if (task == null) {
            log.warn("自动分账任务不存在, 忽略消息: tradeNo={}", tradeNo);
            return;
        }
        // 仅待执行可推进(完成/跳过/失败/执行中一律直接返回, 幂等)
        if (!Objects.equals(task.getStatus(), AllocAutoTaskStatusEnum.PENDING.getCode())) {
            log.debug("自动分账任务非待执行, 跳过: tradeNo={}, status={}", tradeNo, task.getStatus());
            return;
        }
        if (StrUtil.isBlank(task.getMchNo())) {
            log.error("自动分账任务缺少商户号, 无法装载租户上下文: tradeNo={}", tradeNo);
            return;
        }
        // 装载租户身份后执行(读写 pay_trade/pay_refund_order/pay_alloc_* 均受 mch_no 隔离)
        paymentContext.runAs(() -> {
            paymentContext.setMchNo(task.getMchNo());
            this.executeWithContext(task.getId());
        });
    }

    /// 超时解冻: 对超过冻结期仍待分账的订单发起完结解冻(幂等, 确定性单号 AUTOEND-{tradeNo})
    ///
    /// 由兜底任务调用, 调用方须已装载租户上下文; 单号确定 + 幂等查重保证重复扫描不重复完结。
    ///
    /// @return true=本次新发起完结
    public boolean finishTimedOutAlloc(PayTrade trade) {
        if (trade == null || StrUtil.isBlank(trade.getTradeNo()) || StrUtil.isBlank(trade.getMchNo())) {
            return false;
        }
        return this.finishOrder(trade, trade.getMchNo(), AUTO_END_BIZ_ALLOC_PREFIX + trade.getTradeNo(),
                this.msg("enum.alloc_order_type.finish"));
    }

    // ===== 执行编排 =====

    /// 上下文内执行(CAS 抢占 + 异常兜底收敛)
    private void executeWithContext(Long taskId) {
        // CAS: pending → processing, 并发重复消息只有一个线程能推进
        if (!allocAutoTaskManager.casToProcessing(taskId)) {
            log.info("自动分账任务已被其他线程领取或非待执行: taskId={}", taskId);
            return;
        }
        AllocAutoTask task = allocAutoTaskManager.findById(taskId).orElse(null);
        if (task == null) {
            return;
        }
        try {
            this.doExecute(task);
        } catch (Exception e) {
            // 兜底收敛: 仅当存在非 fail 的有效分账单(processing/success/partial)时按"已发起"完成,
            // 历史仅 fail 单据不视为已发起, 置失败允许后续人工重跑生成新单号重试
            AllocOrder activeOrder = this.findActiveOrder(
                    task.getTradeNo(), task.getMchNo(), this.bizAllocNo(task.getTradeNo()));
            if (activeOrder != null) {
                log.warn("自动分账任务执行异常但存在有效分账单, 按已发起收敛: tradeNo={}, allocNo={}",
                        task.getTradeNo(), activeOrder.getAllocNo(), e);
                this.done(task, activeOrder.getAllocNo(), null);
                return;
            }
            log.error("自动分账任务执行异常: tradeNo={}", task.getTradeNo(), e);
            this.failed(task, null, this.resolveErrorMsg(e));
        }
    }

    /// 执行前校验 + 按组解析 + 调内核发起
    private void doExecute(AllocAutoTask task) {
        String tradeNo = task.getTradeNo();
        PayTrade trade = payTradeManager.findByTradeNo(tradeNo).orElse(null);
        // a. 交易不存在/非支付成功
        if (trade == null || !Objects.equals(trade.getStatus(), PayFundStatusEnum.SUCCESS.getCode())) {
            this.skipped(task, this.msg("pay.error.alloc.autoTradeNotAllocatable"));
            return;
        }
        // b. 已人工处理(已发起分账/已完结/已降级普通收款)
        if (!Objects.equals(trade.getAllocStatus(), TradeAllocStatusEnum.NONE.getCode())) {
            this.skipped(task, this.msg("pay.error.alloc.autoTradeNotAllocatable"));
            return;
        }
        // c. 在途退款: 改期, 超过上限放弃(退款未落定前分账可能触发资金垫付风险)
        if (refundOrderManager.existsProgressByTradeNo(tradeNo)) {
            this.rescheduleForRefund(task);
            return;
        }
        // d. 已全额退款: 先完结解冻再跳过(资金无接收方, 冻结只会拖到通道自动解冻)
        if (this.isFullyRefunded(trade)) {
            this.finishOrder(trade, task.getMchNo(), AUTO_END_BIZ_ALLOC_PREFIX + tradeNo,
                    this.msg("pay.error.alloc.autoTradeNotAllocatable"));
            this.skipped(task, this.msg("pay.error.alloc.autoTradeNotAllocatable"));
            return;
        }
        // e. 规则已停用或已删除: 跳过(资金仍冻结, 由超时解冻兜底)
        AllocAutoRule rule = task.getRuleId() == null
                ? null
                : allocAutoRuleManager.findById(task.getRuleId()).orElse(null);
        if (rule == null || !Boolean.TRUE.equals(rule.getEnabled())) {
            this.skipped(task, this.msg("pay.error.alloc.autoRuleNotFound"));
            return;
        }
        // h. 通道最小间隔未到(规则延迟已按取大处理, 此处防御补发/改期早于间隔的场景)
        OffsetDateTime earliest = this.resolveEarliestAllocTime(trade);
        if (earliest != null && earliest.isAfter(OffsetDateTime.now())) {
            int minDelay = AllocStrategyFactory.findOptionally(trade.getChannel())
                    .map(AbsAllocStrategy::getMinDelaySecondsAfterPay)
                    .orElse(0);
            this.reschedule(task, earliest, this.msg("pay.error.alloc.minDelayNotReached", minDelay));
            return;
        }
        // 原支付容器(应用号/归属): 缺失属数据异常, 无法完结也无从发起
        AllocatableContainer container = this.resolveContainer(trade);
        if (container == null) {
            this.skipped(task, this.msg("pay.error.alloc.orderNotFound"));
            return;
        }
        // 产品维度不支持发起分账(服务商产品暂无独立分账策略): 直接跳过, 不发起也不完结解冻。
        // 规则配置层已放开服务商产品(supportsConfig), 在此按发起口径收口, 避免误走直连策略完结。
        ProductEnum product = ProductEnum.findByCodeOrNull(container.getProduct());
        if (product == null || !allocCapabilityService.supports(product)) {
            this.skipped(task, this.msg("pay.error.alloc.unsupported"));
            return;
        }
        // f. 分账组已删除: 先完结解冻再跳过
        AllocGroup group = task.getGroupId() == null
                ? null
                : allocGroupManager.findById(task.getGroupId()).orElse(null);
        if (group == null) {
            this.finishOrder(trade, task.getMchNo(), AUTO_END_BIZ_ALLOC_PREFIX + tradeNo,
                    this.msg("pay.error.alloc.autoGroupDisabled"));
            this.skipped(task, this.msg("pay.error.alloc.autoGroupDisabled"));
            return;
        }
        // g. 可分基数不足: 不能再分, 先完结解冻
        long allocatableAmount = allocStartService.resolveAllocatableAmount(trade);
        if (allocatableAmount <= 0) {
            this.finishOrder(trade, task.getMchNo(), AUTO_END_BIZ_ALLOC_PREFIX + tradeNo,
                    this.msg("pay.error.alloc.autoAmountInsufficient"));
            this.skipped(task, this.msg("pay.error.alloc.autoAmountInsufficient"));
            return;
        }
        // g. 按组解析有效明细(成员绑定状态/应用维度/比例折算/0 剔除均为组服务口径), 无有效成员则完结解冻
        List<AllocGroupAllocItemBo> items;
        try {
            items = allocGroupService.resolveForAlloc(group.getGroupNo(), trade.getChannelMchNo(),
                    container.getChannelAppId(), allocatableAmount).getItems();
        } catch (BizInfoException e) {
            log.info("自动分账无适用接收方, 发起完结解冻: tradeNo={}, groupNo={}, reason={}",
                    tradeNo, group.getGroupNo(), e.getMessage());
            this.finishOrder(trade, task.getMchNo(), AUTO_END_BIZ_ALLOC_PREFIX + tradeNo,
                    this.msg("pay.error.alloc.groupNoReceiverAvailable"));
            this.skipped(task, this.msg("pay.error.alloc.groupNoReceiverAvailable"));
            return;
        }
        if (items == null || items.isEmpty()) {
            this.finishOrder(trade, task.getMchNo(), AUTO_END_BIZ_ALLOC_PREFIX + tradeNo,
                    this.msg("pay.error.alloc.groupNoReceiverAvailable"));
            this.skipped(task, this.msg("pay.error.alloc.groupNoReceiverAvailable"));
            return;
        }
        // 幂等与失败重试判定: 存在非 fail 单据(processing/success/partial)直接收敛,
        // 历史仅存在 fail 单据时按重试次数生成新 bizAllocNo(-R{n})允许再次发起
        String baseBizAllocNo = this.bizAllocNo(tradeNo);
        BizAllocAttempt attempt = this.resolveNextBizAllocAttempt(tradeNo, task.getMchNo(), baseBizAllocNo);
        if (attempt.activeOrder() != null) {
            this.done(task, attempt.activeOrder().getAllocNo(), null);
            return;
        }
        String bizAllocNo = attempt.nextBizAllocNo();
        // 调内核发起(锁/幂等/校验/建单/调通道/注册延迟同步全部沿用), 自动分账固定"分账即完结"
        AllocParam param = new AllocParam()
                .setMchNo(task.getMchNo())
                .setTradeNo(tradeNo)
                .setBizAllocNo(bizAllocNo)
                // 分账单标题取分账单类型枚举文案(与手动发起同口径, 避免硬编码文案)
                .setTitle(this.msg("enum.alloc_order_type.alloc"))
                .setGroupNo(group.getGroupNo())
                .setFinishMode(AllocFinishModeEnum.AUTO.getCode());
        try {
            String allocNo = allocStartService.start(param);
            this.done(task, allocNo, null);
        } catch (ChannelResultUnknownException e) {
            // 结果未知: 通道可能已受理, 保持分账单 processing 由延迟同步推进, 任务按"已发起"收敛
            log.warn("自动分账发起结果未知, 交由同步纠正: tradeNo={}", tradeNo, e);
            AllocOrder created = allocAssistService.findByBizAllocNo(bizAllocNo, task.getMchNo()).orElse(null);
            this.done(task, created != null ? created.getAllocNo() : null, null);
        } catch (BizException e) {
            // 通道明确拒绝(内核已置分账单 fail 并回退原支付状态)或建单前校验失败
            String errorMsg = this.resolveErrorMsg(e);
            log.warn("自动分账发起失败: tradeNo={}, reason={}", tradeNo, errorMsg);
            AllocOrder failedOrder = allocAssistService.findByBizAllocNo(bizAllocNo, task.getMchNo()).orElse(null);
            this.failed(task, failedOrder != null ? failedOrder.getAllocNo() : null, errorMsg);
        }
    }

    // ===== 任务状态收敛 =====

    /// 完成(分账单已发起)
    private void done(AllocAutoTask task, String allocNo, String reason) {
        allocAutoTaskManager.casToFinish(task.getId(), AllocAutoTaskStatusEnum.DONE, allocNo, this.truncate(reason));
        log.info("自动分账任务完成: tradeNo={}, allocNo={}, reason={}", task.getTradeNo(), allocNo, reason);
    }

    /// 跳过(不需要分账)
    private void skipped(AllocAutoTask task, String reason) {
        allocAutoTaskManager.casToFinish(task.getId(), AllocAutoTaskStatusEnum.SKIPPED, null, this.truncate(reason));
        log.info("自动分账任务跳过: tradeNo={}, reason={}", task.getTradeNo(), reason);
    }

    /// 失败(建单前异常或通道明确拒绝, 可人工重新执行)
    private void failed(AllocAutoTask task, String allocNo, String reason) {
        allocAutoTaskManager.casToFinish(task.getId(), AllocAutoTaskStatusEnum.FAILED, allocNo, this.truncate(reason));
        log.warn("自动分账任务失败: tradeNo={}, reason={}", task.getTradeNo(), reason);
    }

    /// 在途退款改期(顺延 5 分钟, 超过上限放弃自动分账)
    private void rescheduleForRefund(AllocAutoTask task) {
        int execCount = (task.getExecCount() != null ? task.getExecCount() : 0) + 1;
        String reason = this.msg("pay.error.alloc.autoTradeNotAllocatable");
        if (execCount > MAX_EXEC_COUNT) {
            this.skipped(task, reason);
            return;
        }
        OffsetDateTime planTime = OffsetDateTime.now().plusMinutes(REFUND_RESCHEDULE_MINUTES);
        this.doReschedule(task, planTime, execCount, reason);
    }

    /// 改期到指定时刻(通道最小间隔未到)
    private void reschedule(AllocAutoTask task, OffsetDateTime planTime, String reason) {
        int execCount = (task.getExecCount() != null ? task.getExecCount() : 0) + 1;
        if (execCount > MAX_EXEC_COUNT) {
            this.skipped(task, reason);
            return;
        }
        this.doReschedule(task, planTime, execCount, reason);
    }

    /// 改期落库并重投延迟消息(回滚 pending 成功才投, 避免重复消息)
    private void doReschedule(AllocAutoTask task, OffsetDateTime planTime, int execCount, String reason) {
        if (!allocAutoTaskManager.casToPending(task.getId(), planTime, execCount, this.truncate(reason))) {
            log.info("自动分账任务改期未生效(状态已变更): tradeNo={}", task.getTradeNo());
            return;
        }
        int delaySeconds = (int) Math.max(Duration.between(OffsetDateTime.now(), planTime).getSeconds(), 0);
        allocAutoProducer.sendDelay(task.getTradeNo(), delaySeconds);
        log.info("自动分账任务改期: tradeNo={}, planTime={}, execCount={}, reason={}",
                task.getTradeNo(), planTime, execCount, reason);
    }

    // ===== 内部方法 =====

    /// 发起完结解冻(幂等: 存在非 fail 完结单直接跳过; 历史仅 fail 单据时按 -R{n} 生成新单号重试)
    private boolean finishOrder(PayTrade trade, String mchNo, String baseBizAllocNo, String description) {
        BizAllocAttempt attempt = this.resolveNextBizAllocAttempt(trade.getTradeNo(), mchNo, baseBizAllocNo);
        if (attempt.activeOrder() != null) {
            log.debug("有效完结单已存在, 跳过重复发起: tradeNo={}, allocNo={}, status={}",
                    trade.getTradeNo(), attempt.activeOrder().getAllocNo(), attempt.activeOrder().getStatus());
            return false;
        }
        String bizAllocNo = attempt.nextBizAllocNo();
        try {
            AllocFinishParam param = new AllocFinishParam()
                    .setMchNo(mchNo)
                    .setTradeNo(trade.getTradeNo())
                    .setBizAllocNo(bizAllocNo)
                    .setDescription(description);
            allocFinishService.finish(param);
            log.info("自动分账收尾完结已发起: tradeNo={}, bizAllocNo={}", trade.getTradeNo(), bizAllocNo);
            return true;
        } catch (Exception e) {
            // 完结失败不阻断任务收敛: 资金仍冻结, 由超时解冻任务再次发起或人工处理
            log.warn("自动分账收尾完结发起失败, 资金仍冻结由超时解冻兜底: tradeNo={}, bizAllocNo={}",
                    trade.getTradeNo(), bizAllocNo, e);
            return false;
        }
    }

    /// 查找指定前缀下的有效(非 fail)分账/完结单
    private AllocOrder findActiveOrder(String tradeNo, String mchNo, String baseBizAllocNo) {
        List<AllocOrder> history = allocAssistService.findAllByTradeNoAndBizPrefix(tradeNo, mchNo, baseBizAllocNo);
        return history.stream()
                .filter(o -> !Objects.equals(o.getStatus(), AllocOrderStatusEnum.FAIL.getCode()))
                .findFirst()
                .orElse(null);
    }

    /// 解析下一次自动分账/完结的幂等单号
    ///
    /// - 存在非 fail 单据(processing/success/partial): 返回 activeOrder, 调用方幂等跳过
    /// - 无历史单据: 返回基础单号 baseBizAllocNo
    /// - 历史仅存在 fail 单据: 按重试次数生成 `{base}-R{n}`(保底不超过列宽 100 且避开已占用单号)
    private BizAllocAttempt resolveNextBizAllocAttempt(String tradeNo, String mchNo, String baseBizAllocNo) {
        List<AllocOrder> history = allocAssistService.findAllByTradeNoAndBizPrefix(tradeNo, mchNo, baseBizAllocNo);
        AllocOrder active = history.stream()
                .filter(o -> !Objects.equals(o.getStatus(), AllocOrderStatusEnum.FAIL.getCode()))
                .findFirst()
                .orElse(null);
        if (active != null) {
            return new BizAllocAttempt(active, null);
        }
        if (history.isEmpty()) {
            return new BizAllocAttempt(null, this.fitBizAllocNo(baseBizAllocNo, ""));
        }
        Set<String> used = history.stream()
                .map(AllocOrder::getBizAllocNo)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        int retryIndex = history.size();
        String candidate = this.fitBizAllocNo(baseBizAllocNo, "-R" + retryIndex);
        while (used.contains(candidate)) {
            retryIndex++;
            candidate = this.fitBizAllocNo(baseBizAllocNo, "-R" + retryIndex);
        }
        return new BizAllocAttempt(null, candidate);
    }

    /// 拼接重试后缀并保证总长度不超过 pay_alloc_order.biz_alloc_no 上限(100)
    private String fitBizAllocNo(String base, String suffix) {
        int maxBaseLen = BIZ_ALLOC_NO_MAX_LENGTH - suffix.length();
        String trimmedBase = base.length() > maxBaseLen ? base.substring(0, maxBaseLen) : base;
        return trimmedBase + suffix;
    }

    /// 自动分账/完结幂等判定结果(activeOrder 非空则跳过, 否则按 nextBizAllocNo 发起)
    private record BizAllocAttempt(AllocOrder activeOrder, String nextBizAllocNo) {}

    /// 是否已全额退款(可退金额归零; 字段为空按未退款处理, 与发起校验口径一致)
    private boolean isFullyRefunded(PayTrade trade) {
        if (trade.getRefundableBalance() == null) {
            return false;
        }
        return trade.getRefundableBalance() <= 0;
    }

    /// 通道最小间隔允许的最早发起时刻(无支付时间或无策略时返回 null 表示不限制)
    private OffsetDateTime resolveEarliestAllocTime(PayTrade trade) {
        if (trade.getPayTime() == null) {
            return null;
        }
        int minDelay = AllocStrategyFactory.findOptionally(trade.getChannel())
                .map(AbsAllocStrategy::getMinDelaySecondsAfterPay)
                .orElse(0);
        if (minDelay <= 0) {
            return null;
        }
        return trade.getPayTime().plusSeconds(minDelay);
    }

    /// 按 tradeType 解析原支付容器(normal / gateway)
    private AllocatableContainer resolveContainer(PayTrade trade) {
        if (Objects.equals(trade.getTradeType(), PayTradeTypeEnum.GATEWAY.getCode())) {
            GatewayPayOrder gateway = gatewayPayOrderManager.findById(trade.getContainerId()).orElse(null);
            return gateway;
        }
        NormalPayOrder normal = normalPayOrderManager.findById(trade.getContainerId()).orElse(null);
        return normal;
    }

    /// 自动分账单号(确定性: 同单重试命中 bizAllocNo 幂等查重, 不会重复建单)
    private String bizAllocNo(String tradeNo) {
        return AUTO_BIZ_ALLOC_PREFIX + tradeNo;
    }

    /// 异常文案解析(按固定中文翻译, 落库文案不随请求语言变化)
    private String resolveErrorMsg(Throwable e) {
        return BizErrorMessageUtil.resolve(e);
    }

    /// i18n 文案(落库/日志固定中文, 不受请求语言影响)
    private String msg(String key, Object... args) {
        return I18nUtil.get(key, Locale.CHINA, args);
    }

    /// 说明字段截断(超长截断, 避免撑爆 varchar(255))
    private String truncate(String reason) {
        if (reason == null) {
            return null;
        }
        if (reason.length() <= REASON_MAX_LENGTH) {
            return reason;
        }
        return reason.substring(0, REASON_MAX_LENGTH);
    }
}
