package cn.daxpay.open.payment.trade.runtime.service.sync;

import cn.daxpay.open.payment.trade.runtime.TradeCapabilities;
import cn.daxpay.open.platform.core.exception.business.UnsupportedAbilityException;
import cn.daxpay.open.payment.common.lock.TradeLockKeys;
import cn.daxpay.open.payment.trade.abnormal.service.AbnormalOrderService;
import cn.daxpay.open.payment.trade.enums.PayFundStatusEnum;
import cn.daxpay.open.payment.trade.enums.PayTradeTypeEnum;
import cn.daxpay.open.payment.strategy.PaymentStrategyFactory;
import cn.daxpay.open.payment.strategy.pay.AbsPayCloseStrategy;
import cn.daxpay.open.payment.strategy.pay.PayStrategyContext;
import cn.daxpay.open.payment.strategy.sync.AbsSyncPayOrderStrategy;
import cn.daxpay.open.payment.trade.runtime.bo.PaySyncResultBo;
import cn.daxpay.open.payment.trade.runtime.service.close.CloseRetryService;
import cn.daxpay.open.payment.trade.runtime.service.close.TimeoutCloseExecutor;
import cn.daxpay.open.payment.trade.runtime.service.lookup.PayTradeLookupService;
import cn.daxpay.open.payment.trade.runtime.service.pay.common.PayUniHandleService;
import cn.daxpay.open.payment.trade.order.dao.GatewayPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.NormalPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.entity.GatewayPayOrder;
import cn.daxpay.open.payment.trade.order.entity.NormalPayOrder;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.record.entity.PaySyncRecord;
import cn.daxpay.open.payment.trade.record.service.PaySyncRecordService;
import cn.daxpay.open.payment.trade.util.UnipayPayStatusMapper;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPaySyncParam;
import cn.daxpay.open.payment.unipay.result.trade.pay.NormalPaySyncResult;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.code.DaxPayErrorCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.enums.pay.channel.ChannelEnum;
import cn.daxpay.open.platform.core.enums.pay.pay.CloseTypeEnum;
import cn.daxpay.open.platform.core.exception.RepetitiveOperationException;
import cn.daxpay.open.platform.core.exception.system.SystemUnknownErrorException;
import cn.daxpay.open.platform.common.redis.lock.LockExecutor;
import cn.daxpay.open.platform.core.util.DateTimeUtil;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Objects;
import java.util.Optional;

/// # 支付同步服务
///
/// 锁包事务模式(对齐 [PayCallbackService]): 通道查单/远程关单调用在锁内、事务外执行,
/// 落库统一经 self 自注入走 [#doSyncPersist] 的 REQUIRES_NEW 事务; self 调用返回时事务已提交、之后才释放锁,
/// 消除"锁释放早于事务提交"窗口, 也避免通道 HTTP(超时上限 40s)期间长事务持有数据库连接拖满连接池。
///
/// 锁内按主键二次读取: 锁外快照可能已被并发回调/关单改写成终态(对齐 [PayCallbackService#doPayCallback]),
/// 后续判断与落库一律以锁内最新状态为准, 避免全字段回写把旧状态盖回去。
@Slf4j
@Service
@RequiredArgsConstructor
public class PaySyncService {

    private final PayTradeManager payTradeManager;
    private final NormalPayOrderManager payNormalOrderManager;
    private final GatewayPayOrderManager gatewayPayOrderManager;
    private final PayTradeLookupService payTradeLookupService;
    private final PayUniHandleService payUniHandleService;
    private final PaySyncRecordService paySyncRecordService;
    private final AbnormalOrderService abnormalOrderService;
    private final LockExecutor lockExecutor;
    private final CloseRetryService retries;
    private final TimeoutCloseExecutor timeoutClose;

    /// 自注入: 保证 [#doSyncPersist] 走 Spring 事务代理
    @Lazy
    private final PaySyncService self;

    /// 按容器ID同步支付状态
    ///
    /// 供容器视角的对外 Service(Admin/Merchant)调用, 内部反查资金凭证后委托 [syncPayOrder]。
    public NormalPaySyncResult syncByContainer(Long containerId, String tradeType) {
        PayTrade trade = payTradeManager.findByContainerId(containerId, tradeType)
                .orElseThrow(() -> new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.payOrderNotExist"));
        return this.doSyncPayOrder(trade, false, null);
    }

    /// 支付同步
    ///
    /// 单号解析统一委托 [PayTradeLookupService]: 平台单号(资金交易号/容器单号)、商户订单号、
    /// 通道订单号三者任一可定位, 普通单与网关单同等支持; 未开始支付的网关预下单由解析器抛
    /// 「订单未开始支付」而非「订单不存在」。
    public NormalPaySyncResult sync(NormalPaySyncParam param) {
        PayTrade trade = payTradeLookupService.resolveTrade(
                param.getMchNo(), param.getOrderNo(), param.getBizOrderNo(), param.getOutOrderNo());
        return this.doSyncPayOrder(trade, false, null);
    }

    /// 同步支付状态(手动同步入口, 异常订单发现来源记 sync)
    public NormalPaySyncResult syncPayOrder(PayTrade trade) {
        return this.doSyncPayOrder(trade, false, null);
    }

    /// 同步支付状态(定时任务入口, 异常订单发现来源记 job)
    ///
    /// 与 [#syncPayOrder] 逻辑一致, 区别仅在异常订单发现来源标记。
    public NormalPaySyncResult syncPayOrderFromJob(PayTrade trade) {
        return this.doSyncPayOrder(trade, true, null);
    }

    /// 通道确认关单后补查真实状态，收口本地订单时禁止再次向通道发起关单。
    public void syncCloseResult(PayTrade trade, CloseTypeEnum channelAction) {
        if (channelAction == CloseTypeEnum.CLOSE || channelAction == CloseTypeEnum.CANCEL) {
            this.doSyncPayOrder(trade, true, channelAction);
        }
    }

    /// 同步执行主体(fromJob 仅影响异常订单发现来源标记): 锁内先二次读取、再做通道调用(事务外), 最后走代理事务落库
    private NormalPaySyncResult doSyncPayOrder(PayTrade trade, boolean fromJob, CloseTypeEnum recoveryAction) {
        if (Objects.equals(trade.getStatus(), PayFundStatusEnum.INIT.getCode())) {
            // 支付: 订单未开始支付请重新确认支付状态
            throw new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR, "pay.error.pay.syncNotStarted");
        }
        // 锁内含通道 HTTP 查单/关单, 使用长租期避免通道响应慢导致锁提前过期
        return lockExecutor.execute(
                TradeLockKeys.trade(trade.getId()),
                TradeLockKeys.LONG_EXPIRE,
                TradeLockKeys.LONG_WAIT,
                () -> {
                    // 持锁后按主键二次读取: 锁外快照可能已过期(并发回调/关单已改状态), 以锁内最新状态为准做后续判断与写入
                    // 支付: 支付订单不存在(锁内重新读取落空)
                    PayTrade latest = payTradeManager.findById(trade.getId()).orElseThrow(
                            () -> new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.payOrderNotExist"));
                    ContainerInfo info = loadContainerInfo(latest);
                    if (Objects.equals(latest.getStatus(), PayFundStatusEnum.SUCCESS.getCode())) {
                        // 支付: 并发回调/其他同步已确认支付成功, 无需再查通道, 按锁内状态原样返回(不调整、不落同步流水)
                        log.debug("支付同步跳过: 交易已支付成功, tradeNo={}", latest.getTradeNo());
                        return this.buildResult(latest, info, false);
                    }
                    boolean closeRecovery = recoveryAction != null;
                    if (closeRecovery && !PayFundStatusEnum.PROCESSING.getCode().equals(latest.getStatus())) {
                        return this.buildResult(latest, info, false);
                    }
                    // 常规轮询跳过无查单接口的产品。关单重试仍需独立核实，不能模拟查询成功。
                    if (TradeCapabilities.lacksPayQuery(info.product())) {
                        if (fromJob) {
                            return this.buildResult(latest, info, false);
                        }
                        // 支付结果需要等待通知或核对通道账单
                        throw new UnsupportedAbilityException("pay.error.noPayQuery", info.product());
                    }
                    // 扫描后可能刚被暂停，锁内复核。仍允许人工查单。
                    if (fromJob && PayFundStatusEnum.PROCESSING.getCode().equals(latest.getStatus())
                            && retries.channelPaused(latest)) {
                        return this.buildResult(latest, info, false);
                    }
                    return syncLocked(latest, info, fromJob, false, closeRecovery, recoveryAction);
                },
                RepetitiveOperationException::new
        );
    }

    /// 调用方已持有交易锁且已认领到期阶段，必须先查再关。
    public void retryLocked(PayTrade trade, boolean queryOnly) {
        syncLocked(trade, loadContainerInfo(trade), true, true, queryOnly, null);
    }

    private NormalPaySyncResult syncLocked(PayTrade latest, ContainerInfo info, boolean fromJob, boolean retry,
                                           boolean queryOnly, CloseTypeEnum recoveryAction) {
        var context = new PayStrategyContext()
                .setTrade(latest)
                .setChannelMchNo(info.channelMchNo())
                .setCapability(info.capability())
                .setChannelAppId(info.channelAppId())
                .setSpAppId(info.spAppId()).setSubAppId(info.subAppId())
                .setClientIp(info.clientIp());
        PaySyncResultBo syncResult;
        try {
            var syncStrategy = PaymentStrategyFactory.createByProduct(
                    info.product(), AbsSyncPayOrderStrategy.class);
            // 通道查单 HTTP: 锁内、事务外
            syncResult = syncStrategy.doSync(context);
        } catch (RuntimeException error) {
            if (retry) {
                // 重试查单尚未调用关单接口，仅记录同步失败，原异常供外层判断是否暂停。
                var failure = new PaySyncResultBo().setSyncSuccess(false)
                        .setSyncErrorCode("CLOSE_RETRY_QUERY_FAILED")
                        .setSyncErrorMsg(error.getClass().getSimpleName());
                try {
                    saveRecord(latest, failure, false, info);
                } catch (RuntimeException writeFailure) {
                    error.addSuppressed(writeFailure);
                }
            }
            throw error;
        }
        syncResult.setFromJob(fromJob);
        validateReceipt(latest, syncResult, info);
        if (recoveryAction != null && syncResult.isSyncSuccess()) {
            if (syncResult.getPayStatus() == PayFundStatusEnum.CANCEL) {
                syncResult.setConfirmedCloseAction(CloseTypeEnum.CANCEL);
            } else if (syncResult.getPayStatus() == PayFundStatusEnum.CLOSE) {
                // 多个通道以同一已关闭状态表示撤销和关单，沿用已确认的实际动作。
                syncResult.setConfirmedCloseAction(recoveryAction);
            }
        }
        CloseTypeEnum remoteAction = null;
        // 支付中超时未付需要远程关单: 通道关单调用同样先于事务执行, 事务内仅做本地超时关闭
        if (!queryOnly && this.needRemoteClose(syncResult, latest, info)
                && (retry || retries.loadOrAdopt(latest) == null)
                && !retries.blocked(latest, info.channelMchNo())) {
            try {
                remoteAction = this.closeRemoteChannel(latest, info);
            } catch (RuntimeException e) {
                if (!retry) {
                    retries.failed(latest, null, e);
                }
                throw e;
            }
            syncResult.setPayStatus(remoteAction == CloseTypeEnum.CANCEL
                    ? PayFundStatusEnum.CANCEL : PayFundStatusEnum.CLOSE);
            syncResult.setConfirmedCloseAction(remoteAction);
        }
        NormalPaySyncResult result;
        try {
            result = self.doSyncPersist(latest, syncResult, info);
        } catch (RuntimeException error) {
            if (remoteAction != null) {
                timeoutClose.recordFailure(latest, info.bizOrderNo(), info.product(), info.channel(), CloseTypeEnum.TIMEOUT, error);
                if (!retry) {
                    retries.failed(latest, null, error);
                }
            }
            throw error;
        }
        if (fromJob && !syncResult.isSyncSuccess()) {
            throw new IllegalStateException("支付查单失败，tradeNo=" + latest.getTradeNo()
                    + ", code=" + syncResult.getSyncErrorCode() + ", message=" + syncResult.getSyncErrorMsg());
        }
        return result;
    }

    /// 同步结果落库(锁内层, 事务边界), 通过 self 走代理保证 @Transactional 生效
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public NormalPaySyncResult doSyncPersist(PayTrade trade, PaySyncResultBo syncResult, ContainerInfo info) {
        validateReceipt(trade, syncResult, info);
        if (!syncResult.isSyncSuccess()) {
            this.saveRecord(trade, syncResult, false, info);
            return this.buildResult(trade, info, false);
        }
        boolean adjusted = false;
        if (!this.checkAndAdjust(syncResult, trade, info)) {
            if (StrUtil.isNotBlank(syncResult.getOutOrderNo())) {
                trade.setOutOrderNo(syncResult.getOutOrderNo());
            }
            adjusted = this.adjustHandler(syncResult, trade, info);
            if (!adjusted) {
                // CAS 失效时资金实体可能已被本次处理修改，必须返回当前落库结果。
                trade = payTradeManager.findById(trade.getId()).orElseThrow(
                        () -> new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.payOrderNotExist"));
            }
            info = loadContainerInfo(trade);
        } else if (PayFundStatusEnum.PROCESSING.getCode().equals(trade.getStatus())
                && StrUtil.isBlank(trade.getOutOrderNo()) && StrUtil.isNotBlank(syncResult.getOutOrderNo())) {
            payTradeManager.bindSyncOutOrderNo(trade.getId(), trade.getOutOrderNo(), syncResult.getOutOrderNo());
            trade = payTradeManager.findById(trade.getId()).orElseThrow(
                    () -> new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.payOrderNotExist"));
            info = loadContainerInfo(trade);
        }
        this.saveRecord(trade, syncResult, adjusted, info);
        return this.buildResult(trade, info, adjusted);
    }

    /// 先核对通道单号和成功证据，再决定是否能调整或发起远程关单。
    private void validateReceipt(PayTrade trade, PaySyncResultBo result, ContainerInfo info) {
        if (!result.isSyncSuccess()) {
            return;
        }
        if (result.getPayStatus() == null) {
            result.setSyncSuccess(false).setSyncErrorCode("PAY_QUERY_STATUS_MISSING")
                    .setSyncErrorMsg("通道查单未返回有效支付状态");
        } else if (StrUtil.isNotBlank(trade.getOutOrderNo()) && StrUtil.isNotBlank(result.getOutOrderNo())
                && !Objects.equals(trade.getOutOrderNo(), result.getOutOrderNo())) {
            result.setSyncSuccess(false).setSyncErrorCode("PAY_QUERY_ORDER_MISMATCH")
                    .setSyncErrorMsg("通道查单订单号与已绑定号码不一致");
        } else if (result.getPayStatus() == PayFundStatusEnum.SUCCESS
                && (ChannelEnum.WECHAT.getCode().equals(info.channel()) || ChannelEnum.ALIPAY.getCode().equals(info.channel()))
                && (result.getAmount() == null || StrUtil.isBlank(result.getOutOrderNo()))) {
            result.setSyncSuccess(false).setSyncErrorCode("PAY_QUERY_RECEIPT_INCOMPLETE")
                    .setSyncErrorMsg("通道查单成功回执缺少订单金额或通道订单号");
        }
    }

    /// 组装同步结果(对外状态经 [UnipayPayStatusMapper] 统一映射)
    private NormalPaySyncResult buildResult(PayTrade trade, ContainerInfo info, boolean adjusted) {
        String outwardStatus = UnipayPayStatusMapper.resolve(
                trade.getStatus(), trade.getTradeType(), info.containerStatus());
        return new NormalPaySyncResult()
                .setOrderNo(info.orderNo())
                .setTradeNo(trade.getTradeNo())
                .setBizOrderNo(info.bizOrderNo())
                .setTradeType(trade.getTradeType())
                .setOrderStatus(outwardStatus)
                .setFundStatus(trade.getStatus())
                .setAdjust(adjusted);
    }

    /// 支付中且通道仍在处理中、已过订单过期时间: 需要触发远程关单(纯计算, 无落库)
    ///
    /// 判定唯一收口在本方法(事务外执行), [checkAndAdjust] 不再重复过期判定。
    /// 查单失败或状态未知时不得触发远程关单(通道可能已支付成功)。
    private boolean needRemoteClose(PaySyncResultBo syncResult, PayTrade trade, ContainerInfo info) {
        if (!syncResult.isSyncSuccess() || Objects.isNull(syncResult.getPayStatus())) {
            return false;
        }
        return Objects.equals(trade.getStatus(), PayFundStatusEnum.PROCESSING.getCode())
                && Objects.equals(PayFundStatusEnum.PROCESSING, syncResult.getPayStatus())
                && Objects.nonNull(info.expiredTime())
                && DateTimeUtil.le(info.expiredTime(), OffsetDateTime.now(ZoneOffset.UTC));
    }

    /// 远程关单在事务外执行。实际关单动作与成功流水由 [adjustHandler] 在本地结算事务内提交。
    private CloseTypeEnum closeRemoteChannel(PayTrade trade, ContainerInfo info) {
        var context = new PayStrategyContext()
                .setTrade(trade)
                .setChannelMchNo(info.channelMchNo())
                .setCapability(info.capability())
                .setChannelAppId(info.channelAppId())
                .setSpAppId(info.spAppId()).setSubAppId(info.subAppId())
                .setClientIp(info.clientIp());
        AbsPayCloseStrategy strategy = PaymentStrategyFactory.createByProduct(
                info.product(), AbsPayCloseStrategy.class);
        return timeoutClose.execute(strategy, context, info.bizOrderNo(), info.product(), info.channel());
    }

    /// 校验同步结果是否需要调整
    ///
    /// - PROCESSING 且未超时则无需调整(超时触发的远程关单已在 [doSyncPayOrder] 事务外完成判定与通道调用)
    /// - 已超时触发远程关单调整
    /// - 终态(FAIL/CLOSE/CANCEL) + 通道 SUCCESS: 不自动翻转(2026-08-29 决策), 落异常订单人工处置
    private boolean checkAndAdjust(PaySyncResultBo syncResult, PayTrade trade, ContainerInfo info) {
        var payStatus = Optional.ofNullable(syncResult.getPayStatus())
                .orElse(PayFundStatusEnum.PROCESSING);
        String orderStatus = trade.getStatus();
        if (Objects.equals(orderStatus, PayFundStatusEnum.PROCESSING.getCode())) {
            // 支付中 + 通道处理中且未超时 → 一致无需调整; 已超时的远程关单路径在进事务前已把 payStatus 置为 CLOSE
            return Objects.equals(PayFundStatusEnum.PROCESSING, payStatus);
        }
        // 非支付中: 已 SUCCESS 或终态(FAIL/CLOSE/CANCEL)
        if (isTerminalAbnormal(orderStatus) && Objects.equals(PayFundStatusEnum.SUCCESS, payStatus)) {
            // 通道已收款但本地已终态: 转异常订单人工处置, 不自动翻转
            abnormalOrderService.recordTerminalFromSync(trade, syncResult);
            syncResult.setSyncErrorMsg("通道已收款但订单已终态(" + orderStatus + ")，已转异常订单处理");
            return true;
        }
        return true;
    }

    /// 终态异常集合(FAIL/CLOSE/CANCEL): 这些终态收到通道收款证据时转异常订单
    private static boolean isTerminalAbnormal(String status) {
        return Objects.equals(status, PayFundStatusEnum.FAIL.getCode())
                || Objects.equals(status, PayFundStatusEnum.CLOSE.getCode())
                || Objects.equals(status, PayFundStatusEnum.CANCEL.getCode());
    }

    /// 根据同步结果执行状态调整: SUCCESS→回写成功; CLOSE→远程或本地关单; CANCEL→撤销关闭; FAIL→标记失败
    private boolean adjustHandler(PaySyncResultBo syncResult, PayTrade trade, ContainerInfo info) {
        var status = syncResult.getPayStatus();
        if (syncResult.getConfirmedCloseAction() != null) {
            var action = syncResult.getConfirmedCloseAction();
            timeoutClose.complete(trade, info.bizOrderNo(), info.product(), info.channel(), action);
            return true;
        }
        return switch (status) {
            case PROCESSING -> false;
            case SUCCESS -> this.success(trade, syncResult);
            case CLOSE, CANCEL -> {
                payUniHandleService.payClose(trade, status == PayFundStatusEnum.CANCEL);
                yield true;
            }
            case FAIL -> payUniHandleService.payFail(trade, syncResult.getSyncErrorMsg());
            default -> throw new SystemUnknownErrorException();
        };
    }

    /// 将交易置为成功并回写支付时间, 通道回执交由 payUniHandleService 统一处理
    ///
    /// 金额一致性: 通道同步金额与订单金额不等时不确认成功, 转失败并落异常订单人工核实
    private boolean success(PayTrade trade, PaySyncResultBo syncResult) {
        Long syncAmount = syncResult.getAmount();
        if (Objects.nonNull(syncAmount) && Objects.nonNull(trade.getAmount())
                && !Objects.equals(syncAmount, trade.getAmount())) {
            String msg = "通道同步金额与订单金额不一致(订单=" + trade.getAmount()
                    + ", 通道=" + syncAmount + ")，请人工核实";
            log.error("支付同步金额不一致: tradeNo={}, orderAmount={}, syncAmount={}",
                    trade.getTradeNo(), trade.getAmount(), syncAmount);
            syncResult.setSyncSuccess(false).setSyncErrorMsg(msg);
            // 走到本方法时资金态必为 PROCESSING(终态+成功在 checkAndAdjust 已转异常), 可安全转失败
            boolean updated = payUniHandleService.payFail(trade, msg);
            abnormalOrderService.recordAmountMismatchFromSync(trade, syncResult);
            return updated;
        }
        trade.setStatus(PayFundStatusEnum.SUCCESS.getCode());
        // 通道未回传完成时间时以当前 UTC 时间兜底, 避免 pay_time 落空
        trade.setPayTime(Objects.isNull(syncResult.getFinishTime())
                ? OffsetDateTime.now(ZoneOffset.UTC) : syncResult.getFinishTime());
        trade.setCloseTime(null);
        // 通道回执写容器, 由 payUniHandleService 统一处理
        return payUniHandleService.paySuccess(trade, syncResult);
    }

    /// 记录支付同步流水(含通道同步快照与是否调整标记)
    private void saveRecord(PayTrade trade, PaySyncResultBo syncResult, boolean adjust, ContainerInfo info) {
        PaySyncRecord record = new PaySyncRecord()
                .setAppId(trade.getAppId())
                .setTradeNo(trade.getTradeNo())
                .setBizTradeNo(info.bizOrderNo())
                .setOutTradeNo(trade.getOutOrderNo())
                .setOutTradeStatus(Objects.nonNull(syncResult.getPayStatus())
                        ? syncResult.getPayStatus().getCode() : null)
                .setTradeType(trade.getTradeType())
                .setProduct(info.product())
                .setChannel(info.channel())
                .setSyncInfo(syncResult.getSyncData())
                .setAdjust(adjust)
                .setErrorCode(syncResult.getSyncErrorCode())
                .setErrorMsg(syncResult.getSyncErrorMsg());
        record.setMchNo(trade.getMchNo());
        paySyncRecordService.saveRecord(record);
    }

    /// 从容器(normal/gateway)提取同步流程所需字段
    private ContainerInfo loadContainerInfo(PayTrade trade) {
        if (Objects.equals(trade.getTradeType(), PayTradeTypeEnum.GATEWAY.getCode())) {
            GatewayPayOrder order = gatewayPayOrderManager.findById(trade.getContainerId()).orElse(null);
            if (Objects.nonNull(order)) {
                return new ContainerInfo(
                        order.getOrderNo(), order.getBizOrderNo(), order.getProduct(), order.getChannel(),
                        order.getStatus(), order.getExpiredTime(), order.getChannelMchNo(),
                        order.getCapability(), order.getChannelAppId(), order.getClientIp(),
                        order.getSpAppId(), order.getSubAppId());
            }
        } else {
            NormalPayOrder order = payNormalOrderManager.findById(trade.getContainerId()).orElse(null);
            if (Objects.nonNull(order)) {
                return new ContainerInfo(
                        order.getOrderNo(), order.getBizOrderNo(), order.getProduct(), order.getChannel(),
                        order.getStatus(), order.getExpiredTime(), order.getChannelMchNo(),
                        order.getCapability(), order.getChannelAppId(), order.getClientIp(),
                        order.getSpAppId(), order.getSubAppId());
            }
        }
        // 支付: 支付订单不存在
        throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.payOrderNotExist");
    }

    /// 容器信息持有者(避免在各方法间传整个容器对象)
    private record ContainerInfo(
            String orderNo, String bizOrderNo, String product, String channel, String containerStatus,
            OffsetDateTime expiredTime, String channelMchNo,
            String capability, String channelAppId, String clientIp,
            String spAppId, String subAppId) {}
}
