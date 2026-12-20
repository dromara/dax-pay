package cn.daxpay.open.payment.trade.notice.service;

import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.common.lock.TradeLockKeys;
import cn.daxpay.open.payment.common.notify.NotifyMessageFacade;
import cn.daxpay.open.payment.trade.enums.GatewayOrderStatusEnum;
import cn.daxpay.open.payment.trade.enums.NormalPayOrderStatusEnum;
import cn.daxpay.open.payment.trade.notice.dao.MchNoticeRecordManager;
import cn.daxpay.open.payment.trade.notice.dao.MchNoticeTaskManager;
import cn.daxpay.open.payment.trade.notice.entity.MchNoticeRecord;
import cn.daxpay.open.payment.trade.notice.entity.MchNoticeTask;
import cn.daxpay.open.payment.trade.notice.payload.NoticeEnvelope;
import cn.daxpay.open.payment.trade.notice.payload.NoticePayloadBuilder;
import cn.daxpay.open.payment.trade.notice.transport.NoticeSendResult;
import cn.daxpay.open.payment.trade.notice.transport.NoticeTransportSender;
import cn.daxpay.open.payment.trade.order.dao.GatewayPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.NormalPayOrderManager;
import cn.daxpay.open.platform.common.redis.lock.LockExecutor;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.enums.pay.notice.NoticeEventEnum;
import cn.daxpay.open.platform.core.enums.pay.notice.NoticeSendTypeEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.daxpay.open.platform.notify.enums.message.NotifyEventEnum;
import cn.daxpay.open.platform.notify.param.message.NotifyMessageSendParam;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/// # 商户出站通知发送引擎
///
/// 唯一负责: 选 PayloadBuilder(按 format) 组装信封 → 选 TransportSender(按 transport) 投递 → 写流水 → 更新任务 → 排期重试
@Slf4j
@Service
public class NoticeSendEngine {

    private static final Set<String> PAY_NEGATIVE_EVENTS = Set.of(
            NoticeEventEnum.PAY_FAIL.getCode(),
            NoticeEventEnum.PAY_CLOSE.getCode(),
            NoticeEventEnum.PAY_CANCEL.getCode(),
            NoticeEventEnum.PAY_TIMEOUT.getCode());

    private final MchNoticeTaskManager taskManager;
    private final MchNoticeRecordManager recordManager;
    private final NoticeRetryPolicy retryPolicy;
    private final NoticeTaskScheduleService scheduleService;
    private final PaymentContext paymentContext;
    private final NotifyMessageFacade notifyMessageFacade;
    private final LockExecutor lockExecutor;
    private final NormalPayOrderManager normalOrders;
    private final GatewayPayOrderManager gatewayOrders;
    private final Map<String, NoticePayloadBuilder> payloadBuilderMap;
    private final Map<String, NoticeTransportSender> transportSenderMap;

    public NoticeSendEngine(MchNoticeTaskManager taskManager,
                            MchNoticeRecordManager recordManager,
                            NoticeRetryPolicy retryPolicy,
                            NoticeTaskScheduleService scheduleService,
                            PaymentContext paymentContext,
                            NotifyMessageFacade notifyMessageFacade,
                            LockExecutor lockExecutor,
                            NormalPayOrderManager normalOrders,
                            GatewayPayOrderManager gatewayOrders,
                            List<NoticePayloadBuilder> payloadBuilders,
                            List<NoticeTransportSender> transportSenders) {
        this.taskManager = taskManager;
        this.recordManager = recordManager;
        this.retryPolicy = retryPolicy;
        this.scheduleService = scheduleService;
        this.paymentContext = paymentContext;
        this.notifyMessageFacade = notifyMessageFacade;
        this.lockExecutor = lockExecutor;
        this.normalOrders = normalOrders;
        this.gatewayOrders = gatewayOrders;
        this.payloadBuilderMap = payloadBuilders.stream()
                .collect(Collectors.toMap(NoticePayloadBuilder::format, Function.identity(), (a, b) -> {
                    log.warn("NoticePayloadBuilder format 冲突, 保留前者: {}", a.format());
                    return a;
                }));
        this.transportSenderMap = transportSenders.stream()
                .collect(Collectors.toMap(NoticeTransportSender::transport, Function.identity(), (a, b) -> {
                    log.warn("NoticeTransportSender transport 冲突, 保留前者: {}", a.transport());
                    return a;
                }));
    }

    /// 自动发送（消费端入口）
    ///
    /// MQ 线程无商户登录上下文，需先用 NotTenant 引导读任务获取 mchNo，
    /// 再装载 PaymentContext 后走租户内发送（与 PayCloseService#closeForTimeout 范式一致）。
    public void sendAuto(Long taskId) {
        MchNoticeTask boot = taskManager.findByIdNotTenant(taskId).orElse(null);
        if (Objects.isNull(boot)) {
            log.warn("出站通知任务不存在: taskId={}", taskId);
            return;
        }
        if (StrUtil.isBlank(boot.getMchNo())) {
            log.error("出站通知任务缺少 mchNo, 跳过: taskId={}", taskId);
            return;
        }
        // 仅 setMchNo，不校验商户启用（与超时关单一致）
        paymentContext.runAs(() -> {
            paymentContext.setMchNo(boot.getMchNo());
            send(taskId, true);
        });
    }

    /// 手动重发
    public void sendManual(Long taskId) {
        send(taskId, false);
    }

    /// 执行发送(按 taskId 加分布式锁, 防 MQ 消费/定时兜底/手动重发并发投递同一任务)
    public void send(Long taskId, boolean autoSend) {
        if (Objects.isNull(taskId)) {
            return;
        }
        // 锁内含出站 HTTP 投递, 使用 LONG_EXPIRE; 自动投递争锁失败后由调度补偿
        boolean acquired = lockExecutor.tryRun(
                TradeLockKeys.noticeTask(taskId),
                TradeLockKeys.LONG_EXPIRE,
                TradeLockKeys.SHORT_WAIT,
                () -> this.doSend(taskId, autoSend));
        if (!acquired) {
            if (!autoSend) {
                throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                        "error.payment.order.noticeSending");
            }
            log.info("出站通知任务正在发送中, 跳过重复执行: taskId={}, autoSend={}", taskId, autoSend);
        }
    }

    /// 队列消息只负责唤醒任务。锁内只发送尚未初发的任务或当前已到期且未执行的排期。
    private static boolean isAutoDue(MchNoticeTask task, OffsetDateTime now) {
        if (task.isSuccess() || MchNoticeTask.SUPERSEDED_BY_PAYMENT_SUCCESS.equals(task.getErrorMsg())) {
            return false;
        }
        OffsetDateTime next = task.getNextTime();
        if (next == null) {
            return task.getLatestTime() == null && (task.getSendCount() == null || task.getSendCount() == 0);
        }
        return !next.isAfter(now) && (task.getLatestTime() == null || next.isAfter(task.getLatestTime()));
    }

    /// 锁内执行发送主体
    private void doSend(Long taskId, boolean autoSend) {
        MchNoticeTask task = taskManager.findById(taskId).orElse(null);
        if (Objects.isNull(task)) {
            if (!autoSend) {
                throw new DataNotExistException("error.payment.order.callbackTaskNotExist");
            }
            log.warn("出站通知任务不存在: taskId={}", taskId);
            return;
        }
        OffsetDateTime sendTime = OffsetDateTime.now(ZoneOffset.UTC);
        // autoSend(MQ重投)幂等保护: 已成功、已耗尽和未到期任务自动消费时跳过
        if (autoSend && !isAutoDue(task, sendTime)) {
            return;
        }
        if (MchNoticeTask.SUPERSEDED_BY_PAYMENT_SUCCESS.equals(task.getErrorMsg())) {
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, MchNoticeTask.SUPERSEDED_BY_PAYMENT_SUCCESS);
        }
        if (paidAfterNotice(task)) {
            if (!task.isSuccess()) {
                task.setNextTime(null).setErrorMsg(MchNoticeTask.SUPERSEDED_BY_PAYMENT_SUCCESS);
                taskManager.updateById(task);
            }
            if (!autoSend) {
                throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, MchNoticeTask.SUPERSEDED_BY_PAYMENT_SUCCESS);
            }
            return;
        }
        // 手动重发(autoSend=false)不跳过, 允许重发已成功任务
        if (task.isSuccess()) {
            log.info("手动重发已成功任务: taskId={}", taskId);
        }
        int reqCount = (Objects.isNull(task.getSendCount()) ? 0 : task.getSendCount()) + 1;
        MchNoticeRecord record = new MchNoticeRecord();
        // 运营端写 MchBaseEntity 必须显式 mchNo
        record.setMchNo(task.getMchNo());
        record.setTaskId(task.getId())
                .setReqCount(reqCount)
                .setSendType(autoSend ? NoticeSendTypeEnum.AUTO.getCode() : NoticeSendTypeEnum.MANUAL.getCode());

        NoticePayloadBuilder payloadBuilder = payloadBuilderMap.get(task.getFormat());
        if (Objects.isNull(payloadBuilder)) {
            log.error("未找到通知报文构建器: format={}, taskId={}", task.getFormat(), taskId);
            String errorMsg = "payload builder not found: " + task.getFormat();
            record.setSuccess(false).setErrorMsg(errorMsg);
            failUpdate(task, sendTime, autoSend, record, errorMsg);
            return;
        }
        NoticeTransportSender transportSender = transportSenderMap.get(task.getTransport());
        if (Objects.isNull(transportSender)) {
            log.error("未找到通知传输发送器: transport={}, taskId={}", task.getTransport(), taskId);
            String errorMsg = "transport sender not found: " + task.getTransport();
            record.setSuccess(false).setErrorMsg(errorMsg);
            failUpdate(task, sendTime, autoSend, record, errorMsg);
            return;
        }

        // 先组装信封, 再投递 (format 与 transport 正交)
        NoticeEnvelope envelope;
        try {
            envelope = payloadBuilder.build(task);
        } catch (Exception e) {
            log.error("出站通知报文组装异常: taskId={}", taskId, e);
            record.setSuccess(false).setErrorMsg(e.getMessage());
            failUpdate(task, sendTime, autoSend, record, e.getMessage());
            return;
        }

        NoticeSendResult sendResult;
        try {
            sendResult = transportSender.send(task, envelope);
        } catch (Exception e) {
            log.error("出站通知投递异常: taskId={}", taskId, e);
            record.setSuccess(false).setErrorMsg(e.getMessage());
            failUpdate(task, sendTime, autoSend, record, e.getMessage());
            return;
        }

        record.setHttpStatus(sendResult.getHttpStatus())
                .setRequestDigest(sendResult.getRequestDigest());
        if (sendResult.isSuccess()) {
            task.setSendCount(reqCount)
                    .setLatestTime(sendTime)
                    .setSuccess(true)
                    .setErrorMsg(null)
                    .setNextTime(null);
            record.setSuccess(true);
            taskManager.updateById(task);
            recordManager.save(record);
            return;
        }

        record.setSuccess(false);
        // 流水保留目标响应原文(限 300 字, 仅运营端查询时返回), 任务表只落摘要且不含响应体
        record.setErrorMsg(StrUtil.blankToDefault(sendResult.getResponseExcerpt(), sendResult.getErrorMsg()));
        failUpdate(task, sendTime, autoSend, record, sendResult.getErrorMsg());
    }

    /// 已确认收款的订单不再投递旧关单、失败、撤销或超时快照。
    private boolean paidAfterNotice(MchNoticeTask task) {
        if (task.getEvent() == null || !PAY_NEGATIVE_EVENTS.contains(task.getEvent())) {
            return false;
        }
        return normalOrders.findByOrderNoAndMch(task.getBizNo(), task.getMchNo())
                .filter(order -> Objects.equals(order.getId(), task.getBizId())
                        && Objects.equals(order.getAppId(), task.getAppId())
                        && NormalPayOrderStatusEnum.PAID.getCode().equals(order.getStatus()))
                .isPresent() || gatewayOrders.findByOrderNoAndMch(task.getBizNo(), task.getMchNo())
                .filter(order -> Objects.equals(order.getId(), task.getBizId())
                        && Objects.equals(order.getAppId(), task.getAppId())
                        && GatewayOrderStatusEnum.PAID.getCode().equals(order.getStatus()))
                .isPresent();
    }

    /// 失败：更新任务并按需排期重试
    ///
    /// @param taskErrorMsg 写入任务表的错误摘要, 不得含目标响应原文
    private void failUpdate(MchNoticeTask task, OffsetDateTime sendTime, boolean autoSend,
                            MchNoticeRecord record, String taskErrorMsg) {
        int reqCount = Objects.isNull(record.getReqCount()) ? 1 : record.getReqCount();
        int deferSeconds = 0;
        OffsetDateTime failedAt = OffsetDateTime.now(ZoneOffset.UTC);
        if (!autoSend && isAutoDue(task, failedAt)) {
            // 手动投递期间到期的自动机会也要保留，避免自动消费争锁失败后漏发。
            deferSeconds = retryPolicy.nextDelaySeconds(1);
            task.setNextTime(failedAt.plusSeconds(deferSeconds));
        }
        task.setSendCount(reqCount).setLatestTime(sendTime);
        if (StrUtil.isNotBlank(taskErrorMsg)) {
            task.setErrorMsg(taskErrorMsg);
        }
        // 手动重发失败时(含重发已成功任务)需将 success 置回 false, 与实际发送结果一致
        if (!autoSend) {
            task.setSuccess(false);
        }
        boolean exhausted = false;
        if (autoSend && !task.isSuccess()) {
            int delayCount = Objects.isNull(task.getDelayCount()) ? 0 : task.getDelayCount();
            if (retryPolicy.canRetry(delayCount)) {
                int next = delayCount + 1;
                task.setDelayCount(next);
                int delaySeconds = retryPolicy.nextDelaySeconds(next);
                // MQ 延时从失败后开始，慢响应不能把下一次排期提前到本次请求结束之前。
                task.setNextTime(OffsetDateTime.now(ZoneOffset.UTC).plusSeconds(delaySeconds));
                int updated = taskManager.updateById(task);
                recordManager.save(record);
                // 确认乐观锁更新命中后再投递延时重试, 防并发修改场景下重复排期
                if (updated > 0) {
                    scheduleService.scheduleRetry(task, delaySeconds);
                } else {
                    log.warn("出站通知任务乐观锁更新未命中, 跳过延时重试投递: taskId={}, delayCount={}", task.getId(), next);
                }
                return;
            }
            // 自动重投达到上限, 本轮落库后任务转终态
            task.setNextTime(null);
            exhausted = true;
        }
        int updated = taskManager.updateById(task);
        recordManager.save(record);
        if (deferSeconds > 0 && updated > 0) {
            scheduleService.scheduleRetry(task, deferSeconds);
        }
        if (exhausted && updated > 0) {
            this.notifyExhausted(task);
        }
    }

    /// 重试耗尽转终态后, 向商户管理员投递站内消息提醒补发
    ///
    /// 运行在 MQ 消费/延时重投线程(无 HTTP 上下文), 站内消息链路不依赖请求上下文可安全调用;
    /// 事件 bizNo 用任务关联业务单号, 幂等键天然按单去重, 重复消费不会重复投递。
    private void notifyExhausted(MchNoticeTask task) {
        // 站内消息: 商户异步通知重试耗尽(重要级), 提示商户检查回调地址或手动补发
        notifyMessageFacade.notify(NotifyMessageSendParam.of(NotifyEventEnum.tradeNoticeExhausted)
                .setTargetNo(task.getMchNo())
                .biz(task.getBizNo(), task.getBizId())
                .var("bizNo", task.getBizNo())
                .var("eventName", task.getEvent())
                .var("retryCount", NoticeRetryPolicy.MAX_DELAY_COUNT));
    }
}
