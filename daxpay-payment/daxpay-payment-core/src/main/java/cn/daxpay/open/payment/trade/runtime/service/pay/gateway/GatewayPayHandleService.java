package cn.daxpay.open.payment.trade.runtime.service.pay.gateway;

import cn.daxpay.open.payment.merchant.service.channel.UnsettledBusinessGuard;

import cn.daxpay.open.payment.trade.enums.GatewayOrderStatusEnum;
import cn.daxpay.open.payment.trade.enums.PayFundStatusEnum;
import cn.daxpay.open.payment.trade.enums.PayTradeTypeEnum;
import cn.daxpay.open.payment.common.context.MerchantContextLoader;
import cn.daxpay.open.payment.common.lock.TradeLockKeys;
import cn.daxpay.open.payment.trade.runtime.service.pay.common.PayOrderGuard;
import cn.daxpay.open.payment.trade.runtime.service.pay.normal.NormalShortSync;
import cn.daxpay.open.payment.device.terminal.service.TerminalResolveService;
import cn.daxpay.open.payment.route.service.model.RouteSnapshot;
import cn.daxpay.open.payment.route.service.runtime.PayRouteService;
import cn.daxpay.open.payment.trade.runtime.service.pay.gateway.support.GatewayRoutePinStore;
import cn.daxpay.open.payment.trade.alloc.auto.service.AllocAutoRuleService;
import cn.daxpay.open.payment.trade.alloc.enums.TradeAllocStatusEnum;
import cn.daxpay.open.payment.trade.alloc.runtime.service.AllocCapabilityService;
import cn.daxpay.open.payment.strategy.PaymentStrategyFactory;
import cn.daxpay.open.payment.strategy.pay.AbsNormalPayStrategy;
import cn.daxpay.open.payment.strategy.pay.PayStrategyContext;
import cn.daxpay.open.payment.trade.runtime.bo.PayTradeResultBo;
import cn.daxpay.open.payment.trade.runtime.service.pay.common.PayRiskAssistService;
import cn.daxpay.open.payment.trade.runtime.service.pay.common.PayUniHandleService;
import cn.daxpay.open.payment.trade.order.dao.GatewayPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.entity.GatewayPayOrder;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam;
import cn.daxpay.open.payment.unipay.param.trade.pay.TerminalInfo;
import cn.daxpay.open.payment.unipay.result.trade.pay.NormalPayResult;
import cn.daxpay.open.platform.common.i18n.util.BizErrorMessageUtil;
import cn.daxpay.open.platform.common.redis.lock.LockExecutor;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.ChannelResultUnknownException;
import cn.daxpay.open.platform.core.util.TradeNoGenerateUtil;
import cn.daxpay.open.payment.trade.util.PayTradeInitUtil;
import cn.daxpay.open.payment.trade.util.PayTradeProviderUtil;
import cn.daxpay.open.payment.trade.util.UnipayPayStatusMapper;
import cn.hutool.core.util.StrUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

/// # 网关支付统一内核
///
/// 在 product/method 已解析后: 懒创建 Trade → 调通道策略 → 回写容器。
@Slf4j
@Service
@AllArgsConstructor
public class GatewayPayHandleService {
    private final UnsettledBusinessGuard unsettledBusinessGuard;

    private final GatewayPayOrderManager gatewayPayOrderManager;
    private final PayTradeManager payTradeManager;
    private final PayRouteService payRouteService;
    private final TerminalResolveService terminalResolveService;
    private final MerchantContextLoader merchantContextLoader;
    private final PayUniHandleService payUniHandleService;
    private final GatewayPayAssistService gatewayPayAssistService;
    private final LockExecutor lockExecutor;
    private final PayOrderGuard payOrderGuard;
    private final NormalShortSync shortSync;
    private final PayRiskAssistService payRiskAssistService;
    private final AllocCapabilityService allocCapabilityService;
    private final AllocAutoRuleService allocAutoRuleService;
    /// 路由钉住存储(授权阶段选定的通道商户/能力, 首次下单沿用)
    private final GatewayRoutePinStore gatewayRoutePinStore;

    /// 自注入，保证 [GatewayPayHandleService#createTrade] / [GatewayPayHandleService#paySuccess] 走 Spring 事务代理
    @Lazy
    private final GatewayPayHandleService self;

    /// 发起网关支付
    ///
    /// @param channelMchNo 通道商户号(DIRECT 模式传入跳过路由, 为空走路由解析)
    /// @param capability   支付能力(DIRECT 模式必填)
    public NormalPayResult handle(GatewayPayOrder order, String product, String method,
                                  String channelMchNo, String capability,
                                  String openId, String clientEnv, String device, String clientIp) {
        return handle(order, product, method, channelMchNo, capability, openId, clientEnv, device, clientIp, null);
    }

    /// 收银台以支付项 ID 读取授权时选定的通道和应用，聚合支付仍按支付方式匹配。
    public NormalPayResult handle(GatewayPayOrder order, String product, String method,
                                  String channelMchNo, String capability, String openId,
                                  String clientEnv, String device, String clientIp, String itemPinField) {
        // 锁租期 60s 覆盖通道 HTTP 超时(40s), 等待 3s 让并发同号请求排队而非立即失败
        return lockExecutor.execute(
                TradeLockKeys.gatewayPay(order.getOrderNo()),
                TradeLockKeys.LONG_EXPIRE, TradeLockKeys.LONG_WAIT,
                () -> {
                    // 重新加载最新状态
                    GatewayPayOrder current = gatewayPayOrderManager.findById(order.getId())
                            // 支付: 支付订单不存在
                            .orElseThrow(() -> new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                                    "pay.error.payOrderNotExist"));
                    gatewayPayAssistService.checkPayable(current);
                    merchantContextLoader.initMch(current.getMchNo());

                    // 已有 Trade: 幂等 / 锁定规则
                    PayTrade existing = payTradeManager.findByContainerId(current.getId(), PayTradeTypeEnum.GATEWAY.getCode())
                            .orElse(null);
                    if (Objects.nonNull(existing)) {
                        if (Objects.equals(existing.getStatus(), PayFundStatusEnum.SUCCESS.getCode())) {
                            // 支付: 已经支付成功请勿重新支付
                            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.pay.alreadySuccess");
                        }
                        if (Objects.equals(existing.getStatus(), PayFundStatusEnum.PROCESSING.getCode())
                                || Objects.equals(existing.getStatus(), PayFundStatusEnum.INIT.getCode())) {
                            // 通道/方式不一致则拒绝换端(product/method 在容器上)
                            // 聚合支付 product 传 null(由路由解析填充) 是合法设计, 用容器已持久化值补位避免误判切换支付方式
                            String effectiveProduct = StrUtil.blankToDefault(product, current.getProduct());
                            // 收银台 DIRECT 模式 item.method 可能为空(由路由反推), 容器上的 method 是首次支付时路由反推后的值;
                            // 这里先反推对齐, 避免与容器已持久化值口径不一致而误判切换支付方式
                            String effectiveMethod = method;
                            if (StrUtil.isBlank(effectiveMethod) && StrUtil.isNotBlank(channelMchNo)) {
                                effectiveMethod = payRouteService.inferMethodForCapability(channelMchNo, capability);
                            }
                            if (!Objects.equals(current.getProduct(), effectiveProduct)
                                    || !Objects.equals(current.getMethod(), effectiveMethod)
                                    || (StrUtil.isNotBlank(channelMchNo) && !Objects.equals(channelMchNo, current.getChannelMchNo()))
                                    || (StrUtil.isNotBlank(capability) && !Objects.equals(capability, current.getCapability()))) {
                                // 网关: 订单已锁定支付方式请勿切换
                                throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                                        "pay.error.gateway.channelLocked");
                            }
                            PayOrderGuard.checkBuyer(current.getMethod(), current.getPayBodyType(), current.getOpenid(), openId);
                            // payBody 仅在容器, 已拉起则幂等返回
                            if (StrUtil.isNotBlank(current.getPayBody())) {
                                return this.buildResult(current, existing);
                            }
                            if (PayFundStatusEnum.PROCESSING.getCode().equals(existing.getStatus())) {
                                throw new ChannelResultUnknownException("pay.error.channelResultUnknown");
                            }
                        } else {
                            // fail/close 等终态: 首期不允许换方式重试
                            // 支付: 该订单支付失败或已经被关闭
                            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.pay.failedOrClosed");
                        }
                    }

                    // 组装路由用参数
                    NormalPayParam payParam = this.buildPayParam(current, product, method, channelMchNo, capability, openId, clientIp);
                    RouteSnapshot authPin = null;
                    if (Objects.nonNull(existing)) {
                        // 已有交易未拉起支付: 沿用交易已落定的通道商户(资金落点不可中途变更), 不按策略重新选路;
                        // DIRECT 入参与交易不一致时同样以交易为准
                        payRouteService.resolve(payParam,
                                new RouteSnapshot(existing.getChannelMchNo(), current.getCapability()));
                    } else {
                        // 首次交易: 复用授权阶段钉住的快照, 未命中才真实选路并钉住结果
                        authPin = this.resolveFirstRoute(current, payParam, itemPinField);
                    }
                    // 终端校验与门店默认终端回落(网关独立链路不经 NormalPayService, 与其 resolveTerminalIfNeeded 同口径)
                    this.resolveTerminalIfNeeded(payParam);
                    // 分账能力降级: 意图在容器, 出站与交易状态以产品能力为准(不支持时降级普通收款, 不阻断支付)
                    this.applyAllocCapability(current, payParam, Objects.isNull(existing));
                    var payStrategy = PaymentStrategyFactory.createByProduct(payParam.getProduct(), AbsNormalPayStrategy.class);
                    var context = new PayStrategyContext().setPayParam(payParam);
                    prepareGatewayApps(context, current, existing != null, authPin);
                    // 通道预处理先回填 channelAppId, 再做风控, 保证微信 openId 名单可精确匹配
                    payStrategy.doBeforePay(context);
                    if (existing != null
                            && !context.matchesResolvedApps(current.getChannelAppId(), current.getSpAppId(), current.getSubAppId())) {
                        // 续付不能改变实际调用应用或服务商与子商户的身份
                        throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                                "pay.error.gateway.channelAppMismatch");
                    }
                    payRiskAssistService.checkBeforePay(payParam, "gateway");

                    // 建 Trade(若无) + 回填容器
                    boolean created = existing == null;
                    if (created) {
                        current.setSpAppId(context.getSpAppId());
                        current.setSubAppId(context.getSubAppId());
                        existing = self.createTrade(current, payParam, clientEnv, device);
                    }
                    return payOrderGuard.submit(existing, created,
                            trade -> executePayment(current, context, trade, payStrategy));
                },
                () -> {
                    // 支付: 支付处理中请勿重复操作
                    return new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.pay.processing");
                }
        );
    }

    /// 首次选路: 未显式指定通道商户时复用授权阶段钉住的快照, 未命中才真实选路并钉住结果
    ///
    /// - 请求已显式指定通道商户(收银台 DIRECT): 支付项自身即权威来源, 走直接指定, 不以钉住值覆盖路由，仅微信服务商读取授权应用
    ///   (不同支付项可能由同一能力反推出同一支付方式, 按方式钉住会串单)
    /// - 跟随路由: 钉住字段为支付方式(DIRECT 且方式为空时由能力反推), 与授权入口的写入字段一致
    RouteSnapshot resolveFirstRoute(GatewayPayOrder order, NormalPayParam payParam, String itemPinField) {
        if (StrUtil.isNotBlank(payParam.getChannelMchNo())) {
            payRouteService.resolve(payParam);
            // 直接指定不采用缓存选路，只在微信服务商的商户、能力都匹配时复用授权应用。
            if (!ProductEnum.WECHAT_ISV.getCode().equals(payParam.getProduct())) {
                return null;
            }
            String appField = StrUtil.isNotBlank(itemPinField) ? itemPinField : this.resolvePinField(payParam);
            return StrUtil.isBlank(appField) ? null : gatewayRoutePinStore.get(order.getOrderNo(), appField).orElse(null);
        }
        String pinField = StrUtil.isNotBlank(itemPinField) ? itemPinField : this.resolvePinField(payParam);
        RouteSnapshot pinned = pinField == null
                ? null
                : gatewayRoutePinStore.get(order.getOrderNo(), pinField).orElse(null);
        if (pinned != null) {
            payRouteService.resolve(payParam, pinned);
            return pinned;
        }
        payRouteService.resolve(payParam);
        // 首次选路成功后钉住, 后续重试沿用同一通道商户; 随订单过期自动失效
        if (pinField != null) {
            gatewayRoutePinStore.put(order.getOrderNo(), pinField,
                    new RouteSnapshot(payParam.getChannelMchNo(), payParam.getCapability()),
                    GatewayRoutePinStore.resolveTtl(order.getExpiredTime()));
        }
        return null;
    }

    /// 钉住字段: 支付方式优先, DIRECT 且支付方式为空时由(通道商户, 能力)反推
    ///
    /// 能力编码与支付方式同码(如 wechat_jsapi), 反推失败时按能力兜底, 保证同链路读写字段一致。
    private String resolvePinField(NormalPayParam payParam) {
        if (StrUtil.isNotBlank(payParam.getMethod())) {
            return payParam.getMethod();
        }
        if (StrUtil.isNotBlank(payParam.getChannelMchNo())) {
            String inferred = payRouteService.inferMethodForCapability(
                    payParam.getChannelMchNo(), payParam.getCapability());
            if (StrUtil.isNotBlank(inferred)) {
                return inferred;
            }
        }
        return StrUtil.isBlank(payParam.getCapability()) ? null : payParam.getCapability();
    }

    /// 创建资金凭证并更新容器为 paying
    @Transactional(rollbackFor = Exception.class)
    public PayTrade createTrade(GatewayPayOrder order, NormalPayParam payParam, String clientEnv, String device) {
        var productEnum = ProductEnum.findByCode(payParam.getProduct());
        String channel = productEnum.getChannel();

        // 默认上送网关业务单号; 特殊通道返回后可覆盖
        // channelMchNo 取自路由后的 payParam; storeNo 冗余自预下单容器; provider 由 method 派生; channel 由 product 派生
        String provider = PayTradeProviderUtil.resolveProviderByMethod(payParam.getMethod());
        PayTrade trade = PayTradeInitUtil.initProcessing(
                order.getAppId(),
                TradeNoGenerateUtil.pay(),
                PayTradeTypeEnum.GATEWAY.getCode(),
                order.getId(),
                order.getAmount(),
                order.getCurrency(),
                order.getOrderNo(),
                order.getSource(),
                payParam.getChannelMchNo(),
                order.getStoreNo(),
                order.getTitle(),
                provider,
                channel);
        // 分账订单: 按产品能力初始化分账状态(支持→none 可发起; 不支持→unsupported 降级; 普通订单保持 null)
        // 出站参数已由 handle 的分账能力判定同步降级, 此处按降级后的 payParam 区分
        if (Boolean.TRUE.equals(order.getAllocation())) {
            trade.setAllocStatus(Boolean.TRUE.equals(payParam.getAllocation())
                    ? TradeAllocStatusEnum.NONE.getCode()
                    : TradeAllocStatusEnum.UNSUPPORTED.getCode());
        }
        unsettledBusinessGuard.lockForCreation(order.getMchNo(), order.getAppId(), payParam.getChannelMchNo());
        payTradeManager.save(trade);

        // doBeforePay 后 payParam.channelAppId 为实际解析值，仅首次交易落库。
        order.setChannelAppId(payParam.getChannelAppId());
        this.fillRouteOnOrder(order, payParam, clientEnv, device);
        order.setStatus(GatewayOrderStatusEnum.PAYING.getCode());
        order.setChannel(channel);
        order.setMethod(payParam.getMethod());
        // 支付渠道: 与 trade 同步, 渠道分布报表免 JOIN
        order.setProvider(provider);
        order.setLimitPay(Objects.nonNull(payParam.getLimitPay())
                ? String.join(",", payParam.getLimitPay()) : null);
        order.setOpenid(payParam.getOpenId());
        order.setProduct(payParam.getProduct());
        // 与 Normal 对齐: 容器冗余 relationOrderNo, 供 PayTradeContainerFields / 管理展示
        order.setRelationOrderNo(order.getOrderNo());
        this.savePayingOrder(order);
        return trade;
    }

    /// 首付容器版本冲突须回滚同事务创建的资金凭证，续付冲突同样禁止调用通道。
    private void savePayingOrder(GatewayPayOrder order) {
        if (gatewayPayOrderManager.updateById(order) != 1) {
            // 最新状态可能是已支付、超时或关闭，按现有网关规则返回具体错误。
            GatewayPayOrder latest = gatewayPayOrderManager.findById(order.getId())
                    .orElseThrow(() -> new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.payOrderNotExist"));
            gatewayPayAssistService.checkPayable(latest);
            // 支付: 订单状态已变更，请勿重复操作
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.pay.processing");
        }
    }

    private NormalPayResult executePayment(GatewayPayOrder order, PayStrategyContext context,
                                           PayTrade trade, AbsNormalPayStrategy strategy) {
        context.setTrade(trade);
        PayTradeResultBo result;
        try {
            result = strategy.doPay(context);
        } catch (ChannelResultUnknownException e) {
            // 保持 PROCESSING/PAYING，通道可能已扣款，由查单确认后处理。
            log.warn("网关支付通道结果未知, 保持处理中交由同步纠正: orderNo={}, tradeNo={}",
                    order.getOrderNo(), trade.getTradeNo(), e);
            shortSync.schedule(trade.getTradeNo());
            this.recordPayError(order, BizErrorMessageUtil.resolveDetail(e));
            throw e;
        } catch (RuntimeException e) {
            log.error("网关支付出现异常", e);
            // 失败文案按固定中文解析并结构化留存 key/args，查询时按请求语言重译。
            payUniHandleService.payFail(trade, BizErrorMessageUtil.resolveDetail(e));
            throw e;
        }
        // 事后风控在 payAfterHandel(SUCCESS) 内统一补录。
        NormalPayResult response = self.paySuccess(order, trade, result);
        if (result.isComplete() && PayFundStatusEnum.PROCESSING.getCode().equals(response.getFundStatus())) {
            shortSync.schedule(trade.getTradeNo());
        }
        return response;
    }

    @Transactional(rollbackFor = Exception.class)
    public NormalPayResult paySuccess(GatewayPayOrder order, PayTrade trade, PayTradeResultBo result) {
        // 回执与 payBody 写容器, 由 payAfterHandel 统一处理(内部 reload 容器)
        PayTrade current = payUniHandleService.payAfterHandel(trade, result);
        // 交易已落定, 路由钉住不再需要(重试由交易沿用, 不再走首次选路)
        gatewayRoutePinStore.delete(order.getOrderNo());
        // 必须 reload: payAfterHandel 写的是另一份实体, 入参 order 无 payBody
        GatewayPayOrder latest = gatewayPayOrderManager.findById(order.getId()).orElse(order);
        return this.buildResult(latest, current);
    }

    /// 回填路由结果到网关容器(channelMchNo/capability/channelAppId/clientEnv/device 等)
    private void fillRouteOnOrder(GatewayPayOrder order, NormalPayParam payParam, String clientEnv, String device) {
        order.setChannelMchNo(payParam.getChannelMchNo());
        order.setCapability(payParam.getCapability());
        if (StrUtil.isNotBlank(clientEnv)) {
            order.setClientEnv(clientEnv);
        }
        if (StrUtil.isNotBlank(device)) {
            order.setDevice(device);
        }
        if (StrUtil.isNotBlank(payParam.getClientIp())) {
            order.setClientIp(payParam.getClientIp());
        }
    }

    /// 组装路由与支付用请求参数(从网关容器拷贝业务字段)
    private NormalPayParam buildPayParam(GatewayPayOrder order, String product, String method,
                                         String channelMchNo, String capability,
                                         String openId, String clientIp) {
        NormalPayParam payParam = new NormalPayParam();
        payParam.setMchNo(order.getMchNo());
        payParam.setAppId(order.getAppId());
        payParam.setBizOrderNo(order.getBizOrderNo());
        payParam.setTitle(order.getTitle());
        payParam.setDescription(order.getDescription());
        payParam.setAmount(order.getAmount());
        payParam.setCurrency(order.getCurrency());
        payParam.setProduct(product);
        payParam.setMethod(method);
        payParam.setChannelMchNo(channelMchNo);
        payParam.setCapability(capability);
        // 已支付过则带上订单快照的通道应用
        payParam.setChannelAppId(StrUtil.blankToDefault(order.getRequestChannelAppId(), null));
        payParam.setOpenId(openId);
        payParam.setNotifyUrl(order.getNotifyUrl());
        payParam.setReturnUrl(order.getReturnUrl());
        payParam.setAttach(order.getAttach());
        // 预下单写入的通道扩展参数, 与 Normal 容器透传一致
        payParam.setExtraParam(order.getExtraParam());
        payParam.setExpiredTime(order.getExpiredTime());
        payParam.setClientIp(StrUtil.blankToDefault(clientIp, order.getClientIp()));
        payParam.setGoodsDetail(order.getGoodsDetail());
        // 终端信息: 网关容器冗余的 storeNo 注入 terminal, 供风控上下文取用(与码牌路径对齐)
        TerminalInfo terminal = new TerminalInfo();
        terminal.setStoreNo(order.getStoreNo());
        payParam.setTerminal(terminal);
        // 分账标识透传通道(微信 profit_sharing / 支付宝 royalty_freeze / 抖音 split_info);
        // 此处拷贝容器意图, 产品不支持时由 handle 的分账能力判定降级为 false
        payParam.setAllocation(order.getAllocation());
        return payParam;
    }

    /// 终端校验与门店默认终端回落(网关独立链路)
    ///
    /// 与 [cn.daxpay.open.payment.trade.runtime.service.pay.normal.NormalPayService#resolveTerminalIfNeeded]
    /// 同口径: 网关链路客户端不传终端号, [buildPayParam] 注入容器冗余的 storeNo;
    /// 门店配置了默认终端时回落补齐终端号并解析通道侧终端号, 未配置维持无终端号(存量行为不变)。
    private void resolveTerminalIfNeeded(NormalPayParam payParam) {
        TerminalInfo terminal = payParam.getTerminal();
        if (Objects.isNull(terminal)) {
            return;
        }
        // 门店默认终端回落: 只认容器冗余的显式门店号
        if (StrUtil.isBlank(terminal.getTerminalNo()) && StrUtil.isNotBlank(terminal.getStoreNo())) {
            String defaultTerminalNo = terminalResolveService.resolveDefaultTerminalNo(
                    payParam.getMchNo(), terminal.getStoreNo());
            if (StrUtil.isNotBlank(defaultTerminalNo)) {
                terminal.setTerminalNo(defaultTerminalNo);
            }
        }
        if (StrUtil.isBlank(terminal.getTerminalNo())) {
            return;
        }
        String terminalNo = terminal.getTerminalNo();
        // 商户终端存在性/归属/启用校验: 失败拦截支付(不会建 Trade)
        terminalResolveService.validateTerminal(terminalNo, payParam.getMchNo());
        // 通道侧终端号解析: 宽松策略, 解析不到返回 null 按无报备继续
        String outTerminalNo = terminalResolveService.resolveOutTerminalNo(terminalNo, payParam.getChannelMchNo());
        terminal.setResolvedOutTerminalNo(outTerminalNo);
    }

    /// 分账能力降级: 产品不支持分账时不阻断支付, 出站参数降级为普通收款
    ///
    /// 三态语义:
    /// - `null`(未声明): 首次建单命中"应用+通道商户"启用规则时自动打标为分账订单
    /// - `false`(显式退出): 尊重调用方显式声明, 不被自动分账规则覆盖
    /// - `true`(显式开启): 直接进入通道分账能力判定
    ///
    /// 首次支付由 [GatewayPayHandleService#createTrade] 按降级后的 payParam 初始化交易分账状态;
    /// 重试路径(交易已建)沿用首次判定, 此处仅兜底出站参数。
    /// 容器 allocation 保留 true 作为下单意图, 降级结果只落在 pay_trade.alloc_status。
    ///
    /// @param firstPay 是否首次建单(交易尚未创建); 仅首次按自动分账规则打标, 重试沿用首次意图
    private void applyAllocCapability(GatewayPayOrder order, NormalPayParam payParam, boolean firstPay) {
        if (Objects.isNull(order.getAllocation())) {
            // 自动分账打标: 未声明分账(null)且首次建单命中"应用+通道商户"启用规则时视为分账订单(容器意图 + 出站参数)
            if (!firstPay || !this.hitAutoAllocRule(payParam)) {
                return;
            }
            order.setAllocation(true);
            payParam.setAllocation(true);
        } else if (!Boolean.TRUE.equals(order.getAllocation())) {
            // 显式声明 false: 退出分账, 不被自动规则覆盖
            return;
        }
        String channel = ProductEnum.findByCode(payParam.getProduct()).getChannel();
        if (!allocCapabilityService.supports(channel)) {
            payParam.setAllocation(false);
        }
    }

    /// 自动分账规则命中判定(应用 + 路由通道商户), 任一为空不判定
    ///
    /// 规则查询属增强能力, 异常一律吞掉并按未命中处理, 不阻断支付。
    private boolean hitAutoAllocRule(NormalPayParam payParam) {
        String appId = payParam.getAppId();
        String channelMchNo = payParam.getChannelMchNo();
        if (StrUtil.isBlank(appId) || StrUtil.isBlank(channelMchNo)) {
            return false;
        }
        try {
            return allocAutoRuleService.existsEnabled(appId, channelMchNo);
        } catch (Exception e) {
            log.warn("自动分账规则判定失败, 按未命中处理, appId={}, channelMchNo={}", appId, channelMchNo, e);
            return false;
        }
    }

    /// 记录通道错误信息到网关容器(不改状态/不通知)
    ///
    /// 与失败路径 [PayUniHandleService#payFail] 不同: 本方法保持资金态 PROCESSING 与容器 PAYING,
    /// 仅把错误摘要写入容器供商户查询/排查, 订单由定时同步任务查通道真实状态后纠正;
    /// error_key/error_args 供查询时按请求语言重译。
    private void recordPayError(GatewayPayOrder order, BizErrorMessageUtil.BizErrorDetail detail) {
        order.setErrorMsg(StrUtil.maxLength(detail.message(), 500));
        order.setErrorKey(detail.errorKey());
        order.setErrorArgs(detail.errorArgsJson());
        gatewayPayOrderManager.updateById(order);
    }

    /// 构建网关支付返回结果(含 payBody 供前端拉起)
    private NormalPayResult buildResult(GatewayPayOrder order, PayTrade trade) {
        return new NormalPayResult()
                .setBizOrderNo(order.getBizOrderNo())
                // 网关业务单号 vs 资金交易号分离
                .setOrderNo(order.getOrderNo())
                .setTradeNo(trade.getTradeNo())
                // 对外状态统一为 PayStatusEnum, 资金态原始码另置 fundStatus
                .setStatus(UnipayPayStatusMapper.resolve(
                        trade.getStatus(), PayTradeTypeEnum.GATEWAY.getCode(), order.getStatus()))
                .setFundStatus(trade.getStatus())
                .setPayBody(order.getPayBody())
                .setPayBodyType(order.getPayBodyType());
    }


    /// 授权钉住仅供首次支付使用，有交易时必须以原订单为准。
    static void prepareGatewayApps(PayStrategyContext context, GatewayPayOrder order, boolean replay, RouteSnapshot pin) {
        if (replay) {
            context.restoreApps(order.getRequestChannelAppId(), order.getChannelAppId(),
                    order.getSpAppId(), order.getSubAppId());
            return;
        }
        context.setRequestChannelAppId(StrUtil.blankToDefault(order.getRequestChannelAppId(), ""));
        if (pin != null && StrUtil.isNotBlank(pin.spAppId())) {
            var param = context.getPayParam();
            if (!Objects.equals(pin.channelMchNo(), param.getChannelMchNo())
                    || !Objects.equals(pin.capability(), param.getCapability())) {
                // 授权对应的支付项已更换商户或能力
                throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.gateway.channelLocked");
            }
            context.setSpAppId(pin.spAppId()).setSubAppId(pin.subAppId());
        }
    }
}
