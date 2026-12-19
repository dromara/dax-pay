package cn.daxpay.open.payment.trade.runtime.service.close;

import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.common.lock.TradeLockKeys;
import cn.daxpay.open.payment.trade.enums.GatewayOrderStatusEnum;
import cn.daxpay.open.payment.trade.enums.PayFundStatusEnum;
import cn.daxpay.open.payment.trade.enums.PayTradeTypeEnum;
import cn.daxpay.open.payment.strategy.PaymentStrategyFactory;
import cn.daxpay.open.payment.strategy.pay.AbsPayCloseStrategy;
import cn.daxpay.open.payment.trade.runtime.service.sync.PaySyncService;
import cn.daxpay.open.payment.strategy.pay.PayStrategyContext;
import cn.daxpay.open.payment.trade.order.dao.GatewayPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.NormalPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.entity.GatewayPayOrder;
import cn.daxpay.open.payment.trade.order.entity.NormalPayOrder;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.record.entity.PayCloseRecord;
import cn.daxpay.open.payment.trade.record.service.PayCloseRecordService;
import cn.daxpay.open.payment.trade.runtime.service.lookup.PayTradeLookupService;
import cn.daxpay.open.payment.trade.runtime.service.pay.common.PayUniHandleService;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayCloseParam;
import cn.daxpay.open.platform.common.i18n.util.BizErrorMessageUtil;
import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.code.DaxPayErrorCode;
import cn.daxpay.open.platform.core.enums.pay.pay.CloseTypeEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.PayFailureException;
import cn.daxpay.open.platform.common.redis.lock.LockExecutor;
import cn.daxpay.open.platform.core.exception.operation.OperationFailException;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/// # 支付关闭和撤销服务
///
/// 所属 `runtime/close` 超时关单领域, 该领域内聚了三部分:
/// - service/ — 关单与超时关单服务(本类 + GatewayTimeoutService)
/// - consumer/ — Artemis 延时消息消费者(NormalPayTimeoutConsumer, GatewayTimeoutConsumer)
/// - job/ — 兜底定时任务(NormalPayTimeoutJob, GatewayTimeoutJob)
///
/// 消息契约(消息体 + 队列常量)位于 `runtime/mq/`, 作为 pay 注册方与 close 消费方的共享层,
/// 避免 pay → close 的跨领域环依赖。
@Slf4j
@Service
@RequiredArgsConstructor
public class PayCloseService {

    private final PayTradeManager payTradeManager;
    private final NormalPayOrderManager payNormalOrderManager;
    private final GatewayPayOrderManager gatewayPayOrderManager;
    private final PayTradeLookupService payTradeLookupService;
    private final PayUniHandleService payUniHandleService;
    private final PayCloseRecordService payCloseRecordService;
    private final LockExecutor lockExecutor;
    private final PaymentContext paymentContext;
    private final CloseRetryService retries;
    private final TimeoutCloseExecutor timeoutClose;
    private final PaySyncService syncService;

    /// 按容器ID关闭/撤销订单(含网关预下单未生成 Trade 的兜底)
    ///
    /// 供容器视角的对外 Service(Admin/Merchant)调用, 消除两端重复的容器状态校验与预下单分支。
    public void closeByContainer(Long containerId, String tradeType, boolean useCancel) {
        // 网关: 预下单后可能尚未生成 Trade
        if (Objects.equals(tradeType, PayTradeTypeEnum.GATEWAY.getCode())) {
            GatewayPayOrder order = gatewayPayOrderManager.findById(containerId)
                    .orElseThrow(() -> new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.payOrderNotExist"));
            this.closeGateway(order, useCancel);
            return;
        }
        // 普通支付等其他形态: 直接反查 Trade 关单
        PayTrade trade = payTradeManager.findByContainerId(containerId, tradeType)
                .orElseThrow(() -> new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.payOrderNotExist"));
        this.closeOrder(trade, useCancel);
    }

    /// 先获取网关支付锁，再查凭证并获取交易锁，防止首付尚未提交时直接关闭容器。
    private void closeGateway(GatewayPayOrder boot, boolean useCancel) {
        lockExecutor.run(TradeLockKeys.gatewayPay(boot.getOrderNo()), TradeLockKeys.LONG_EXPIRE, TradeLockKeys.LONG_WAIT, () -> {
            GatewayPayOrder order = gatewayPayOrderManager.findById(boot.getId())
                    .orElseThrow(() -> new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.payOrderNotExist"));
            if (!List.of(GatewayOrderStatusEnum.WAIT_PAY.getCode(), GatewayOrderStatusEnum.PAYING.getCode())
                    .contains(order.getStatus())) {
                // 支付: 订单不是支付中, 无法进行关闭订单
                throw new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR, "pay.error.pay.closeNotPaying");
            }
            PayTrade trade = payTradeManager.findByContainerId(order.getId(), PayTradeTypeEnum.GATEWAY.getCode()).orElse(null);
            if (Objects.nonNull(trade)) {
                this.closeOrder(trade, useCancel);
            } else {
                payUniHandleService.gatewayOrderClose(order);
            }
        }, () -> new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.pay.closeProcessing"));
    }

    /// 关闭支付(商户 API)
    ///
    /// 单号解析统一委托 [PayTradeLookupService](与查单/同步口径一致): orderNo 兼容资金交易号与容器单号,
    /// bizOrderNo 匹配普通/网关两种容器; 网关预下单未支付没有资金交易, 直接关容器。
    public void close(NormalPayCloseParam param) {
        // 是否撤销: useCancel 为包装类型, 客户端不传时为 null, 统一兜底为 false(关单)
        boolean useCancel = Boolean.TRUE.equals(param.getUseCancel());
        String mchNo = StrUtil.blankToDefault(param.getMchNo(), paymentContext.getMchNo());
        PayTradeLookupService.ContainerRef ref = payTradeLookupService.resolveContainer(
                mchNo, param.getOrderNo(), param.getBizOrderNo(), null);
        // 仅网关预下单未支付会出现「无资金交易」，有无凭证都在网关锁内重新判断
        if (Objects.equals(ref.tradeType(), PayTradeTypeEnum.GATEWAY) && Objects.nonNull(ref.gateway())) {
            this.closeGateway(ref.gateway(), useCancel);
            return;
        }
        // 已发起支付: 关资金交易
        if (Objects.nonNull(ref.trade())) {
            this.closeOrder(ref.trade(), useCancel);
            return;
        }
        // 支付: 支付订单不存在
        throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.payOrderNotExist");
    }

    /// 关闭支付记录
    public void closeOrder(PayTrade trade, boolean useCancel) {
        if (!List.of(PayFundStatusEnum.INIT.getCode(), PayFundStatusEnum.PROCESSING.getCode())
                .contains(trade.getStatus())) {
            // 支付: 订单不是支付中, 无法进行关闭订单
            throw new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR, "pay.error.pay.closeNotPaying");
        }
        // 锁内含通道 HTTP 关单, 使用长租期避免通道响应慢导致锁提前过期
        lockExecutor.run(
                TradeLockKeys.trade(trade.getId()),
                TradeLockKeys.LONG_EXPIRE,
                TradeLockKeys.LONG_WAIT,
                () -> {
                    // 持锁后二次读取状态, 避免与回调成功竞态把已成功单关掉
                    PayTrade locked = payTradeManager.findById(trade.getId()).orElse(null);
                    if (Objects.isNull(locked)) {
                        // 支付: 支付订单不存在
                        throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.payOrderNotExist");
                    }
                    if (!List.of(PayFundStatusEnum.INIT.getCode(), PayFundStatusEnum.PROCESSING.getCode())
                            .contains(locked.getStatus())) {
                        // 状态已变(如回调已成功), 不写失败关单记录
                        // 支付: 订单不是支付中, 无法进行关闭订单
                        throw new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR, "pay.error.pay.closeNotPaying");
                    }
                    PayTrade current = locked;
                    try {
                        CloseTypeEnum closeType;
                        if (Objects.equals(PayFundStatusEnum.INIT.getCode(), current.getStatus())) {
                            closeType = CloseTypeEnum.CLOSE;
                            payUniHandleService.payClose(current, false);
                        } else {
                            closeType = useCancel ? CloseTypeEnum.CANCEL : CloseTypeEnum.CLOSE;
                            ContainerInfo info = loadContainerInfo(current);
                            var context = new PayStrategyContext()
                                    .setTrade(current)
                                    .setChannelMchNo(info.channelMchNo())
                                    .setCapability(info.capability())
                                    .setChannelAppId(info.channelAppId())
                                    .setSpAppId(info.spAppId()).setSubAppId(info.subAppId())
                                    .setLegacyAppSnapshot(info.legacyAppSnapshot())
                                    .setClientIp(info.clientIp());
                            AbsPayCloseStrategy strategy = PaymentStrategyFactory.createByProduct(
                                    info.product(), AbsPayCloseStrategy.class);
                            strategy.doBeforeClose(context);
                            strategy.doClose(context, useCancel);
                            payUniHandleService.payClose(current, useCancel);
                        }
                        // 成功路径无错误明细, 显式选 String 重载
                        this.saveRecord(current, closeType, (String) null);
                    } catch (Exception e) {
                        log.error("关闭订单失败, id: {}:", current.getId(), e);
                        // 失败明细结构化留存 key/args, 查询时按请求语言重译
                        this.saveRecord(current, useCancel ? CloseTypeEnum.CANCEL : CloseTypeEnum.CLOSE,
                                BizErrorMessageUtil.resolveDetail(e));
                        if (e instanceof PayFailureException || e instanceof BizInfoException) {
                            if (e instanceof RuntimeException re) {
                                throw re;
                            }
                        }
                        // 支付: 关闭订单失败
                        throw new OperationFailException(CommonCode.FAIL_CODE, "pay.error.pay.closeFailed");
                    }
                },
                () -> new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.pay.closeProcessing")
        );
    }

    /// 超时自动关单(幂等)
    ///
    /// 定时/MQ 场景无商户登录上下文：引导读用 NotTenant，再按交易 mchNo 装载后走租户内关单。
    /// 仅 setMchNo，不校验商户启用（禁用商户历史单仍需超时关）。
    public void closeForTimeout(String tradeNo) {
        PayTrade boot = payTradeManager.findByTradeNoNotTenant(tradeNo).orElse(null);
        if (Objects.isNull(boot)) {
            return;
        }
        // 交易维度的兜底扫描可能绕过网关容器入口，也要与首付共用订单锁。
        if (PayTradeTypeEnum.GATEWAY.getCode().equals(boot.getTradeType())) {
            GatewayPayOrder order = gatewayPayOrderManager.findByIdNotTenant(boot.getContainerId()).orElse(null);
            if (order != null) {
                lockExecutor.tryRun(TradeLockKeys.gatewayPay(order.getOrderNo()), TradeLockKeys.LONG_EXPIRE,
                        TradeLockKeys.SHORT_WAIT, () -> this.closeTradeForTimeout(boot));
            }
            return;
        }
        this.closeTradeForTimeout(boot);
    }

    /// 网关调用方已持有订单锁，只获取交易锁，避免重复抢锁。
    void closeTradeForTimeout(PayTrade boot) {
        String tradeNo = boot.getTradeNo();
        if (!Objects.equals(PayFundStatusEnum.PROCESSING.getCode(), boot.getStatus())) {
            return;
        }
        if (StrUtil.isBlank(boot.getMchNo())) {
            log.error("超时关单交易缺少 mchNo, tradeNo={}", tradeNo);
            return;
        }
        // 锁内含通道 HTTP 关单, 使用长租期覆盖通道超时; 短等待抢不到直接交下轮定时兜底
        if (!lockExecutor.tryRun(TradeLockKeys.trade(boot.getId()), TradeLockKeys.LONG_EXPIRE, TradeLockKeys.SHORT_WAIT, () ->
                paymentContext.runAs(() -> {
                    paymentContext.setMchNo(boot.getMchNo());
                    PayTrade trade = payTradeManager.findByTradeNo(tradeNo).orElse(null);
                    if (Objects.isNull(trade)
                            || !Objects.equals(PayFundStatusEnum.PROCESSING.getCode(), trade.getStatus())) {
                        return;
                    }
                    var retry = retries.loadOrAdopt(trade);
                    if (retry != null && !retries.claim(retry)) {
                        return;
                    }
                    try {
                        ContainerInfo info = loadContainerInfo(trade);
                        if (retries.blocked(trade, info.channelMchNo())) {
                            retries.pause(trade, retry);
                            return;
                        }
                        if (retry != null) {
                            syncService.retryLocked(trade, retry.getNextRetryTime() == null);
                            return;
                        }
                        var context = new PayStrategyContext()
                                .setTrade(trade)
                                .setChannelMchNo(info.channelMchNo())
                                .setCapability(info.capability())
                                .setChannelAppId(info.channelAppId())
                                .setSpAppId(info.spAppId()).setSubAppId(info.subAppId())
                                .setLegacyAppSnapshot(info.legacyAppSnapshot())
                                .setClientIp(info.clientIp());
                        AbsPayCloseStrategy strategy = PaymentStrategyFactory.createByProduct(
                                info.product(), AbsPayCloseStrategy.class);
                        timeoutClose.execute(strategy, context, info.bizOrderNo(), info.product(), info.channel());
                    } catch (Exception e) {
                        log.error("超时关单或复查失败, 保持PROCESSING待同步确认, tradeNo={}", tradeNo, e);
                        retries.failed(trade, retry, e);
                        return;
                    }
                    // 通道关闭成功才本地关单
                    payUniHandleService.payTimeout(trade);
                }))) {
            log.warn("超时关单获取锁失败(并发关单进行中), 交由兜底任务处理, tradeNo={}", tradeNo);
        }
    }

    /// 记录关单流水(含成功/失败标记)
    ///
    /// 仅传原始文案(成功路径传 null), 无结构化 key/args。
    private void saveRecord(PayTrade trade, CloseTypeEnum closeType, String errMsg) {
        this.saveRecord(trade, closeType, new BizErrorMessageUtil.BizErrorDetail(errMsg, null, null));
    }

    /// 记录关单流水(含成功/失败标记与结构化错误 key/args)
    ///
    /// error_msg 落固定中文文案(由实体 setter 按 300 截断), error_key/error_args 供查询时按请求语言重译。
    private void saveRecord(PayTrade trade, CloseTypeEnum closeType, BizErrorMessageUtil.BizErrorDetail detail) {
        ContainerInfo info = loadContainerInfo(trade);
        PayCloseRecord record = new PayCloseRecord()
                .setAppId(trade.getAppId())
                .setTradeNo(trade.getTradeNo())
                .setBizTradeNo(info.bizOrderNo())
                .setProduct(info.product())
                .setChannel(info.channel())
                .setClosed(StrUtil.isBlank(detail.message()))
                .setCloseType(closeType.getCode())
                .setErrorMsg(detail.message())
                .setErrorKey(detail.errorKey())
                .setErrorArgs(detail.errorArgsJson());
        record.setMchNo(trade.getMchNo());
        payCloseRecordService.saveRecord(record);
    }

    /// 从容器(normal/gateway)提取关闭流程所需字段
    private ContainerInfo loadContainerInfo(PayTrade trade) {
        if (Objects.equals(trade.getTradeType(), PayTradeTypeEnum.GATEWAY.getCode())) {
            GatewayPayOrder order = gatewayPayOrderManager.findById(trade.getContainerId()).orElse(null);
            if (Objects.nonNull(order)) {
                return new ContainerInfo(
                        order.getProduct(), order.getChannel(), order.getBizOrderNo(),
                        order.getChannelMchNo(), order.getCapability(), order.getChannelAppId(), order.getClientIp(),
                        order.getSpAppId(), order.getSubAppId(), order.getRequestChannelAppId() == null);
            }
        } else {
            NormalPayOrder order = payNormalOrderManager.findById(trade.getContainerId()).orElse(null);
            if (Objects.nonNull(order)) {
                return new ContainerInfo(
                        order.getProduct(), order.getChannel(), order.getBizOrderNo(),
                        order.getChannelMchNo(), order.getCapability(), order.getChannelAppId(), order.getClientIp(),
                        order.getSpAppId(), order.getSubAppId(), order.getRequestChannelAppId() == null);
            }
        }
        throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.payOrderNotExist");
    }

    private record ContainerInfo(
            String product, String channel, String bizOrderNo,
            String channelMchNo, String capability, String channelAppId, String clientIp,
            String spAppId, String subAppId, boolean legacyAppSnapshot) {}
}
