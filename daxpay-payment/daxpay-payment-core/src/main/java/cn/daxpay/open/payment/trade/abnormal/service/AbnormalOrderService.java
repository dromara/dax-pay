package cn.daxpay.open.payment.trade.abnormal.service;

import cn.daxpay.open.payment.common.lock.TradeLockKeys;
import cn.daxpay.open.payment.common.notify.NotifyMessageFacade;
import cn.daxpay.open.payment.trade.abnormal.dao.AbnormalOrderManager;
import cn.daxpay.open.payment.trade.abnormal.entity.AbnormalOrder;
import cn.daxpay.open.payment.trade.abnormal.enums.AbnormalHandleStatusEnum;
import cn.daxpay.open.payment.trade.abnormal.enums.AbnormalOrderTypeEnum;
import cn.daxpay.open.payment.trade.abnormal.enums.AbnormalSourceEnum;
import cn.daxpay.open.payment.trade.enums.PayFundStatusEnum;
import cn.daxpay.open.payment.trade.enums.PayTradeTypeEnum;
import cn.daxpay.open.payment.trade.order.dao.GatewayPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.NormalPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.entity.GatewayPayOrder;
import cn.daxpay.open.payment.trade.order.entity.NormalPayOrder;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.runtime.bo.CallbackData;
import cn.daxpay.open.payment.trade.runtime.bo.PaySyncResultBo;
import cn.daxpay.open.payment.trade.runtime.service.pay.common.PayUniHandleService;
import cn.daxpay.open.payment.trade.util.CurrencyAmountUtil;
import cn.daxpay.open.platform.common.i18n.util.I18nUtil;
import cn.daxpay.open.platform.common.json.util.JsonUtil;
import cn.daxpay.open.platform.common.redis.lock.LockExecutor;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.code.DaxPayErrorCode;
import cn.daxpay.open.platform.core.enums.pay.channel.CurrencyEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.daxpay.open.platform.notify.enums.message.NotifyEventEnum;
import cn.daxpay.open.platform.notify.enums.message.NotifyTargetTypeEnum;
import cn.daxpay.open.platform.notify.param.message.NotifyMessageSendParam;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/// # 异常订单服务
///
/// 终态订单(FAIL/CLOSE/CANCEL)收到通道收款证据时落异常台账, 不自动翻转资金状态(2026-08-29 决策),
/// 由运营核实通道后人工「确认成功」(走 [PayUniHandleService#confirmPaySuccess] 统一补通知/插件/风控)或「忽略」。
///
/// 幂等: 同一交易同时最多一条待处理异常单(pending 部分唯一索引兜底),
/// 已存在时仅刷新通道核实结果(channelStatus/outOrderNo), 不重复插入。
///
/// 确认和忽略走「锁外层 + 事务内层」，共用交易锁与回调、同步和关单互斥。
/// [doConfirmSuccess] 和 [doIgnore] 经 self 代理走事务，锁持有到事务提交。
@Slf4j
@Service
@RequiredArgsConstructor
public class AbnormalOrderService {

    /// 允许执行「确认成功」翻转为 SUCCESS 的资金终态集合
    private static final Set<String> CONFIRMABLE_TRADE_STATUSES = Set.of(
            PayFundStatusEnum.FAIL.getCode(),
            PayFundStatusEnum.CLOSE.getCode(),
            PayFundStatusEnum.CANCEL.getCode());

    private final AbnormalOrderManager abnormalOrderManager;
    private final PayTradeManager payTradeManager;
    private final NormalPayOrderManager payNormalOrderManager;
    private final GatewayPayOrderManager gatewayPayOrderManager;
    private final PayUniHandleService payUniHandleService;
    private final LockExecutor lockExecutor;
    private final NotifyMessageFacade notifyMessageFacade;

    /// 自注入: 保证 [doConfirmSuccess] 和 [doIgnore] 走 Spring 事务代理
    @Lazy
    private final AbnormalOrderService self;

    /// 回调路径: 终态单收到支付成功回调, 落异常订单(类型按终态推导)
    public void recordTerminalFromCallback(PayTrade trade, CallbackData callbackData) {
        Map<String, ?> notifyData = Optional.ofNullable(callbackData.getCallbackData()).orElse(Map.of());
        this.recordTerminal(trade, AbnormalSourceEnum.CALLBACK, callbackData.getOutTradeNo(),
                JsonUtil.toJsonStr(notifyData), callbackData.getAmount());
    }

    /// 同步路径: 终态单查单发现通道已收款, 落异常订单(类型按终态推导)
    public void recordTerminalFromSync(PayTrade trade, PaySyncResultBo syncResult) {
        this.recordTerminal(trade, this.resolveSyncSource(syncResult), syncResult.getOutOrderNo(), null,
                syncResult.getAmount());
    }

    /// 回调金额不一致: 落金额不一致异常单(observedStatus 为发现时的原始资金态, 不取翻转后的状态)
    public void recordAmountMismatchFromCallback(PayTrade trade, CallbackData callbackData, String observedStatus) {
        Map<String, ?> notifyData = Optional.ofNullable(callbackData.getCallbackData()).orElse(Map.of());
        this.record(trade, AbnormalOrderTypeEnum.AMOUNT_MISMATCH, AbnormalSourceEnum.CALLBACK, observedStatus,
                PayFundStatusEnum.SUCCESS.getCode(), callbackData.getAmount(), callbackData.getOutTradeNo(),
                JsonUtil.toJsonStr(notifyData));
    }

    /// 同步金额不一致: 落金额不一致异常单(仅支付中单可走到本方法)
    public void recordAmountMismatchFromSync(PayTrade trade, PaySyncResultBo syncResult) {
        this.record(trade, AbnormalOrderTypeEnum.AMOUNT_MISMATCH, this.resolveSyncSource(syncResult),
                PayFundStatusEnum.PROCESSING.getCode(), PayFundStatusEnum.SUCCESS.getCode(),
                syncResult.getAmount(), syncResult.getOutOrderNo(), null);
    }

    /// 成功后反向证据: 本地成功单收到通道失败/关闭证据, 仅留痕不翻转(2026-08-29 决策)
    public void recordSuccessConflictFromCallback(PayTrade trade, CallbackData callbackData) {
        Map<String, ?> notifyData = Optional.ofNullable(callbackData.getCallbackData()).orElse(Map.of());
        this.record(trade, AbnormalOrderTypeEnum.SUCCESS_CONFLICT, AbnormalSourceEnum.CALLBACK,
                PayFundStatusEnum.SUCCESS.getCode(), callbackData.getTradeStatus(), callbackData.getAmount(),
                callbackData.getOutTradeNo(), JsonUtil.toJsonStr(notifyData));
    }

    /// 批量解析容器维度的待处理异常单(列表标识用; 无异常的容器不在返回值中)
    ///
    /// @param ignoreTenant 运营端跨商户列表传 true, 商户端传 false
    public Map<Long, AbnormalOrder> findPendingByContainerIds(Collection<Long> containerIds, String tradeType,
                                                             boolean ignoreTenant) {
        if (CollUtil.isEmpty(containerIds)) {
            return Map.of();
        }
        List<PayTrade> trades = ignoreTenant
                ? payTradeManager.findByContainerIdsNotTenant(containerIds, tradeType)
                : payTradeManager.findByContainerIds(containerIds, tradeType);
        if (CollUtil.isEmpty(trades)) {
            return Map.of();
        }
        Map<String, Long> tradeNoToContainer = trades.stream()
                .filter(t -> StrUtil.isNotBlank(t.getTradeNo()) && Objects.nonNull(t.getContainerId()))
                .collect(Collectors.toMap(PayTrade::getTradeNo, PayTrade::getContainerId, (a, b) -> a));
        Map<String, AbnormalOrder> pending = this.findPendingByTradeNos(tradeNoToContainer.keySet(), ignoreTenant);
        Map<Long, AbnormalOrder> result = new HashMap<>();
        pending.values().forEach(abnormal -> {
            Long containerId = tradeNoToContainer.get(abnormal.getTradeNo());
            if (Objects.nonNull(containerId)) {
                result.put(containerId, abnormal);
            }
        });
        return result;
    }

    /// 批量解析交易维度的待处理异常单(交易列表标识用)
    public Map<String, AbnormalOrder> findPendingByTradeNos(Collection<String> tradeNos, boolean ignoreTenant) {
        if (CollUtil.isEmpty(tradeNos)) {
            return Map.of();
        }
        List<AbnormalOrder> list = ignoreTenant
                ? abnormalOrderManager.findPendingByTradeNosNotTenant(tradeNos)
                : abnormalOrderManager.findPendingByTradeNos(tradeNos);
        return list.stream().collect(Collectors.toMap(AbnormalOrder::getTradeNo, abnormal -> abnormal, (a, b) -> a));
    }

    /// 人工确认成功(商户端)
    ///
    /// 先按 id + mchNo 显式校验归属(越权按不存在处理), 再委托运营端口径的核心处置流程。
    public void confirmSuccess(Long id, String mchNo, String handler, String remark) {
        this.assertMerchantNo(mchNo);
        this.confirmUnderTradeLock(id, mchNo, handler, remark);
    }

    /// 忽略异常单(商户端)
    ///
    /// 先按 id + mchNo 显式校验归属(越权按不存在处理), 再经 self 代理走事务处置。
    public void ignore(Long id, String mchNo, String handler, String remark) {
        this.assertMerchantNo(mchNo);
        this.ignoreUnderTradeLock(id, mchNo, handler, remark);
    }

    /// 人工确认成功(锁外层)。返回给调用方留痕
    public void confirmSuccess(Long id, String handler, String remark) {
        this.confirmUnderTradeLock(id, null, handler, remark);
    }

    private void confirmUnderTradeLock(Long id, String mchNo, String handler, String remark) {
        AbnormalOrder boot = this.requireAbnormalOrder(id, mchNo);
        PayTrade trade = payTradeManager.findByTradeNoNotTenant(boot.getTradeNo())
                .orElseThrow(() -> new DataNotExistException("pay.error.payOrderNotExist"));
        this.runWithTradeLock(trade, () -> self.doConfirmSuccess(id, mchNo, handler, remark));
    }

    /// 确认成功核心(锁内层, 事务边界), 通过 self 走代理保证 @Transactional 生效
    @Transactional(rollbackFor = Exception.class)
    public void doConfirmSuccess(Long id, String mchNo, String handler, String remark) {
        AbnormalOrder abnormal = this.requireAbnormalOrder(id, mchNo);
        this.assertPending(abnormal);
        this.assertConfirmableType(abnormal);
        this.assertAmountConfirmed(abnormal, remark);
        PayTrade trade = payTradeManager.findByTradeNoNotTenant(abnormal.getTradeNo())
                .orElseThrow(() -> new DataNotExistException("pay.error.payOrderNotExist"));
        // 已被其他路径翻成功(如回调竞态): 直接闭环异常单, 不再重复翻转
        boolean alreadyPaid = PayFundStatusEnum.SUCCESS.getCode().equals(trade.getStatus());
        if (!alreadyPaid) {
            this.assertConfirmableTradeStatus(trade);
            this.applyChannelOrderNo(abnormal, trade);
        }
        // 先校验处置写入，后续入账和通知失败时同事务回滚。
        this.markHandled(abnormal, AbnormalHandleStatusEnum.CONFIRMED, "confirm_success", handler, remark);
        if (!alreadyPaid) {
            payUniHandleService.confirmPaySuccess(trade);
        }
        this.notifyHandled(abnormal, AbnormalHandleStatusEnum.CONFIRMED);
        log.info("异常订单人工确认成功: tradeNo={}, handler={}", abnormal.getTradeNo(), handler);
    }

    /// 忽略异常单(核实无需入账, 如通道侧已原路退回)
    public void ignore(Long id, String handler, String remark) {
        this.ignoreUnderTradeLock(id, null, handler, remark);
    }

    private void ignoreUnderTradeLock(Long id, String mchNo, String handler, String remark) {
        AbnormalOrder boot = this.requireAbnormalOrder(id, mchNo);
        var trade = payTradeManager.findByTradeNoNotTenant(boot.getTradeNo()).orElse(null);
        if (trade == null) {
            // 存量异常单缺少原交易时按异常单版本校验，避免重复处置。
            self.doIgnore(id, mchNo, handler, remark);
            return;
        }
        this.runWithTradeLock(trade, () -> self.doIgnore(id, mchNo, handler, remark));
    }

    /// 忽略核心(事务边界)，锁内重查归属和待处理状态。
    @Transactional(rollbackFor = Exception.class)
    public void doIgnore(Long id, String mchNo, String handler, String remark) {
        AbnormalOrder abnormal = this.requireAbnormalOrder(id, mchNo);
        this.assertPending(abnormal);
        this.markHandled(abnormal, AbnormalHandleStatusEnum.IGNORED, "ignore", handler, remark);
        this.notifyHandled(abnormal, AbnormalHandleStatusEnum.IGNORED);
        log.info("异常订单已忽略: tradeNo={}, handler={}", abnormal.getTradeNo(), handler);
    }

    private void runWithTradeLock(PayTrade trade, Runnable action) {
        lockExecutor.run(TradeLockKeys.trade(trade.getId()), action,
                () -> new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.pay.closeProcessing"));
    }

    /// 落/刷新异常订单(与调用方事务同生共死: 主流程回滚则不落, 回调重试可再落)
    ///
    /// 显式传入发现时的原始资金态([observedStatus])与通道证据([channelStatus]/[channelAmount]),
    /// 避免金额不一致路径先 payFail 再落账时把 tradeStatus 记成翻转后的 fail。
    private void record(PayTrade trade, AbnormalOrderTypeEnum type, AbnormalSourceEnum source,
                        String observedStatus, String channelStatus, Long channelAmount,
                        String outOrderNo, String notifyInfo) {
        Optional<AbnormalOrder> existed = abnormalOrderManager.findPendingByTradeNo(trade.getTradeNo());
        if (existed.isPresent()) {
            // 已有待处理单: 仅刷新通道核实结果, 类型与发现时状态保持首次判定
            AbnormalOrder refresh = existed.get()
                    .setChannelStatus(channelStatus);
            if (StrUtil.isBlank(refresh.getContainerOrderNo())) {
                refresh.setContainerOrderNo(this.resolveContainerOrderNo(trade));
            }
            if (Objects.nonNull(channelAmount)) {
                refresh.setChannelAmount(channelAmount);
            }
            if (StrUtil.isNotBlank(outOrderNo)) {
                refresh.setOutOrderNo(outOrderNo);
            }
            abnormalOrderManager.updateById(refresh);
            return;
        }
        AbnormalOrder abnormal = new AbnormalOrder()
                .setTradeNo(trade.getTradeNo())
                .setBizOrderNo(this.resolveBizOrderNo(trade))
                .setContainerOrderNo(this.resolveContainerOrderNo(trade))
                .setTradeType(trade.getTradeType())
                .setTitle(trade.getTitle())
                .setAmount(trade.getAmount())
                .setChannelAmount(channelAmount)
                .setCurrency(trade.getCurrency())
                .setTradeStatus(observedStatus)
                .setAbnormalType(type.getCode())
                .setSource(source.getCode())
                .setChannel(trade.getChannel())
                .setProvider(trade.getProvider())
                .setChannelMchNo(trade.getChannelMchNo())
                .setOutOrderNo(outOrderNo)
                .setChannelStatus(channelStatus)
                .setCallbackNotifyInfo(notifyInfo)
                .setHandleStatus(AbnormalHandleStatusEnum.PENDING.getCode())
                .setAppId(trade.getAppId());
        // 显式写入商户号, 回调/定时等无 PaymentContext 场景避免 Fill 缺失
        abnormal.setMchNo(trade.getMchNo());
        try {
            abnormalOrderManager.save(abnormal);
            log.warn("异常订单已记录: tradeNo={}, type={}, source={}", trade.getTradeNo(), type.getCode(), source.getCode());
            this.notifyCreated(abnormal, type);
        } catch (DuplicateKeyException e) {
            // 并发双落(回调+同步同时发现), 唯一索引兜底
            log.info("异常订单已存在, 幂等跳过: tradeNo={}", trade.getTradeNo());
        }
    }

    /// 终态收款异常: 类型由发现时的终态(close/fail/cancel)推导
    private void recordTerminal(PayTrade trade, AbnormalSourceEnum source, String outOrderNo,
                                String notifyInfo, Long channelAmount) {
        AbnormalOrderTypeEnum type = AbnormalOrderTypeEnum.fromTradeStatus(trade.getStatus());
        this.record(trade, type, source, trade.getStatus(), PayFundStatusEnum.SUCCESS.getCode(),
                channelAmount, outOrderNo, notifyInfo);
    }

    /// 异常单落库后投递站内消息(运营全员 + 商户管理员; 成功后反向证据只发运营)
    private void notifyCreated(AbnormalOrder abnormal, AbnormalOrderTypeEnum type) {
        Map<String, Object> vars = new HashMap<>();
        vars.put("tradeNo", abnormal.getTradeNo());
        vars.put("mchNo", StrUtil.blankToDefault(abnormal.getMchNo(), "-"));
        // 异常类型文案(站内消息按中文快照落库, 不参与请求级国际化)
        vars.put("abnormalType", I18nUtil.get(type.getI18nPrefix() + "." + type.getCode()));
        vars.put("amount", this.formatAmount(abnormal.getAmount(), abnormal.getCurrency()));
        vars.put("channelAmount", this.formatAmount(abnormal.getChannelAmount(), abnormal.getCurrency()));
        notifyMessageFacade.notify(new NotifyMessageSendParam()
                .setEvent(NotifyEventEnum.abnormalOrderCreatedAdmin)
                .setBizNo(abnormal.getTradeNo())
                .setBizId(abnormal.getId())
                .setDedupReference("abnormal:" + abnormal.getId())
                .setVars(vars));
        // 成功后反向证据不通知商户, 避免已成功订单在商户侧引发误解
        if (!Objects.equals(type, AbnormalOrderTypeEnum.SUCCESS_CONFLICT)) {
            notifyMessageFacade.notify(new NotifyMessageSendParam()
                    .setEvent(NotifyEventEnum.abnormalOrderCreatedMerchant)
                    .setTargetType(NotifyTargetTypeEnum.mchAdmin)
                    .setTargetNo(abnormal.getMchNo())
                    .setBizNo(abnormal.getTradeNo())
                    .setBizId(abnormal.getId())
                    .setDedupReference("abnormal:" + abnormal.getId())
                    .setVars(vars));
        }
    }

    /// 处置结果通知商户(确认补单/忽略)
    private void notifyHandled(AbnormalOrder abnormal, AbnormalHandleStatusEnum status) {
        Map<String, Object> vars = new HashMap<>();
        vars.put("tradeNo", abnormal.getTradeNo());
        // 处置结果文案(按当前语言; 通知正文由渲染器按收件人端落库)
        vars.put("resultText", Objects.equals(status, AbnormalHandleStatusEnum.CONFIRMED)
                // 确认补单成功
                ? I18nUtil.get("notify.message.abnormalHandledConfirmed")
                // 核实后忽略
                : I18nUtil.get("notify.message.abnormalHandledIgnored"));
        vars.put("remark", StrUtil.isBlank(abnormal.getHandleRemark()) ? "" : abnormal.getHandleRemark());
        // 详情深链带交易号, 便于商户直接定位异常单
        String link = "/trade/abnormal-order?tradeNo=" + abnormal.getTradeNo();
        notifyMessageFacade.notify(NotifyMessageSendParam.of(NotifyEventEnum.abnormalOrderHandledMerchant)
                .target(NotifyTargetTypeEnum.mchAdmin, abnormal.getMchNo())
                .biz(abnormal.getTradeNo(), abnormal.getId())
                .setDedupReference("abnormal:" + abnormal.getId())
                .setVars(vars)
                .setLinkOverride(link));
    }

    /// 从容器取平台订单号(支付详情直达用)
    private String resolveContainerOrderNo(PayTrade trade) {
        if (Objects.equals(trade.getTradeType(), PayTradeTypeEnum.GATEWAY.getCode())) {
            return gatewayPayOrderManager.findById(trade.getContainerId())
                    .map(GatewayPayOrder::getOrderNo).orElse(null);
        }
        return payNormalOrderManager.findById(trade.getContainerId())
                .map(NormalPayOrder::getOrderNo).orElse(null);
    }

    /// 金额格式化(最小货币单位 → 主单位串); 币种未知时按最小单位原样展示
    private String formatAmount(Long amount, String currency) {
        if (Objects.isNull(amount)) {
            return "-";
        }
        if (StrUtil.isNotBlank(currency)) {
            try {
                return CurrencyAmountUtil.minorToMajorStr(amount, CurrencyEnum.findByCode(currency));
            } catch (RuntimeException e) {
                log.debug("异常订单金额格式化失败, 按最小单位展示: currency={}", currency);
            }
        }
        return String.valueOf(amount);
    }

    /// 定时任务同步入口的来源区分(见 [PaySyncService#syncPayOrderFromJob])
    private AbnormalSourceEnum resolveSyncSource(PaySyncResultBo syncResult) {
        if (syncResult.isFromJob()) {
            return AbnormalSourceEnum.JOB;
        }
        return AbnormalSourceEnum.SYNC;
    }

    /// 从容器(normal/gateway)取商户业务单号
    private String resolveBizOrderNo(PayTrade trade) {
        if (Objects.equals(trade.getTradeType(), PayTradeTypeEnum.GATEWAY.getCode())) {
            return gatewayPayOrderManager.findById(trade.getContainerId())
                    .map(GatewayPayOrder::getBizOrderNo).orElse(null);
        }
        return payNormalOrderManager.findById(trade.getContainerId())
                .map(NormalPayOrder::getBizOrderNo).orElse(null);
    }

    private void assertMerchantNo(String mchNo) {
        if (StrUtil.isBlank(mchNo)) {
            throw new DataNotExistException("pay.error.abnormal.notFound");
        }
    }

    /// 校验异常单归属指定商户(不存在与越权统一按不存在处理, 不暴露他商户数据)
    private AbnormalOrder requireAbnormalOrder(Long id, String mchNo) {
        var order = mchNo == null
                ? abnormalOrderManager.findById(id)
                : abnormalOrderManager.findByIdAndMchNo(id, mchNo);
        return order.orElseThrow(() -> new DataNotExistException("pay.error.abnormal.notFound"));
    }

    /// 校验异常单待处理
    private void assertPending(AbnormalOrder abnormal) {
        if (!Objects.equals(abnormal.getHandleStatus(), AbnormalHandleStatusEnum.PENDING.getCode())) {
            // 异常订单已处置, 不可重复操作
            throw new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR, "pay.error.abnormal.alreadyHandled");
        }
    }

    /// 校验异常类型允许执行「确认成功」(成功后状态冲突仅支持核实后忽略)
    private void assertConfirmableType(AbnormalOrder abnormal) {
        if (Objects.equals(abnormal.getAbnormalType(), AbnormalOrderTypeEnum.SUCCESS_CONFLICT.getCode())) {
            // 支付: 成功后状态冲突仅留痕待核实, 禁止确认成功
            throw new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR,
                    "pay.error.abnormal.successConflictConfirm");
        }
    }

    /// 校验资金交易当前状态允许执行「确认成功」(仅放行 FAIL/CLOSE/CANCEL)
    ///
    /// 调用前须已排除 SUCCESS: 回调竞态已翻成功的异常单直接闭环, 不走翻转流程。
    private void assertConfirmableTradeStatus(PayTrade trade) {
        if (!CONFIRMABLE_TRADE_STATUSES.contains(trade.getStatus())) {
            // 支付: 仅 FAIL/CLOSE/CANCEL 终态可人工确认成功, 避免处理中的交易被静默跳过
            throw new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR,
                    "pay.error.abnormal.tradeStatusNotConfirmable", trade.getStatus());
        }
    }

    /// 金额不一致的异常单确认时必须填写备注(避免按订单金额盲目入账)
    private void assertAmountConfirmed(AbnormalOrder abnormal, String remark) {
        boolean amountMismatched = Objects.nonNull(abnormal.getChannelAmount())
                && !Objects.equals(abnormal.getChannelAmount(), abnormal.getAmount());
        if (amountMismatched && StrUtil.isBlank(remark)) {
            // 支付: 金额不一致的异常订单确认时必须填写处置备注
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.abnormal.remarkRequired");
        }
    }

    /// 回写处置结果
    private void markHandled(AbnormalOrder abnormal, AbnormalHandleStatusEnum status,
                             String action, String handler, String remark) {
        abnormal.setHandleStatus(status.getCode())
                .setHandleAction(action)
                .setHandler(handler)
                .setHandleTime(OffsetDateTime.now(ZoneOffset.UTC));
        if (StrUtil.isNotBlank(remark)) {
            abnormal.setHandleRemark(StrUtil.maxLength(remark, 300));
        }
        if (abnormalOrderManager.updateById(abnormal) != 1) {
            throw new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR, "pay.error.abnormal.alreadyHandled");
        }
    }

    /// 已核实的成功证据补齐通道交易号，随资金状态一起写入。
    private void applyChannelOrderNo(AbnormalOrder abnormal, PayTrade trade) {
        String confirmedOrderNo = abnormal.getOutOrderNo();
        if (StrUtil.isBlank(confirmedOrderNo)
                || !PayFundStatusEnum.SUCCESS.getCode().equals(abnormal.getChannelStatus())) {
            return;
        }
        if (StrUtil.isBlank(trade.getOutOrderNo())) {
            trade.setOutOrderNo(confirmedOrderNo);
        } else if (!Objects.equals(trade.getOutOrderNo(), confirmedOrderNo)) {
            throw new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR, "error.payment.order.channelOrderConflict");
        }
    }
}
