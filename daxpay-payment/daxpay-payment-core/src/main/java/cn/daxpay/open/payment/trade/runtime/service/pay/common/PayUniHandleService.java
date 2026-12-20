package cn.daxpay.open.payment.trade.runtime.service.pay.common;

import cn.daxpay.open.payment.trade.enums.GatewayOrderStatusEnum;
import cn.daxpay.open.payment.trade.enums.NormalPayOrderStatusEnum;
import cn.daxpay.open.payment.trade.enums.PayFundStatusEnum;
import cn.daxpay.open.payment.trade.enums.PayTradeTypeEnum;
import cn.daxpay.open.payment.trade.runtime.bo.PaySyncResultBo;
import cn.daxpay.open.payment.trade.runtime.bo.PayTradeResultBo;
import cn.daxpay.open.payment.trade.runtime.event.GatewayPaySuccessEvent;
import cn.daxpay.open.payment.trade.runtime.event.NormalPaySuccessEvent;
import cn.daxpay.open.payment.trade.order.dao.GatewayPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.NormalPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.entity.GatewayPayOrder;
import cn.daxpay.open.payment.trade.order.entity.NormalPayOrder;
import cn.daxpay.open.payment.trade.order.entity.PayReceiptContainer;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.notice.service.TradeNoticeBridge;
import cn.daxpay.open.payment.trade.flow.service.FundFlowService;
import cn.daxpay.open.payment.trade.runtime.service.plugin.PayPluginAssistService;
import cn.daxpay.open.payment.strategy.device.PaySuccessDeviceHook;
import cn.daxpay.open.payment.trade.util.PayTradeAmountUtil;
import cn.daxpay.open.payment.trade.util.PayTradeProviderUtil;
import cn.daxpay.open.platform.common.i18n.util.BizErrorMessageUtil;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.code.DaxPayErrorCode;
import cn.daxpay.open.platform.core.code.PayErrorCode;
import cn.daxpay.open.platform.core.enums.pay.channel.PayProviderEnum;
import cn.daxpay.open.platform.core.enums.pay.channel.ChannelEnum;
import cn.daxpay.open.platform.core.exception.ChannelResultUnknownException;
import cn.daxpay.open.platform.core.enums.pay.notice.NoticeEventEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Objects;
import java.util.Set;
import java.util.function.ToIntFunction;
import java.util.function.LongFunction;

/// # 交易统一处理服务
///
/// 支付成功/失败/关闭后的统一处理逻辑, 按 trade_type 回写对应业务容器。
/// 双容器([NormalPayOrder] / [GatewayPayOrder])经 [PayReceiptContainer] 契约统一操作,
/// 加载/保存与各终态业务码差异由 [ContainerRoute] 路由承载。
/// 通道回执字段(含 payBody)统一写容器; trade 仅资金态、outOrderNo、relationOrderNo(实际上送串)。
@Slf4j
@Service
@RequiredArgsConstructor
public class PayUniHandleService {

    private final PayTradeManager payTradeManager;
    private final NormalPayOrderManager payNormalOrderManager;
    private final GatewayPayOrderManager gatewayPayOrderManager;
    private final PayPluginAssistService payPluginAssistService;
    private final TradeNoticeBridge tradeNoticeBridge;
    private final PayRiskAssistService payRiskAssistService;
    private final FundFlowService fundFlowService;
    /// 支付成功事件发布器(同事务同步广播给功能域, 如自动分账建任务)
    private final ApplicationEventPublisher eventPublisher;
    /// 设备通知旁路 SPI(虚拟设备播报/打印; 设备域模块未装配时无 Bean 静默跳过)
    private final ObjectProvider<PaySuccessDeviceHook> paySuccessDeviceHookProvider;

    /// 支付发起后处理
    /// 不论是否完成都更新交易单; 仅资金状态为 SUCCESS 时同步容器为 PAID。
    /// 回执字段(transOrderNo/buyerId/payBody 等)写容器; 特殊 relation 同步写 trade。
    @Transactional(rollbackFor = Exception.class)
    public PayTrade payAfterHandel(PayTrade trade, PayTradeResultBo result) {
        boolean validReceipt = applyImmediateReceipt(trade, result);
        // 特殊通道返回的上送变形号写 trade 反查权威
        if (Objects.nonNull(result.getRelationOrderNo())) {
            trade.setRelationOrderNo(result.getRelationOrderNo());
        }
        // CAS 前置态: 支付发起后仅 INIT/PROCESSING 可流转
        Set<String> expectFrom = Set.of(
                PayFundStatusEnum.INIT.getCode(),
                PayFundStatusEnum.PROCESSING.getCode());
        ContainerRoute route = router(trade);
        PayReceiptContainer order = route.loader().apply(trade.getContainerId());
        // 渠道分布报表依赖 trade.provider: 空则从容器/method 兜底
        applyProviderFallback(trade, order);
        if (!updateTradeWithPosted(trade, expectFrom)) {
            log.warn("payAfterHandel CAS 失败, 状态已被其他线程改变, tradeNo={}", trade.getTradeNo());
            // 回调或关单已先完成，响应以落库的资金态为准，不能沿用本次通道返回的状态。
            return payTradeManager.findById(trade.getId())
                    .orElseThrow(() -> new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                            "pay.error.payOrderNotExist"));
        }
        order = route.requireLoaded(order);
        if (validReceipt) {
            applyReceipts(order, result);
        } else {
            var detail = BizErrorMessageUtil.resolveDetail(new ChannelResultUnknownException("pay.error.channelResultUnknown"));
            order.setErrorMsg(truncateErrorMsg(detail.message()));
            order.setErrorKey(detail.errorKey());
            order.setErrorArgs(detail.errorArgsJson());
        }
        if (PayFundStatusEnum.SUCCESS.getCode().equals(trade.getStatus())) {
            markContainerPaid(trade, order, route);
        } else {
            route.save(order);
        }
        // 出站通知 + 插件 + 事后风控: 仅支付成功时
        if (Objects.equals(trade.getStatus(), PayFundStatusEnum.SUCCESS.getCode())) {
            this.afterSuccess(trade, result.getBuyerId());
        }
        return trade;
    }

    /// 微信、支付宝即时完成依据原订单总额确认，折扣后的实付金额仅供展示。
    private boolean applyImmediateReceipt(PayTrade trade, PayTradeResultBo result) {
        String outOrderNo = result.getOutOrderNo();
        if (StrUtil.isNotBlank(outOrderNo) && StrUtil.isNotBlank(trade.getOutOrderNo())
                && !Objects.equals(outOrderNo, trade.getOutOrderNo())) {
            log.warn("支付回执通道单号与已绑定号码不一致，等待同步: tradeNo={}", trade.getTradeNo());
            return false;
        }
        if (result.isComplete()
                && (ChannelEnum.ALIPAY.getCode().equals(trade.getChannel()) || ChannelEnum.WECHAT.getCode().equals(trade.getChannel()))
                && (StrUtil.isBlank(outOrderNo) || result.getTotalAmount() == null
                        || !Objects.equals(result.getTotalAmount(), trade.getAmount()))) {
            log.warn("支付回执金额或单号待核实: tradeNo={}, channel={}, orderAmount={}, receiptTotal={}",
                    trade.getTradeNo(), trade.getChannel(), trade.getAmount(), result.getTotalAmount());
            return false;
        }
        if (StrUtil.isNotBlank(outOrderNo)) {
            trade.setOutOrderNo(outOrderNo);
        }
        if (result.isComplete()) {
            trade.setStatus(PayFundStatusEnum.SUCCESS.getCode());
            trade.setPayTime(result.getFinishTime() == null
                    ? OffsetDateTime.now(ZoneOffset.UTC) : result.getFinishTime());
            trade.setCloseTime(null);
        }
        return true;
    }

    /// 支付成功后续处理(同步路径), 含通道回执写容器
    @Transactional(rollbackFor = Exception.class)
    public boolean paySuccess(PayTrade trade, PaySyncResultBo syncResult) {
        // CAS 前置态: 同步路径仅 PROCESSING 可翻转(终态收款证据走异常订单人工处置, 2026-08-29 决策)
        Set<String> expectFrom = Set.of(
                PayFundStatusEnum.PROCESSING.getCode());
        ContainerRoute route = router(trade);
        PayReceiptContainer order = route.loader().apply(trade.getContainerId());
        applySyncReceipts(trade, order, syncResult);
        applyProviderFallback(trade, order);
        if (!updateTradeWithPosted(trade, expectFrom)) {
            log.warn("paySuccess(sync) CAS 失败, 状态已被其他线程改变, tradeNo={}", trade.getTradeNo());
            return false;
        }
        markContainerPaid(trade, order, route);
        this.afterSuccess(trade, Objects.nonNull(syncResult) ? syncResult.getBuyerId() : null);
        return true;
    }

    /// 支付成功后续处理(回调路径)；可选回写 buyerId 后补录风控
    @Transactional(rollbackFor = Exception.class)
    public void paySuccess(PayTrade trade, String buyerId) {
        // CAS 前置态: 回调路径仅 PROCESSING/INIT 可流转为 SUCCESS
        Set<String> expectFrom = Set.of(
                PayFundStatusEnum.PROCESSING.getCode(),
                PayFundStatusEnum.INIT.getCode());
        ContainerRoute route = router(trade);
        PayReceiptContainer order = route.loader().apply(trade.getContainerId());
        if (Objects.nonNull(order) && StrUtil.isNotBlank(buyerId)) {
            order.setBuyerId(buyerId);
        }
        applyProviderFallback(trade, order);
        if (!updateTradeWithPosted(trade, expectFrom)) {
            log.warn("paySuccess(callback) CAS 失败, 状态已被其他线程改变, tradeNo={}", trade.getTradeNo());
            return;
        }
        markContainerPaid(trade, order, route);
        // 商户出站通知(系统协议)
        this.afterSuccess(trade, buyerId);
    }

    /// 人工确认支付成功(异常订单处置专用)
    ///
    /// 终态(FAIL/CLOSE/CANCEL)翻转为 SUCCESS: 由运营在异常订单页核实通道已收款后触发,
    /// 入账时间取处置时刻(通道完成时间未结构化留存, 补单语义)。
    /// 统一走 [afterSuccess] 补发商户 PAY_SUCCESS 通知/插件/事后风控/资金流水。
    @Transactional(rollbackFor = Exception.class)
    public void confirmPaySuccess(PayTrade trade) {
        // CAS 前置态: 仅终态 FAIL/CLOSE/CANCEL 可人工确认翻转
        Set<String> expectFrom = Set.of(
                PayFundStatusEnum.FAIL.getCode(),
                PayFundStatusEnum.CLOSE.getCode(),
                PayFundStatusEnum.CANCEL.getCode());
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        trade.setStatus(PayFundStatusEnum.SUCCESS.getCode());
        trade.setPayTime(now);
        trade.setCloseTime(null);
        ContainerRoute route = router(trade);
        PayReceiptContainer order = route.loader().apply(trade.getContainerId());
        applyProviderFallback(trade, order);
        if (!updateTradeWithPosted(trade, expectFrom)) {
            log.warn("confirmPaySuccess CAS 失败, 状态已被其他线程改变, tradeNo={}", trade.getTradeNo());
            // 异常订单确认成功禁止静默失败(避免调用方继续将异常单置为已确认)
            throw new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR,
                    "pay.error.abnormal.confirmCasFailed");
        }
        markContainerPaid(trade, order, route);
        this.afterSuccess(trade, null);
    }

    /// 支付成功统一后置动作: 资金流水 + 支付成功事件 + 商户出站通知 + 插件 + 事后风控 + 设备通知旁路
    private void afterSuccess(PayTrade trade, String buyerId) {
        // 资金流水(收款, 幂等)
        fundFlowService.savePayFlow(trade);
        // 普通订单/网关单支付成功广播(同事务同步消费, 监听方自行按来源过滤并幂等; 自动分账建任务挂本事件)
        if (!Objects.equals(trade.getTradeType(), PayTradeTypeEnum.GATEWAY.getCode())) {
            NormalPayOrder order = payNormalOrderManager.findById(trade.getContainerId()).orElse(null);
            eventPublisher.publishEvent(new NormalPaySuccessEvent().setOrder(order));
        } else {
            GatewayPayOrder gatewayOrder = gatewayPayOrderManager.findById(trade.getContainerId()).orElse(null);
            eventPublisher.publishEvent(new GatewayPaySuccessEvent().setOrder(gatewayOrder));
        }
        // 商户出站通知(系统协议)
        tradeNoticeBridge.dispatchPay(trade, NoticeEventEnum.PAY_SUCCESS);
        payPluginAssistService.paySuccess(trade);
        // 事后风控补录（仅用付款用户 buyerId，不用通道内部 userId）
        payRiskAssistService.checkAfterPay(trade, buyerId);
        // 设备通知旁路(虚拟设备播报/小票; 实现内部异步且吞异常, 未装配设备域模块时静默跳过)
        PaySuccessDeviceHook deviceHook = paySuccessDeviceHookProvider.getIfAvailable();
        if (deviceHook != null) {
            deviceHook.broadcast(trade);
        }
    }

    /// 支付失败处理: 资金态 FAIL, 容器态 FAILED（与主动关单 closed 区分）
    ///
    /// 仅传原始文案(回调/同步路径的通道原文), 无结构化 key/args。
    @Transactional(rollbackFor = Exception.class)
    public boolean payFail(PayTrade trade, String errMsg) {
        return this.payFail(trade, new BizErrorMessageUtil.BizErrorDetail(errMsg, null, null));
    }

    /// 支付失败处理(结构化错误明细)
    ///
    /// 容器同时落 error_msg(固定中文文案) 与 error_key/error_args(供查询时按请求语言重译)。
    @Transactional(rollbackFor = Exception.class)
    public boolean payFail(PayTrade trade, BizErrorMessageUtil.BizErrorDetail detail) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        trade.setStatus(PayFundStatusEnum.FAIL.getCode());
        trade.setCloseTime(now);
        // CAS 前置态: 仅 PROCESSING 可转为 FAIL
        if (!updateTradeWithPosted(trade, Set.of(PayFundStatusEnum.PROCESSING.getCode()))) {
            log.warn("payFail CAS 失败, 状态已被其他线程改变, tradeNo={}", trade.getTradeNo());
            return false;
        }
        this.markContainerFailed(trade, now, detail);
        // 商户出站通知(系统协议)
        tradeNoticeBridge.dispatchPay(trade, NoticeEventEnum.PAY_FAIL);
        payPluginAssistService.payFail(trade);
        return true;
    }

    /// 支付关闭处理
    /// @param useCancel true=撤销(资金态置 CANCEL), false=关闭(资金态置 CLOSE)
    @Transactional(rollbackFor = Exception.class)
    public void payClose(PayTrade trade, boolean useCancel) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        trade.setStatus(useCancel
                ? PayFundStatusEnum.CANCEL.getCode()
                : PayFundStatusEnum.CLOSE.getCode());
        trade.setCloseTime(now);
        // CAS 前置态: INIT/PROCESSING 可关闭
        if (!updateTradeWithPosted(trade, Set.of(
                PayFundStatusEnum.INIT.getCode(),
                PayFundStatusEnum.PROCESSING.getCode()))) {
            log.warn("payClose CAS 失败, 状态已被其他线程改变, tradeNo={}", trade.getTradeNo());
            throw new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR, "pay.error.pay.closeNotPaying");
        }
        this.markContainerClosed(trade, now, false, null);
        // 商户出站通知: 撤销(资金态 CANCEL)发 PAY_CANCEL, 普通关闭发 PAY_CLOSE
        tradeNoticeBridge.dispatchPay(trade, useCancel ? NoticeEventEnum.PAY_CANCEL : NoticeEventEnum.PAY_CLOSE);
        payPluginAssistService.payClose(trade);
    }

    /// 支付超时关闭: 资金态 CLOSE, 容器态 EXPIRED
    @Transactional(rollbackFor = Exception.class)
    public void payTimeout(PayTrade trade) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        trade.setStatus(PayFundStatusEnum.CLOSE.getCode());
        trade.setCloseTime(now);
        // CAS 前置态: 仅 PROCESSING 可超时关闭
        if (!updateTradeWithPosted(trade, Set.of(PayFundStatusEnum.PROCESSING.getCode()))) {
            log.warn("payTimeout CAS 失败, 状态已被其他线程改变, tradeNo={}", trade.getTradeNo());
            throw new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR, "pay.error.pay.closeNotPaying");
        }
        this.markContainerClosed(trade, now, true, null);
        // 商户出站通知: 超时关闭(容器态 EXPIRED)发 PAY_TIMEOUT, 区别于主动关单
        tradeNoticeBridge.dispatchPay(trade, NoticeEventEnum.PAY_TIMEOUT);
        payPluginAssistService.payClose(trade);
    }

    /// 回写入账金额后更新资金凭证（CAS 式，保证状态变更原子性）
    ///
    /// @param trade      已设置目标状态的实体
    /// @param expectFrom 合法的前置状态集合，仅当 DB 当前状态在此集合内时才更新
    /// @return true=更新成功；false=状态已被其他线程改变（调用方应幂等退出）
    private boolean updateTradeWithPosted(PayTrade trade, Set<String> expectFrom) {
        PayTradeAmountUtil.applyPostedAmount(trade);
        return payTradeManager.casUpdateStatus(trade, expectFrom);
    }

    /// 仅关闭网关容器(尚未创建 Trade 的预下单超时)
    @Transactional(rollbackFor = Exception.class)
    public void gatewayOrderTimeout(GatewayPayOrder order) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        order.setStatus(GatewayOrderStatusEnum.EXPIRED.getCode());
        order.setCloseTime(now);
        this.saveClosedGateway(order);
        tradeNoticeBridge.dispatchGateway(order, null, NoticeEventEnum.PAY_TIMEOUT);
    }

    /// 仅关闭网关容器(商户主动关单且尚无 Trade)
    @Transactional(rollbackFor = Exception.class)
    public void gatewayOrderClose(GatewayPayOrder order) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        order.setStatus(GatewayOrderStatusEnum.CLOSED.getCode());
        order.setCloseTime(now);
        this.saveClosedGateway(order);
        tradeNoticeBridge.dispatchGateway(order, null, NoticeEventEnum.PAY_CLOSE);
    }

    private void saveClosedGateway(GatewayPayOrder order) {
        if (gatewayPayOrderManager.updateById(order) != 1) {
            // 支付: 容器状态发生变化，不能返回关单成功
            throw new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR, "pay.error.pay.closeNotPaying");
        }
    }

    /// 容器置已支付; 若已加载实体则复用, 避免重复查询, 并同步 provider 回填
    private void markContainerPaid(PayTrade trade, PayReceiptContainer order, ContainerRoute route) {
        route.requireLoaded(order);
        order.setStatus(route.paidCode());
        order.setPayTime(trade.getPayTime());
        order.setCloseTime(null);
        order.setErrorMsg(null);
        order.setErrorKey(null);
        order.setErrorArgs(null);
        if (StrUtil.isNotBlank(trade.getProvider())) {
            order.setProvider(trade.getProvider());
        }
        // 终态不再保留付款码明文(仅支付发起时上送通道)
        clearAuthCodeOnTerminal(order);
        route.save(order);
    }

    /// 支付失败: 容器 FAILED
    private void markContainerFailed(PayTrade trade, OffsetDateTime now, BizErrorMessageUtil.BizErrorDetail detail) {
        String msg = truncateErrorMsg(detail.message());
        ContainerRoute route = router(trade);
        PayReceiptContainer order = route.require(trade.getContainerId());
        order.setStatus(route.failedCode());
        order.setCloseTime(now);
        order.setErrorMsg(msg);
        order.setErrorKey(detail.errorKey());
        order.setErrorArgs(detail.errorArgsJson());
        // 终态不再保留付款码明文(仅支付发起时上送通道)
        clearAuthCodeOnTerminal(order);
        route.save(order);
    }

    /// 容器置关闭(CLOSED)或超时(EXPIRED)
    private void markContainerClosed(PayTrade trade, OffsetDateTime now, boolean expired, String errMsg) {
        ContainerRoute route = router(trade);
        PayReceiptContainer order = route.require(trade.getContainerId());
        order.setStatus(expired ? route.expiredCode() : route.closedCode());
        order.setCloseTime(now);
        if (Objects.nonNull(errMsg)) {
            order.setErrorMsg(truncateErrorMsg(errMsg));
        }
        // 终态不再保留付款码明文(仅支付发起时上送通道)
        clearAuthCodeOnTerminal(order);
        route.save(order);
    }

    /// 终态清空付款码明文(仅普通支付容器有该字段, 网关容器无付款码)
    ///
    /// 付款码为一次性敏感凭证, 仅在支付发起时上送通道; 订单进终态(成功/失败/关闭/超时)后不再保留明文。
    /// 实体的 authCode 字段为 ALWAYS 更新策略, 置 null 才能落库为空。
    private static void clearAuthCodeOnTerminal(PayReceiptContainer order) {
        if (order instanceof NormalPayOrder normalOrder) {
            normalOrder.setAuthCode(null);
        }
    }

    /// 错误信息截断, 避免通道超长报文撑爆列
    private static String truncateErrorMsg(String errMsg) {
        if (Objects.isNull(errMsg)) {
            return null;
        }
        return errMsg.length() <= 500 ? errMsg : errMsg.substring(0, 500);
    }

    /// 容器写入支付回执字段(transOrderNo/buyerId/payBody 等)
    private void applyReceipts(PayReceiptContainer order, PayTradeResultBo result) {
        order.setTransOrderNo(result.getTransOrderNo());
        // 特殊通道返回变形上送号时回写容器展示; 空则保留创建时的 orderNo 副本
        if (Objects.nonNull(result.getRelationOrderNo())) {
            order.setRelationOrderNo(result.getRelationOrderNo());
        }
        order.setBuyerId(result.getBuyerId());
        order.setTradeProduct(result.getTradeProduct());
        order.setTradeWay(result.getTradeWay());
        order.setBankType(result.getBankType());
        order.setPromotionType(result.getPromotionType());
        // 支付参数体仅落容器, 作为已拉起缓存标记
        order.setPayBody(result.getPayBody());
        order.setPayBodyType(Objects.nonNull(result.getPayBodyType())
                ? result.getPayBodyType().getCode() : null);
        // 成功回执同时清空结构化错误, 避免读时残留旧 error_key 覆盖已清空的 error_msg
        order.setErrorMsg(null);
        order.setErrorKey(null);
        order.setErrorArgs(null);
    }

    /// 容器写入同步查单回执字段(含 provider 回填)
    private void applySyncReceipts(PayTrade trade, PayReceiptContainer order, PaySyncResultBo syncResult) {
        if (Objects.isNull(syncResult)) {
            return;
        }
        if (Objects.nonNull(syncResult.getProvider())) {
            String providerCode = syncResult.getProvider().getCode();
            if (Objects.nonNull(order)) {
                order.setProvider(providerCode);
            }
            // 冗余至资金凭证, 渠道分布报表/资金列表免 JOIN 容器
            trade.setProvider(providerCode);
        }
        if (Objects.isNull(order)) {
            return;
        }
        order.setBuyerId(syncResult.getBuyerId());
        order.setTradeProduct(syncResult.getTradeProduct());
        order.setTradeWay(syncResult.getTradeWay());
        order.setBankType(syncResult.getBankType());
        order.setPromotionType(syncResult.getPromotionType());
        // 同步成功同时清空结构化错误, 避免读时残留旧 error_key 覆盖已清空的 error_msg
        order.setErrorMsg(null);
        order.setErrorKey(null);
        order.setErrorArgs(null);
    }

    /// 回调路径回填实际付款钱包(聚合支付一码多付)
    ///
    /// 聚合渠道下单时 provider 记的是聚合渠道([PayProviderEnum#AGGREGATE_PAY]), 通道回调带回实际使用的
    /// 钱包(微信/支付宝/云闪付)后回填, 资金凭证与容器订单按付款钱包维度统计。
    ///
    /// 仅在当前 provider 为空或为聚合渠道时回填: 分钱包渠道(下单即知钱包)的 provider
    /// 不会被异常回填覆盖; 调用方保证在成功回执落库(容器状态/时间更新)之前调用, 同事务提交。
    public void applyCallbackProvider(PayTrade trade, PayProviderEnum provider) {
        // 绝大多数回调不带实际钱包(分钱包通道): 静默返回, 不刷日志
        if (Objects.isNull(provider) || Objects.equals(provider, PayProviderEnum.AGGREGATE_PAY)) {
            return;
        }
        String current = trade.getProvider();
        if (StrUtil.isNotBlank(current) && !Objects.equals(current, PayProviderEnum.AGGREGATE_PAY.getCode())) {
            log.warn("聚合回调实际钱包不覆盖: tradeNo={}, 当前 provider={}, 回调 provider={}",
                    trade.getTradeNo(), current, provider.getCode());
            return;
        }
        String providerCode = provider.getCode();
        log.info("聚合回调回填 provider: tradeNo={}, {} -> {}", trade.getTradeNo(), current, providerCode);
        trade.setProvider(providerCode);
        // 容器 provider 随支付成功状态一次更新。
    }

    /// trade.provider 为空时从容器 provider / method 兜底, 并回写容器空 provider
    private void applyProviderFallback(PayTrade trade, PayReceiptContainer order) {
        String containerProvider = Objects.nonNull(order) ? order.getProvider() : null;
        String method = Objects.nonNull(order) ? order.getMethod() : null;
        String provider = PayTradeProviderUtil.coalesceProvider(trade.getProvider(), containerProvider, method);
        if (StrUtil.isBlank(provider)) {
            return;
        }
        trade.setProvider(provider);
        if (Objects.nonNull(order) && StrUtil.isBlank(order.getProvider())) {
            order.setProvider(provider);
        }
    }

    /// 容器路由: 按交易类型绑定容器加载/保存函数与各终态业务码
    ///
    /// loader 返回 null 表示容器不存在(预下单前的关单等场景); saver 的强转安全
    /// 由"容器必经同一路由的 loader 加载"保证。
    private record ContainerRoute(
            LongFunction<PayReceiptContainer> loader,
            ToIntFunction<PayReceiptContainer> saver,
            String paidCode,
            String failedCode,
            String closedCode,
            String expiredCode) {

        PayReceiptContainer require(Long id) {
            return requireLoaded(loader.apply(id));
        }

        PayReceiptContainer requireLoaded(PayReceiptContainer order) {
            if (order == null) {
                throw new BizInfoException(PayErrorCode.TRADE_STATUS_ERROR, "pay.error.payOrderNotExist");
            }
            return order;
        }

        void save(PayReceiptContainer order) {
            if (saver.applyAsInt(order) != 1) {
                throw new BizInfoException(PayErrorCode.TRADE_STATUS_ERROR, "pay.error.pay.processing");
            }
        }
    }

    /// 按资金凭证交易类型路由到对应业务容器
    private ContainerRoute router(PayTrade trade) {
        // 预授权/代扣/合单等预留形态尚无容器表: 禁止按普通容器兜底(会按 containerId 误读)
        if (!isGateway(trade)
                && !Objects.equals(trade.getTradeType(), PayTradeTypeEnum.NORMAL.getCode())) {
            throw new BizInfoException(PayErrorCode.TRADE_STATUS_ERROR,
                    "pay.error.containerTypeUnsupported", trade.getTradeType());
        }
        if (isGateway(trade)) {
            return new ContainerRoute(
                    id -> gatewayPayOrderManager.findById(id).orElse(null),
                    order -> gatewayPayOrderManager.updateById((GatewayPayOrder) order),
                    GatewayOrderStatusEnum.PAID.getCode(),
                    GatewayOrderStatusEnum.FAILED.getCode(),
                    GatewayOrderStatusEnum.CLOSED.getCode(),
                    GatewayOrderStatusEnum.EXPIRED.getCode());
        }
        return new ContainerRoute(
                id -> payNormalOrderManager.findById(id).orElse(null),
                order -> payNormalOrderManager.updateById((NormalPayOrder) order),
                NormalPayOrderStatusEnum.PAID.getCode(),
                NormalPayOrderStatusEnum.FAILED.getCode(),
                NormalPayOrderStatusEnum.CLOSED.getCode(),
                NormalPayOrderStatusEnum.EXPIRED.getCode());
    }

    /// 判断资金凭证是否为网关支付类型
    private boolean isGateway(PayTrade trade) {
        return Objects.equals(trade.getTradeType(), PayTradeTypeEnum.GATEWAY.getCode());
    }
}
