package cn.daxpay.open.payment.trade.runtime.service.pay.gateway;

import cn.daxpay.open.payment.merchant.service.channel.UnsettledBusinessGuard;
import cn.daxpay.open.payment.trade.runtime.service.pay.common.PayOrderGuard;

import cn.daxpay.open.payment.trade.enums.GatewayOrderStatusEnum;
import cn.daxpay.open.payment.trade.enums.GatewayPayTypeEnum;
import cn.daxpay.open.payment.trade.enums.PayTradeTypeEnum;
import cn.daxpay.open.payment.trade.util.UnipayPayStatusMapper;
import cn.daxpay.open.payment.common.context.MerchantContextLoader;
import cn.daxpay.open.payment.common.lock.TradeLockKeys;
import cn.daxpay.open.payment.merchant.service.store.MchStoreInfoService;
import cn.daxpay.open.payment.trade.order.dao.GatewayPayOrderManager;
import cn.daxpay.open.payment.trade.order.entity.GatewayPayOrder;
import cn.daxpay.open.payment.trade.runtime.service.pay.normal.NormalPayAssistService;
import cn.daxpay.open.payment.trade.runtime.mq.GatewayTimeoutMessage;
import cn.daxpay.open.payment.trade.runtime.mq.PayArtemisConstants;
import cn.daxpay.open.payment.unipay.param.gateway.GatewayPrePayParam;
import cn.daxpay.open.payment.unipay.result.gateway.GatewayPrePayResult;
import cn.daxpay.open.platform.common.artemis.service.ArtemisTemplateService;
import cn.daxpay.open.platform.common.json.util.JacksonUtil;
import cn.daxpay.open.platform.common.spring.util.WebServletUtil;
import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.enums.pay.channel.CurrencyEnum;
import cn.daxpay.open.platform.core.enums.pay.trade.TradeSourceEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.operation.OperationFailException;
import cn.daxpay.open.platform.core.util.DateTimeUtil;
import cn.daxpay.open.platform.core.util.TradeNoGenerateUtil;
import cn.daxpay.open.platform.system.entity.config.platform.infra.PlatformUrlConfig;
import cn.daxpay.open.platform.system.service.config.infra.PlatformUrlConfigService;
import cn.daxpay.open.platform.common.redis.lock.LockExecutor;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Objects;

/// # 网关支付支撑服务
///
/// 预下单建容器、URL 生成、状态校验、超时消息注册。
@Slf4j
@Service
public class GatewayPayAssistService {
    private final UnsettledBusinessGuard unsettledBusinessGuard;
    private final PayOrderGuard payOrderGuard;

    private final GatewayPayOrderManager gatewayPayOrderManager;
    private final MerchantContextLoader merchantContextLoader;
    private final PlatformUrlConfigService platformUrlConfigService;
    private final ArtemisTemplateService artemisTemplateService;
    private final LockExecutor lockExecutor;
    private final NormalPayAssistService payAssistService;
    private final MchStoreInfoService mchStoreInfoService;

    /// 自注入，保证 [GatewayPayAssistService#doPrePay] 走 Spring 事务代理
    private final GatewayPayAssistService self;

    public GatewayPayAssistService(UnsettledBusinessGuard unsettledBusinessGuard,
                                   PayOrderGuard payOrderGuard,
                                   GatewayPayOrderManager gatewayPayOrderManager,
                                   MerchantContextLoader merchantContextLoader,
                                   PlatformUrlConfigService platformUrlConfigService,
                                   ArtemisTemplateService artemisTemplateService,
                                   LockExecutor lockExecutor,
                                   NormalPayAssistService payAssistService,
                                   MchStoreInfoService mchStoreInfoService,
                                   @Lazy GatewayPayAssistService self) {
        this.unsettledBusinessGuard = unsettledBusinessGuard;
        this.payOrderGuard = payOrderGuard;
        this.gatewayPayOrderManager = gatewayPayOrderManager;
        this.merchantContextLoader = merchantContextLoader;
        this.platformUrlConfigService = platformUrlConfigService;
        this.artemisTemplateService = artemisTemplateService;
        this.lockExecutor = lockExecutor;
        this.payAssistService = payAssistService;
        this.mchStoreInfoService = mchStoreInfoService;
        this.self = self;
    }

    /// 预下单: 仅创建容器, 返回 H5 与小程序映射链接
    public GatewayPrePayResult prePay(GatewayPrePayParam param) {
        if (StrUtil.isBlank(param.getClientIp())) {
            param.setClientIp(WebServletUtil.getClientIp());
        }
        payAssistService.validationExpiredTime(param.getExpiredTime());
        GatewayPayTypeEnum typeEnum = GatewayPayTypeEnum.findByCode(param.getGatewayPayType());

        var mchApp = merchantContextLoader.resolveApp(param.getMchNo(), param.getAppId());
        param.setAppId(mchApp.getAppId());
        merchantContextLoader.initMch(param.getMchNo());

        // 幂等维度为商户(bizOrderNo 同商户唯一), 发起锁按商户隔离, 不同商户同单号不互相争锁
        try {
            return lockExecutor.execute(
                    TradeLockKeys.pay(param.getMchNo(), param.getBizOrderNo()),
                    TradeLockKeys.LONG_EXPIRE, TradeLockKeys.LONG_WAIT,
                    () -> self.doPrePay(param, typeEnum),
                    () -> new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.pay.processing")
            );
        } catch (DuplicateKeyException e) {
            // DB 唯一约束兜底(uk_gateway_order_mch_biz): 锁失效时并发建单, 重查返回已建单的链接
            return gatewayPayOrderManager.findByBizOrderNoAndMch(param.getBizOrderNo(), param.getMchNo())
                    .map(order -> {
                        // 并发兜底同样校验金额与支付产品, 防止异参请求拿到他人已建单的链接
                        this.checkIdempotentRequest(order, param);
                        return this.buildPrePayResult(order);
                    })
                    .orElseThrow(() -> e);
        }
    }

    /// 预下单事务体: 幂等校验 → 新建容器订单 → 返回 H5 与小程序映射链接
    ///
    /// - 已有未终态单则直接返回原 H5 与小程序映射链接
    /// - PAID/failed/closed/expired 视为终态拒绝重入
    @Transactional(rollbackFor = Exception.class)
    public GatewayPrePayResult doPrePay(GatewayPrePayParam param, GatewayPayTypeEnum typeEnum) {
        // 幂等: 商户维度查重(bizOrderNo 同商户唯一, 见 uk_gateway_order_mch_biz)
        var existing = gatewayPayOrderManager.findByBizOrderNoAndMch(param.getBizOrderNo(), param.getMchNo());
        if (existing.isPresent()) {
            GatewayPayOrder order = existing.get();
            String status = order.getStatus();
            if (Objects.equals(status, GatewayOrderStatusEnum.PAID.getCode())) {
                // 支付: 已经支付成功, 请勿重新支付
                throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.pay.alreadySuccess");
            }
            // failed 与 closed/expired 同为终态, 不允许再返回原双链接假装可付
            if (List.of(GatewayOrderStatusEnum.CLOSED.getCode(), GatewayOrderStatusEnum.EXPIRED.getCode(),
                    GatewayOrderStatusEnum.FAILED.getCode()).contains(status)) {
                // 支付: 该订单支付失败或已经被关闭
                throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.pay.failedOrClosed");
            }
            // 类型校验: 订单号已被占用, 订单类型不可中途变更, 防止同号换类型静默复用旧链接
            if (!Objects.equals(order.getGatewayType(), typeEnum.getCode())) {
                // 网关: 该订单号已使用, 订单类型不可中途变更, 请更换订单号
                throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                        "pay.error.gateway.bizOrderTypeImmutable");
            }
            // 金额与支付产品校验: 同号异参不得复用原单链接
            this.checkIdempotentRequest(order, param);
            return this.buildPrePayResult(order);
        }

        OffsetDateTime expiredTime = payAssistService.getExpiredTime(param.getExpiredTime());
        // 门店号: 显式优先, 空则回落商户默认门店; 有值则校验存在/归属/启用
        String storeNo = mchStoreInfoService.resolveStoreNo(param.getMchNo(), param.getStoreNo());
        mchStoreInfoService.validateStoreForPay(storeNo, param.getMchNo());

        GatewayPayOrder order = new GatewayPayOrder();
        order.setAppId(param.getAppId());
        // 容器业务单号用 order() 号段(ORD…), 与资金 tradeNo 的 pay() 号段(PAY…)身份分离
        order.setOrderNo(TradeNoGenerateUtil.order());
        order.setBizOrderNo(param.getBizOrderNo());
        order.setGatewayType(typeEnum.getCode());
        // 来源: 容器权威, 预下单即写入(trade 创建时再冗余拷贝)
        order.setSource(resolveSourceByGatewayType(typeEnum));
        order.setTitle(param.getTitle());
        order.setDescription(param.getDescription());
        order.setStatus(GatewayOrderStatusEnum.WAIT_PAY.getCode());
        order.setNotifyUrl(param.getNotifyUrl());
        order.setReturnUrl(param.getReturnUrl());
        order.setAttach(param.getAttach());
        order.setExtraParam(param.getExtraParam());
        order.setExpiredTime(expiredTime);
        order.setAmount(param.getAmount());
        // 币种: 显式透传优先, 缺省 cny(向后兼容国内通道)
        order.setCurrency(StrUtil.isNotBlank(param.getCurrency())
                ? CurrencyEnum.findByCode(param.getCurrency()).getCode()
                : CurrencyEnum.CNY.getCode());
        order.setClientIp(param.getClientIp());
        order.setGoodsDetail(param.getGoodsDetail());
        order.setRequestChannelAppId(StrUtil.blankToDefault(param.getChannelAppId(), ""));
        order.setChannelAppId(param.getChannelAppId());
        // 门店号: 预下单写入(已 resolve 默认), 支付回填路由时不改
        order.setStoreNo(storeNo);
        // 是否分账订单(预下单声明并落库, 支付时透传通道冻结资金)
        order.setAllocation(param.getAllocation());
        payOrderGuard.checkBusinessNumber(param.getMchNo(), param.getBizOrderNo(), true);
        unsettledBusinessGuard.lockForCreation(param.getMchNo(), order.getAppId(), null);
        gatewayPayOrderManager.save(order);

        this.registerTimeout(order.getOrderNo(), order.getBizOrderNo(), expiredTime);
        return this.buildPrePayResult(order);
    }

    /// 按 orderNo 加载并校验可支付
    ///
    /// 引导读用 NotTenant 定位订单后 **立即** initMch，后续聚合配置/交易均走租户过滤。
    public GatewayPayOrder getOrderAndCheck(String orderNo) {
        GatewayPayOrder order = gatewayPayOrderManager.findByOrderNoNotTenant(orderNo)
                // 支付: 支付订单不存在
                .orElseThrow(() -> new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                        "pay.error.payOrderNotExist"));
        // 立即装载商户上下文，防止后续 MchBaseEntity 查询无 mchNo
        merchantContextLoader.initMch(order.getMchNo());
        this.checkPayable(order);
        return order;
    }

    /// 幂等命中参数一致性校验: 金额与支付方式(产品维度)须与容器原单一致
    ///
    /// 金额在预下单即落库, 双方都有值时直接比对; 支付产品在容器发起支付时才回填快照,
    /// 未发起支付时容器无产品快照(预下单不落产品), 该维度不参与比对——此时方式由收银台/聚合页选择。
    /// 只比对双方都非空的字段, 避免破坏「预下单时不指定产品、由收银台决定」的合法重试。
    private void checkIdempotentRequest(GatewayPayOrder order, GatewayPrePayParam param) {
        // 金额校验: 同号重入须是同一笔交易, 金额不一致时复用原链接会让顾客按旧金额付款
        if (Objects.nonNull(param.getAmount()) && Objects.nonNull(order.getAmount())
                && !Objects.equals(param.getAmount(), order.getAmount())) {
            // 网关: 该订单号已存在且金额不一致, 请更换订单号
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.gateway.amountMismatch");
        }
        // 支付产品校验: 容器已发起支付后产品快照落定, 同号换产品视为订单号复用
        if (StrUtil.isNotBlank(param.getProduct()) && StrUtil.isNotBlank(order.getProduct())
                && !Objects.equals(param.getProduct(), order.getProduct())) {
            // 网关: 该订单号已存在且支付产品不一致, 请更换订单号
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.gateway.productMismatch");
        }
        if (!Objects.equals(param.getAppId(), order.getAppId())
                || (param.getAllocation() != null && !Objects.equals(param.getAllocation(), order.getAllocation()))) {
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.gateway.channelLocked");
        }
        if (StrUtil.isNotBlank(param.getChannelAppId())
                && !Objects.equals(param.getChannelAppId(), order.getRequestChannelAppId())) {
            // 同一商户订单不能在重入时更换通道应用
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.gateway.channelAppMismatch");
        }
    }

    /// 校验容器可继续支付
    public void checkPayable(GatewayPayOrder order) {
        String status = order.getStatus();
        if (Objects.equals(status, GatewayOrderStatusEnum.PAID.getCode())) {
            // 支付: 已经支付成功, 请勿重新支付
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.pay.alreadySuccess");
        }
        // 与 NormalPayOrder 终态校验对齐: failed / closed / expired 均不可继续支付
        if (List.of(GatewayOrderStatusEnum.CLOSED.getCode(), GatewayOrderStatusEnum.EXPIRED.getCode(),
                GatewayOrderStatusEnum.FAILED.getCode()).contains(status)) {
            // 支付: 该订单支付失败或已经被关闭
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.pay.failedOrClosed");
        }
        if (Objects.nonNull(order.getExpiredTime())
                && DateTimeUtil.ge(OffsetDateTime.now(ZoneOffset.UTC), order.getExpiredTime())) {
            // 支付: 支付已超时, 请重新确认支付状态
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.pay.timeoutRetry");
        }
    }

    /// 构建预下单返回结果(同时返回 H5 链接 + 小程序映射链接)
    ///
    /// - cashier: h5Url = /cashier/{orderNo}, miniUrl = /cm/{orderNo}
    /// - aggregate: h5Url = /aggregate/{orderNo}, miniUrl = /am/{orderNo}
    public GatewayPrePayResult buildPrePayResult(GatewayPayOrder order) {
        PlatformUrlConfig urlConfig = platformUrlConfigService.getUrlConfig();
        String gatewayBase = urlConfig.getPaymentGatewayBaseUrl();
        if (StrUtil.isBlank(gatewayBase)) {
            // 网关: 支付网关前端地址未配置
            throw new OperationFailException(CommonCode.FAIL_CODE, "error.common.gatewayUrlNotConfigured");
        }
        gatewayBase = StrUtil.removeSuffix(gatewayBase, "/");
        boolean isAggregate = Objects.equals(order.getGatewayType(), GatewayPayTypeEnum.AGGREGATE.getCode());
        String h5Url = gatewayBase + (isAggregate ? "/aggregate/" : "/cashier/") + order.getOrderNo();
        // 小程序映射链接按网关业务类型分流, 靠各平台「普通链接二维码」规则拉起小程序
        String miniUrl = gatewayBase + (isAggregate ? "/am/" : "/cm/") + order.getOrderNo();
        return new GatewayPrePayResult()
                .setOrderNo(order.getOrderNo())
                .setBizOrderNo(order.getBizOrderNo())
                // 对外统一状态: 预下单恒为待支付(wait)
                .setStatus(UnipayPayStatusMapper.resolve(
                        null, PayTradeTypeEnum.GATEWAY.getCode(), order.getStatus()))
                // 回传实际生效类型(幂等命中时为已有订单的类型, 与链接前缀一致)
                .setGatewayType(order.getGatewayType())
                .setH5Url(h5Url)
                .setMiniUrl(miniUrl)
                .setExpiredTime(order.getExpiredTime());
    }

    /// 注册网关超时关单延时消息(失败由定时任务兜底)
    private void registerTimeout(String orderNo, String bizOrderNo, OffsetDateTime expiredTime) {
        GatewayTimeoutMessage message = new GatewayTimeoutMessage()
                .setOrderNo(orderNo)
                .setBizOrderNo(bizOrderNo);
        String json = JacksonUtil.toJson(message);
        try {
            artemisTemplateService.sendDelayAt(PayArtemisConstants.GATEWAY_TIMEOUT_QUEUE, json, expiredTime);
        } catch (Exception e) {
            log.warn("注册网关超时关单延时消息失败, 由定时任务兜底, orderNo={}", orderNo, e);
        }
    }

    /// 网关产品类型 → 交易来源
    public static String resolveSourceByGatewayType(GatewayPayTypeEnum typeEnum) {
        if (typeEnum == GatewayPayTypeEnum.CASHIER) {
            return TradeSourceEnum.CASHIER.getCode();
        }
        return TradeSourceEnum.AGGRESS_PAY.getCode();
    }
}
