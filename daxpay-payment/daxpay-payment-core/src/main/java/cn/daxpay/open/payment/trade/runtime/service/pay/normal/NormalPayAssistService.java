package cn.daxpay.open.payment.trade.runtime.service.pay.normal;

import cn.daxpay.open.payment.merchant.service.channel.UnsettledBusinessGuard;
import cn.daxpay.open.payment.trade.runtime.service.pay.common.PayOrderGuard;

import cn.daxpay.open.platform.common.artemis.service.ArtemisTemplateService;
import cn.daxpay.open.platform.common.i18n.util.BizErrorMessageUtil;
import cn.daxpay.open.platform.common.json.util.JacksonUtil;
import cn.daxpay.open.platform.core.enums.pay.channel.CurrencyEnum;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.enums.pay.trade.TradeSourceEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.code.PayErrorCode;
import cn.daxpay.open.platform.core.util.DateTimeUtil;
import cn.daxpay.open.platform.core.util.TradeNoGenerateUtil;
import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.common.util.PayUtil;
import cn.daxpay.open.payment.merchant.service.store.MchStoreInfoService;
import cn.daxpay.open.payment.strategy.pay.PayStrategyContext;
import cn.daxpay.open.payment.trade.alloc.auto.service.AllocAutoRuleService;
import cn.daxpay.open.payment.trade.alloc.enums.TradeAllocStatusEnum;
import cn.daxpay.open.payment.trade.alloc.runtime.service.AllocCapabilityService;
import cn.daxpay.open.payment.trade.enums.NormalPayOrderStatusEnum;
import cn.daxpay.open.payment.trade.enums.PayFundStatusEnum;
import cn.daxpay.open.payment.trade.enums.PayTradeTypeEnum;
import cn.daxpay.open.payment.trade.order.dao.NormalPayOrderManager;
import cn.daxpay.open.payment.trade.order.entity.NormalPayOrder;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.runtime.bo.PayEntryInput;
import cn.daxpay.open.payment.trade.runtime.mq.NormalPayTimeoutMessage;
import cn.daxpay.open.payment.trade.runtime.mq.PayArtemisConstants;
import cn.daxpay.open.payment.trade.util.PayTradeInitUtil;
import cn.daxpay.open.payment.trade.util.PayTradeProviderUtil;
import cn.daxpay.open.payment.trade.util.UnipayPayStatusMapper;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam;
import cn.daxpay.open.payment.unipay.result.trade.pay.NormalPayResult;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Objects;
import java.util.Optional;

/// # 常规支付支持服务
///
@Slf4j
@Service
@RequiredArgsConstructor
public class NormalPayAssistService {
    private final UnsettledBusinessGuard unsettledBusinessGuard;
    private final PayOrderGuard payOrderGuard;

    private final NormalPayOrderManager payNormalOrderManager;
    private final PayTradeManager payTradeManager;
    private final ArtemisTemplateService artemisTemplateService;
    private final MchStoreInfoService mchStoreInfoService;
    private final PaymentContext paymentContext;
    private final AllocCapabilityService allocCapabilityService;
    private final AllocAutoRuleService allocAutoRuleService;

    /// 创建支付订单（容器 + 资金交易），填充到 context
    /// 调用方需保证 appId 和 product 已解析完毕
    /// orderNo 与 tradeNo 独立生成; 普通通道实际上送串 relationOrderNo 默认=orderNo
    ///
    /// @param entry 支付入口内部输入(交易来源/码牌编码), 由服务端入口构造
    @Transactional(rollbackFor = Exception.class)
    public void createOrder(NormalPayParam payParam, PayEntryInput entry, PayStrategyContext context) {
        OffsetDateTime expiredTime = this.getExpiredTime(payParam.getExpiredTime());
        // 门店号: 显式优先, 空则回落商户默认门店; 有值则校验存在/归属/启用
        String storeNo = Objects.nonNull(payParam.getTerminal()) ? payParam.getTerminal().getStoreNo() : null;
        storeNo = mchStoreInfoService.resolveStoreNo(paymentContext.getMchNo(), storeNo);
        mchStoreInfoService.validateStoreForPay(storeNo, paymentContext.getMchNo());
        // 双号独立生成
        String orderNo = TradeNoGenerateUtil.order();
        String tradeNo = TradeNoGenerateUtil.pay();
        String source = resolveSource(entry);
        // 自动分账打标: 未显式声明分账且命中"应用+通道商户"启用规则时视为分账订单
        this.tagAutoAllocIfNeeded(payParam);

        NormalPayOrder normalOrder = buildNormalOrder(payParam, entry, orderNo, expiredTime, source, storeNo);
        normalOrder.setRequestChannelAppId(StrUtil.blankToDefault(context.getRequestChannelAppId(), ""));
        normalOrder.setSpAppId(context.getSpAppId());
        normalOrder.setSubAppId(context.getSubAppId());
        payOrderGuard.checkBusinessNumber(paymentContext.getMchNo(), normalOrder.getBizOrderNo(), false);
        unsettledBusinessGuard.lockForCreation(paymentContext.getMchNo(), normalOrder.getAppId(), normalOrder.getChannelMchNo());
        payNormalOrderManager.save(normalOrder);

        PayTrade trade = buildPayTrade(payParam, normalOrder, tradeNo, orderNo, source);
        // 分账订单: 按产品能力初始化分账状态(支持→none 可发起; 不支持→unsupported 降级普通收款; 普通订单保持 null)
        if (Boolean.TRUE.equals(normalOrder.getAllocation())) {
            if (allocCapabilityService.supports(normalOrder.getChannel())) {
                trade.setAllocStatus(TradeAllocStatusEnum.NONE.getCode());
            } else {
                trade.setAllocStatus(TradeAllocStatusEnum.UNSUPPORTED.getCode());
                // 降级: 容器已保存意图 true, 仅出站参数降级, 通道调用发生在 createOrder 之后
                payParam.setAllocation(false);
            }
        }
        payTradeManager.save(trade);

        context.setTrade(trade);
        context.setNormalOrder(normalOrder);
        // 注册超时关单延时消息(按订单过期时间定时投递)
        this.registerTimeoutClose(trade.getTradeNo(), normalOrder.getBizOrderNo(), expiredTime);
    }

    /// 自动分账打标: 未声明分账(null)时, 命中"应用 + 通道商户"的启用自动分账规则即视为分账订单
    ///
    /// 三态语义:
    /// - `null`(未声明): 命中启用规则时回填 `allocation=true`
    /// - `false`(显式退出): 尊重调用方显式声明, 不被自动分账规则覆盖
    /// - `true`(显式开启): 已明确开启分账, 无需重复判定
    ///
    /// 仅回填 [NormalPayParam] 的 `allocation` 分账意图, 后续按产品能力初始化分账状态(none/unsupported)
    /// 与出站参数降级均由既有逻辑处理; 金额、风控、路由等其它流程不受影响。
    /// 规则查询属增强能力, 任何异常一律吞掉并按普通订单继续, 不阻断支付。
    private void tagAutoAllocIfNeeded(NormalPayParam payParam) {
        if (Objects.nonNull(payParam.getAllocation())) {
            return;
        }
        String appId = payParam.getAppId();
        String channelMchNo = payParam.getChannelMchNo();
        if (StrUtil.isBlank(appId) || StrUtil.isBlank(channelMchNo)) {
            return;
        }
        try {
            if (allocAutoRuleService.existsEnabled(appId, channelMchNo)) {
                payParam.setAllocation(true);
            }
        } catch (Exception e) {
            log.warn("自动分账规则判定失败, 按非分账订单处理, appId={}, channelMchNo={}", appId, channelMchNo, e);
        }
    }

    /// 来源: 容器权威; 服务端入口(易支付/码牌等)经 [PayEntryInput] 显式传入, 缺省商户 API
    private String resolveSource(PayEntryInput entry) {
        if (Objects.isNull(entry) || StrUtil.isBlank(entry.source())) {
            return TradeSourceEnum.MCH_API.getCode();
        }
        return entry.source();
    }

    /// 组装普通支付业务容器（未落库）
    private NormalPayOrder buildNormalOrder(NormalPayParam payParam, PayEntryInput entry, String orderNo,
                                            OffsetDateTime expiredTime, String source, String storeNo) {
        // 从产品编码派生通道编码
        var productEnum = ProductEnum.findByCode(payParam.getProduct());
        String channel = productEnum.getChannel();
        // 终端信息
        String terminalNo = Objects.nonNull(payParam.getTerminal()) ? payParam.getTerminal().getTerminalNo() : null;

        NormalPayOrder normalOrder = new NormalPayOrder();
        // --- 业务身份 ---
        normalOrder.setOrderNo(orderNo);
        // 普通通道默认上送 orderNo, 特殊通道下单后再覆盖 relation
        normalOrder.setRelationOrderNo(orderNo);
        normalOrder.setBizOrderNo(payParam.getBizOrderNo());
        normalOrder.setTitle(payParam.getTitle());
        normalOrder.setDescription(payParam.getDescription());
        normalOrder.setSource(source);
        // --- 状态与金额 ---
        normalOrder.setStatus(NormalPayOrderStatusEnum.WAIT_PAY.getCode());
        normalOrder.setExpiredTime(expiredTime);
        normalOrder.setAmount(payParam.getAmount());
        // 币种: 显式透传优先, 缺省 cny(向后兼容国内通道)
        normalOrder.setCurrency(StrUtil.isNotBlank(payParam.getCurrency())
                ? CurrencyEnum.findByCode(payParam.getCurrency()).getCode()
                : CurrencyEnum.CNY.getCode());
        // --- 支付路由 ---
        normalOrder.setChannel(channel);
        normalOrder.setMethod(payParam.getMethod());
        // 支付渠道: 由 method 派生, 渠道分布报表/详情展示用
        normalOrder.setProvider(PayTradeProviderUtil.resolveProviderByMethod(payParam.getMethod()));
        normalOrder.setLimitPay(Objects.nonNull(payParam.getLimitPay())
                ? String.join(",", payParam.getLimitPay()) : null);
        normalOrder.setOpenid(payParam.getOpenId());
        normalOrder.setAuthCode(payParam.getAuthCode());
        normalOrder.setProduct(payParam.getProduct());
        // 通道路由参数(同步时用于解析通道应用凭证)
        normalOrder.setChannelMchNo(payParam.getChannelMchNo());
        normalOrder.setCapability(payParam.getCapability());
        // 通道应用 AppId: doBeforePay 已将解析后的实际值回填到 payParam
        normalOrder.setChannelAppId(payParam.getChannelAppId());
        // --- 终端 / 门店 / 客户端 ---
        normalOrder.setTerminalNo(terminalNo);
        // 通道侧终端号: 终端解析服务在路由落定后回填到 payParam, 建单时同步落库(未解析到为空)
        normalOrder.setOutTerminalNo(Objects.nonNull(payParam.getTerminal())
                ? payParam.getTerminal().getResolvedOutTerminalNo() : null);
        // 门店号: 线下经营归属权威落容器
        normalOrder.setStoreNo(storeNo);
        // 码牌编码: 码牌入口写入, 来源审计/详情展示用
        normalOrder.setQrCode(Objects.isNull(entry) ? null : entry.qrCode());
        // 客户端IP(支付入口已兜底, 作为单一事实源供退款/关单等后续流程取用)
        normalOrder.setClientIp(payParam.getClientIp());
        // --- 回调与扩展 ---
        normalOrder.setNotifyUrl(payParam.getNotifyUrl());
        normalOrder.setReturnUrl(payParam.getReturnUrl());
        normalOrder.setAttach(payParam.getAttach());
        normalOrder.setExtraParam(payParam.getExtraParam());
        normalOrder.setGoodsDetail(payParam.getGoodsDetail());
        normalOrder.setAppId(payParam.getAppId());
        // 是否分账订单(透传通道冻结资金标识, 分账发起前置校验依据)
        normalOrder.setAllocation(payParam.getAllocation());
        return normalOrder;
    }

    /// 组装资金交易（未落库）; relationOrderNo 默认=orderNo, 特殊通道支付返回后可覆盖
    /// channel / channelMchNo / storeNo / provider 冗余自容器，资金列表与通道/渠道报表免 JOIN
    private PayTrade buildPayTrade(NormalPayParam payParam, NormalPayOrder normalOrder,
                                   String tradeNo, String orderNo, String source) {
        return PayTradeInitUtil.initProcessing(
                payParam.getAppId(),
                tradeNo,
                PayTradeTypeEnum.NORMAL.getCode(),
                normalOrder.getId(),
                payParam.getAmount(),
                normalOrder.getCurrency(),
                orderNo,
                source,
                normalOrder.getChannelMchNo(),
                normalOrder.getStoreNo(),
                normalOrder.getTitle(),
                normalOrder.getProvider(),
                normalOrder.getChannel());
    }

    /// 注册超时关单延时消息
    /// 按订单过期时间定时投递到 [PayArtemisConstants#NORMAL_TIMEOUT_QUEUE]。
    /// 发送失败不阻断下单流程, 由兜底定时任务 [NormalPayTimeoutJob] 补救。
    private void registerTimeoutClose(String tradeNo, String bizOrderNo, OffsetDateTime expiredTime) {
        NormalPayTimeoutMessage message = new NormalPayTimeoutMessage()
                .setTradeNo(tradeNo)
                .setBizOrderNo(bizOrderNo);
        String json = JacksonUtil.toJson(message);
        try {
            artemisTemplateService.sendDelayAt(PayArtemisConstants.NORMAL_TIMEOUT_QUEUE, json, expiredTime);
        } catch (Exception e) {
            // broker 不可用等情况, 不阻断下单, 由定时任务兜底
            log.warn("注册超时关单延时消息失败, 由定时任务兜底, tradeNo={}", tradeNo, e);
        }
    }

    /// 记录通道错误信息到容器(不改状态/不通知), 用于通道结果未知等需后续同步纠正的场景
    ///
    /// 仅传原始文案, 无结构化 key/args。
    public void recordPayError(PayStrategyContext context, String errMsg) {
        this.recordPayError(context, new BizErrorMessageUtil.BizErrorDetail(errMsg, null, null));
    }

    /// 记录通道错误信息到容器(结构化错误明细)
    ///
    /// 与 [NormalPayService] 的 FAIL 路径不同: 本方法保持资金态 PROCESSING, 仅把错误摘要写入容器
    /// 供商户查询/排查, 订单由定时同步任务查通道真实状态后纠正;
    /// error_key/error_args 供查询时按请求语言重译。
    public void recordPayError(PayStrategyContext context, BizErrorMessageUtil.BizErrorDetail detail) {
        if (Objects.isNull(context.getNormalOrder())) {
            return;
        }
        NormalPayOrder order = context.getNormalOrder();
        order.setErrorMsg(StrUtil.maxLength(detail.message(), 500));
        order.setErrorKey(detail.errorKey());
        order.setErrorArgs(detail.errorArgsJson());
        payNormalOrderManager.updateById(order);
    }

    /// 查询已有订单并校验，结果填充到 context
    /// 订单不存在则 context 保持不变（调用方据此判断是否新建）
    public void findAndCheckOrder(String bizOrderNo, PayStrategyContext context) {
        Optional<NormalPayOrder> normalOrderOpt = payNormalOrderManager.findByBizOrderNoAndMch(
                bizOrderNo, context.getPayParam().getMchNo());
        if (normalOrderOpt.isEmpty()) {
            return;
        }
        NormalPayOrder normalOrder = normalOrderOpt.get();
        PayTrade trade = payTradeManager.findByContainerId(normalOrder.getId(), PayTradeTypeEnum.NORMAL.getCode()).orElse(null);
        if (Objects.isNull(trade)) {
            return;
        }
        this.checkOrder(normalOrder, trade);
        // 幂等重入参数校验: 同号重入必须与首次下单的金额与支付路由一致
        this.checkIdempotentConsistency(normalOrder, context.getPayParam());
        // 两次读之间若出现并发建单，不允许用已解析的不同应用签名继续付款。
        if (!Objects.equals(context.getRequestChannelAppId(), normalOrder.getRequestChannelAppId())
                || !context.matchesResolvedApps(normalOrder.getChannelAppId(),
                            normalOrder.getSpAppId(), normalOrder.getSubAppId())) {
            // 同一商户订单号不能更换通道应用
            throw new BizInfoException(PayErrorCode.TRADE_STATUS_ERROR, "pay.error.gateway.channelAppMismatch");
        }
        context.setTrade(trade);
        context.setNormalOrder(normalOrder);
    }

    /// 幂等重入参数一致性校验: 金额/支付方式/应用/通道商户/支付能力须与首次下单一致
    ///
    /// 不一致说明商户订单号被复用为另一笔请求: 原单已拉起支付时, 商户会静默拿到上一笔的支付参数;
    /// 原单未拉起支付时, 会以旧 trade 配新路由再打一次通道, 资金记录与请求对不上。
    /// 故一律拒绝, 由商户核对参数或改用新的商户订单号重新发起。
    ///
    /// 只比对双方都非空的字段: 按应用自动路由、未显式传 method/channelMchNo/capability 的合法重试仍可放行。
    private void checkIdempotentConsistency(NormalPayOrder normalOrder, NormalPayParam payParam) {
        if (Objects.isNull(payParam)) {
            return;
        }
        // 金额校验: 防止小额请求复用原单的已拉起支付参数
        if (Objects.nonNull(payParam.getAmount()) && Objects.nonNull(normalOrder.getAmount())
                && !Objects.equals(payParam.getAmount(), normalOrder.getAmount())) {
            // 支付: 订单金额与本次请求不一致
            throw new BizInfoException(PayErrorCode.TRADE_STATUS_ERROR, "pay.error.cashier.bizOrderAmountMismatch");
        }
        // 支付方式校验: 同号换支付方式(如微信改支付宝)不复用原单
        if (this.isConflict(payParam.getMethod(), normalOrder.getMethod())) {
            // 支付: 商户订单号已存在且支付方式不一致
            throw new BizInfoException(PayErrorCode.TRADE_STATUS_ERROR, "pay.error.cashier.bizOrderMethodMismatch");
        }
        // 应用校验: 应用决定路由策略/出站通知/开票配置, 视为订单身份的一部分
        if (this.isConflict(payParam.getAppId(), normalOrder.getAppId())) {
            // 支付: 商户订单号已存在且所属应用不一致
            throw new BizInfoException(PayErrorCode.TRADE_STATUS_ERROR, "pay.error.cashier.bizOrderAppIdMismatch");
        }
        // 通道商户校验: 资金实际落在哪个通道商户不可中途变更
        if (this.isConflict(payParam.getChannelMchNo(), normalOrder.getChannelMchNo())) {
            // 支付: 商户订单号已存在且通道商户不一致
            throw new BizInfoException(PayErrorCode.TRADE_STATUS_ERROR, "pay.error.cashier.bizOrderChannelMchMismatch");
        }
        // 支付能力校验: 能力决定通道凭证与支付形态(主扫/被扫/JSAPI 等)
        if (this.isConflict(payParam.getCapability(), normalOrder.getCapability())) {
            // 支付: 商户订单号已存在且支付能力不一致
            throw new BizInfoException(PayErrorCode.TRADE_STATUS_ERROR, "pay.error.cashier.bizOrderCapabilityMismatch");
        }
    }

    /// 请求值与原单值是否冲突(双方都非空且不相等); 任一侧为空表示本次请求未指定该维度, 不参与比对
    private boolean isConflict(String requestValue, String orderValue) {
        return StrUtil.isNotBlank(requestValue) && StrUtil.isNotBlank(orderValue)
                && !Objects.equals(requestValue, orderValue);
    }

    /// 检查订单状态
    ///
    /// 幂等冲突按语义抛 [PayErrorCode] 交易域错误码: 已支付/已超时→交易状态错误; 已关闭/过期/失败→交易已关闭。
    public void checkOrder(NormalPayOrder normalOrder, PayTrade trade) {
        // 容器状态检查
        String bizStatus = normalOrder.getStatus();
        if (Objects.equals(bizStatus, NormalPayOrderStatusEnum.PAID.getCode())) {
            // 支付: 已经支付成功, 请勿重新支付
            throw new BizInfoException(PayErrorCode.TRADE_STATUS_ERROR, "pay.error.pay.alreadySuccess");
        }
        if (Objects.equals(bizStatus, NormalPayOrderStatusEnum.CLOSED.getCode())
                || Objects.equals(bizStatus, NormalPayOrderStatusEnum.EXPIRED.getCode())
                || Objects.equals(bizStatus, NormalPayOrderStatusEnum.FAILED.getCode())) {
            // 支付: 该订单支付失败或已经被关闭
            throw new BizInfoException(PayErrorCode.TRADE_CLOSED, "pay.error.pay.failedOrClosed");
        }
        // 资金状态检查
        String fundStatus = trade.getStatus();
        if (Objects.equals(fundStatus, PayFundStatusEnum.SUCCESS.getCode())) {
            // 支付: 已经支付成功, 请勿重新支付
            throw new BizInfoException(PayErrorCode.TRADE_STATUS_ERROR, "pay.error.pay.alreadySuccess");
        }
        if (Objects.equals(fundStatus, PayFundStatusEnum.CLOSE.getCode())
                || Objects.equals(fundStatus, PayFundStatusEnum.FAIL.getCode())
                || Objects.equals(fundStatus, PayFundStatusEnum.CANCEL.getCode())) {
            // 支付: 该订单支付失败或已经被关闭
            throw new BizInfoException(PayErrorCode.TRADE_CLOSED, "pay.error.pay.failedOrClosed");
        }
        // 超时检查
        if (Objects.nonNull(normalOrder.getExpiredTime())
                && DateTimeUtil.ge(OffsetDateTime.now(ZoneOffset.UTC), normalOrder.getExpiredTime())) {
            // 支付: 支付已超时, 请重新确认支付状态
            throw new BizInfoException(PayErrorCode.TRADE_STATUS_ERROR, "pay.error.pay.timeoutRetry");
        }
    }

    /// 根据 PayTrade + 容器构建支付结果（orderNo/payBody 取自容器）
    public NormalPayResult buildResult(PayTrade trade) {
        NormalPayOrder order = null;
        if (Objects.nonNull(trade.getContainerId())) {
            order = payNormalOrderManager.findById(trade.getContainerId()).orElse(null);
        }
        return buildResult(trade, order);
    }

    /// 根据资金凭证与业务容器构建支付结果
    /// 内部流程需要容器 ID 时改用 [NormalPayService#payInternal] 返回的 [cn.daxpay.open.payment.trade.runtime.bo.NormalPayExecutionResult]
    public NormalPayResult buildResult(PayTrade trade, NormalPayOrder order) {
        NormalPayResult result = new NormalPayResult();
        result.setBizOrderNo(Objects.nonNull(order) ? order.getBizOrderNo() : null);
        // 业务单号与资金交易号分离暴露
        result.setOrderNo(Objects.nonNull(order) ? order.getOrderNo() : null);
        result.setTradeNo(trade.getTradeNo());
        // 对外状态统一为 PayStatusEnum, 资金态原始码另置 fundStatus
        result.setStatus(UnipayPayStatusMapper.resolve(
                trade.getStatus(), PayTradeTypeEnum.NORMAL.getCode(),
                Objects.nonNull(order) ? order.getStatus() : null));
        result.setFundStatus(trade.getStatus());
        if (Objects.nonNull(order)) {
            result.setPayBody(order.getPayBody());
            result.setPayBodyType(order.getPayBodyType());
        }
        return result;
    }

    /// 获取支付超时时间
    public OffsetDateTime getExpiredTime(OffsetDateTime expiredTime) {
        if (Objects.nonNull(expiredTime)) {
            return expiredTime;
        }
        return PayUtil.getPaymentExpiredTime(30);
    }

    /// 校验超时时间
    public void validationExpiredTime(OffsetDateTime expiredTime) {
        if (Objects.nonNull(expiredTime)
                && DateTimeUtil.lt(expiredTime, OffsetDateTime.now(ZoneOffset.UTC))) {
            // 支付: 支付超时时间设置有误, 请检查
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.pay.expiredTimeError");
        }
    }
}
