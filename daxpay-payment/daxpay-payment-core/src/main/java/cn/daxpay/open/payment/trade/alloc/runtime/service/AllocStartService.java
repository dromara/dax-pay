package cn.daxpay.open.payment.trade.alloc.runtime.service;

import cn.daxpay.open.payment.common.context.MerchantContextLoader;
import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.common.lock.TradeLockKeys;
import cn.daxpay.open.payment.trade.alloc.bo.AllocResultBo;
import cn.daxpay.open.payment.trade.alloc.dao.AllocOrderManager;
import cn.daxpay.open.payment.trade.alloc.entity.AllocDetail;
import cn.daxpay.open.payment.trade.alloc.entity.AllocOrder;
import cn.daxpay.open.payment.trade.alloc.enums.AllocCapabilityEnum;
import cn.daxpay.open.payment.trade.alloc.enums.AllocDetailResultEnum;
import cn.daxpay.open.payment.trade.alloc.enums.AllocFinishModeEnum;
import cn.daxpay.open.payment.trade.alloc.enums.AllocOrderStatusEnum;
import cn.daxpay.open.payment.trade.alloc.enums.AllocOrderTypeEnum;
import cn.daxpay.open.payment.trade.alloc.enums.AllocReceiverStatusEnum;
import cn.daxpay.open.payment.trade.alloc.enums.AllocReceiverTypeEnum;
import cn.daxpay.open.payment.trade.alloc.enums.TradeAllocStatusEnum;
import cn.daxpay.open.payment.trade.alloc.group.bo.AllocGroupAllocBo;
import cn.daxpay.open.payment.trade.alloc.group.bo.AllocGroupAllocItemBo;
import cn.daxpay.open.payment.trade.alloc.group.entity.AllocGroup;
import cn.daxpay.open.payment.trade.alloc.group.facade.AllocReceiverArchiveService;
import cn.daxpay.open.payment.trade.alloc.group.facade.AllocReceiverArchiveView;
import cn.daxpay.open.payment.trade.alloc.group.service.AllocGroupService;
import cn.daxpay.open.payment.trade.alloc.param.AllocParam;
import cn.daxpay.open.payment.trade.alloc.result.AllocPreviewResult;
import cn.daxpay.open.payment.trade.alloc.runtime.bo.AllocatableContainer;
import cn.daxpay.open.payment.trade.alloc.runtime.mq.AllocSyncMessage;
import cn.daxpay.open.payment.trade.enums.PayFundStatusEnum;
import cn.daxpay.open.payment.trade.enums.PayTradeTypeEnum;
import cn.daxpay.open.payment.trade.order.dao.GatewayPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.NormalPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.dao.RefundOrderManager;
import cn.daxpay.open.payment.trade.order.entity.GatewayPayOrder;
import cn.daxpay.open.payment.trade.order.entity.NormalPayOrder;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.runtime.mq.PayArtemisConstants;
import cn.daxpay.open.payment.strategy.alloc.AbsAllocStrategy;
import cn.daxpay.open.payment.strategy.alloc.AllocStrategyContext;
import cn.daxpay.open.payment.strategy.alloc.AllocStrategyFactory;
import cn.daxpay.open.platform.common.artemis.service.ArtemisTemplateService;
import cn.daxpay.open.platform.common.json.util.JacksonUtil;
import cn.daxpay.open.platform.common.redis.lock.LockExecutor;
import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.code.DaxPayErrorCode;
import cn.daxpay.open.platform.core.code.PayErrorCode;
import cn.daxpay.open.platform.core.enums.pay.channel.CurrencyEnum;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.exception.BizException;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.ChannelResultUnknownException;
import cn.daxpay.open.platform.core.exception.system.StatusNotExistException;
import cn.daxpay.open.platform.common.i18n.util.BizErrorMessageUtil;
import cn.daxpay.open.platform.core.util.TradeNoGenerateUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

/// # 分账发起编排服务
///
/// 参照 [cn.daxpay.open.payment.trade.transfer.runtime.service.TransferStartService] 设计：
/// - 锁入口(start) 持发起锁, 无事务
/// - 锁内编排(startHandle) 幂等查重 + 建单(独立事务) + 通道发起(事务外)
/// - 建单(createOrder) 独立事务, 通过自注入走 Spring 代理
///
/// 分账需定位原支付订单(PayTrade), 继承其通道凭证快照, 禁止二次路由。
@Slf4j
@Service
@RequiredArgsConstructor
public class AllocStartService {

    private final AllocAssistService assistService;
    private final AllocCapabilityService capabilityService;
    private final AllocGroupService allocGroupService;
    private final AllocOrderManager allocOrderManager;
    private final RefundOrderManager refundOrderManager;
    private final AllocReceiverArchiveService receiverArchiveService;
    private final PayTradeManager payTradeManager;
    private final NormalPayOrderManager normalPayOrderManager;
    private final GatewayPayOrderManager gatewayPayOrderManager;
    private final MerchantContextLoader merchantContextLoader;
    private final PaymentContext paymentContext;
    private final LockExecutor lockExecutor;
    private final ArtemisTemplateService artemisTemplateService;

    /// 自注入: 保证建单走 Spring 事务代理
    @Lazy
    private final AllocStartService self;

    /// 多级延迟同步投递间隔(秒)
    ///
    /// 15s/45s 覆盖定时任务扫不到的发起后 1 分钟盲区(定时最新窗口从创建满 1 分钟才纳入扫描,
    /// 微信/支付宝分账实际秒级~几十秒即完成, 原单一 120s 延时恰好落在定时窗口内未补到盲区);
    /// 120s 与 1 分钟档定时任务重叠, 作为消息队列与调度器互为冗余的保险。
    private static final int[] DELAY_SYNC_SECONDS = {15, 45, 120};

    /// 发起分账入口(持发起锁)
    public String start(AllocParam param) {
        // 商户身份装载
        merchantContextLoader.initMch(param.getMchNo());
        // 发起锁按商户维度隔离: bizAllocNo 幂等键为商户维度(同商户同单号唯一), 不同商户同单号不应互相争锁
        String mchNo = paymentContext.getMchNo();
        // 锁租期 60s 覆盖通道 HTTP 超时, 等待 3s 让并发同号请求排队
        return lockExecutor.execute(
                TradeLockKeys.alloc(mchNo, param.getBizAllocNo()),
                TradeLockKeys.LONG_EXPIRE, TradeLockKeys.LONG_WAIT,
                () -> this.startHandle(param),
                () -> new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.alloc.allocProcessing")
        );
    }

    /// 预览不预占额度、不生成分账单号、不发起通道请求。提交仍在原订单锁内重算。
    public AllocPreviewResult preview(AllocParam param) {
        merchantContextLoader.initMch(param.getMchNo());
        this.checkDuplicate(param);
        return this.prepare(param, true).preview();
    }

    private void checkDuplicate(AllocParam param) {
        String mchNo = paymentContext.getMchNo();
        // 幂等查重: bizAllocNo + mchNo
        Optional<AllocOrder> existOpt = assistService.findByBizAllocNo(param.getBizAllocNo(), mchNo);
        if (existOpt.isPresent()) {
            // 幂等键已存在(分账单与完结单共用 bizAllocNo 维度), 直接拒绝
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.noDuplicate");
        }
    }

    /// 锁内编排(无事务): 幂等查重 → 订单维度锁 → 锁内建单+发起
    public String startHandle(AllocParam param) {
        this.checkDuplicate(param);
        // 解析原支付 tradeNo(只读, 提前到锁外用于构造订单维度锁 key)
        String tradeNo = this.resolveTradeNo(param);
        // 订单维度锁: 防同一订单被不同商户分账单号并发分账(与退款 payment:refund:trade:{tradeNo} 同模式)。
        // 先到者建单并把 pay_trade.alloc_status 标记为 processing(事务提交后才释放锁),
        // 后到者在锁内二次读看到 processing → 校验拒绝, 保证同一订单同时最多一笔分账。
        // 锁租期 60s 覆盖通道 HTTP 超时, 等待 3s 让并发同号请求排队。
        return lockExecutor.execute(
                TradeLockKeys.allocTradeByPayTradeNo(tradeNo),
                TradeLockKeys.LONG_EXPIRE, TradeLockKeys.LONG_WAIT,
                () -> this.startWithTradeLock(param),
                () -> new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                        "pay.error.alloc.allocProcessing")
        );
    }

    /// 订单锁内编排(无事务): 建单(独立事务, 锁内二次读校验)后发起
    public String startWithTradeLock(AllocParam param) {
        AllocStrategyContext context = self.createOrder(param);
        this.doAlloc(context);
        return context.getAllocOrder().getAllocNo();
    }

    /// 建单(事务内: 校验原支付 + 建分账单+明细)
    @Transactional(rollbackFor = Exception.class)
    public AllocStrategyContext createOrder(AllocParam param) {
        Prepared prepared = this.prepare(param, false);
        if (param.getPreviewVersion() != null
                && !param.getPreviewVersion().equals(prepared.preview().getPreviewVersion())) {
            // 可分余额或分账明细已变化，请重新预览。
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.alloc.previewChanged");
        }
        AllocStrategyContext context = prepared.context();
        // 持久化
        assistService.createOrder(context.getAllocOrder(), context.getDetails());
        return context;
    }

    private record Prepared(AllocStrategyContext context, AllocPreviewResult preview) {}

    /// 只执行本地校验、金额折算及快照组装。两条路径共用相同的接收方和分账额度。
    private Prepared prepare(AllocParam param, boolean previewOnly) {
        String mchNo = paymentContext.getMchNo();
        // 明细来源二选一: 接收方列表 / 分账组
        this.validateReceiverOrGroup(param);
        // 定位原支付资金凭证
        PayTrade trade = resolveTrade(param);
        // 装配通道凭证快照(按交易形态分发容器)
        AllocatableContainer container = this.resolveContainer(trade);
        if (Objects.isNull(container)) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.orderNotFound");
        }
        // 归属校验: tradeNo/bizOrderNo 为可枚举编号, 防跨商户订单发起分账(资金操作)
        if (!Objects.equals(container.getMchNo(), mchNo)) {
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.orderNotBelong");
        }
        // 校验可分账
        long pendingAlloc = allocOrderManager.sumProcessingAmountByTradeNo(trade.getTradeNo());
        long available = this.resolveAllocatableAmount(trade, pendingAlloc);
        validateAllocatable(trade, param, container, available);
        // 通道策略校验
        AbsAllocStrategy strategy = AllocStrategyFactory.create(trade.getChannel());
        // 按组分账: 解析组成员并按比例折算明细(手工路径返回 null, 组不存在/无可用成员直接拒绝)
        AllocGroupAllocBo groupAlloc = this.resolveGroupAlloc(param, trade, container, available);
        // 通道能力上限校验(单次接收方条数/支付后最小间隔)
        int receiverCount = Objects.nonNull(groupAlloc)
                ? groupAlloc.getItems().size()
                : (Objects.isNull(param.getReceivers()) ? 0 : param.getReceivers().size());
        this.validateChannelLimits(trade, receiverCount, strategy);
        // 生成分账单号
        String allocNo = previewOnly ? null : TradeNoGenerateUtil.alloc();
        // 构建主单(按组时记录分账组ID)
        AllocGroup allocGroup = Objects.nonNull(groupAlloc) ? groupAlloc.getGroup() : null;
        AllocOrder allocOrder = buildAllocOrder(param, trade, container, allocNo, mchNo, allocGroup);
        // 构建明细(按组时落成员比例快照)
        List<AllocDetail> details = Objects.nonNull(groupAlloc)
                ? buildGroupDetails(groupAlloc.getItems(), allocNo)
                : buildDetails(param, allocNo);
        // 计算总分账金额
        long totalAmount = details.stream().mapToLong(AllocDetail::getAmount).sum();
        allocOrder.setAmount(totalAmount);
        // 装配策略上下文
        AllocStrategyContext strategyContext = new AllocStrategyContext()
                .setAllocOrder(allocOrder)
                .setDetails(details)
                .setChannel(trade.getChannel())
                .setMchNo(mchNo)
                .setChannelMchNo(allocOrder.getChannelMchNo())
                .setChannelAppId(allocOrder.getChannelAppId())
                .setLegacyAppSnapshot(allocOrder.getRequestChannelAppId() == null)
                .setSpAppId(allocOrder.getSpAppId())
                .setSubAppId(allocOrder.getSubAppId())
                .setOutOrderNo(allocOrder.getOutOrderNo())
                .setNotifyUrl(allocOrder.getNotifyUrl());
        // 通道策略发起前校验(接收方类型/姓名等通道差异约束, 校验失败回滚建单事务)
        strategy.doValidateParam(strategyContext);
        // 旧调用方未使用预览，无需额外查询退款单。
        AllocPreviewResult preview = null;
        if (previewOnly || param.getPreviewVersion() != null) {
            long pendingRefund = refundOrderManager.sumProcessingAmount(trade.getTradeNo(), mchNo);
            preview = AllocPreviewResult.from(strategyContext, param, groupAlloc, available, pendingAlloc,
                    pendingRefund, Objects.requireNonNullElse(trade.getAllocatedAmount(), 0L));
        }
        return new Prepared(strategyContext, preview);
    }

    /// 通道发起(事务外, 远程调用不占事务)
    private void doAlloc(AllocStrategyContext context) {
        AllocOrder allocOrder = context.getAllocOrder();
        String channel = context.getChannel();
        AllocResultBo result;
        try {
            AbsAllocStrategy strategy = AllocStrategyFactory.create(channel);
            result = strategy.doAlloc(context);
        } catch (ChannelResultUnknownException e) {
            // 通道结果未知(网络超时/响应中断/传输协议违规/系统繁忙等): 通道可能已受理, 保留 processing 由延迟同步纠正。
            // 必须先于 BizException 分支识别(继承链 PayFailureException → BizException), 误置 fail 会解锁原支付
            // (alloc_status=none)导致商户换号重发引发重复分账; 原样透传保留结果未知语义与错误码。
            log.warn("分账发起结果未知, 保持处理中交由同步纠正: allocNo={}, channel={}",
                    allocOrder.getAllocNo(), channel, e);
            this.registerDelaySync(allocOrder.getAllocNo());
            throw e;
        } catch (Exception e) {
            log.error("分账发起失败: allocNo={}, channel={}", allocOrder.getAllocNo(), channel, e);
            if (e instanceof BizException biz) {
                // 通道明确拒绝(参数/接收方等业务异常): 置 fail, 按是否已有成功分账回退原支付状态允许重新发起;
                // 失败明细结构化留存 key/args, 查询时按请求语言重译
                assistService.fail(allocOrder, null, BizErrorMessageUtil.resolveDetail(e));
                throw biz;
            }
            // 结果未知(网络/超时等非业务异常): 通道可能已受理, 保留 processing 由延迟同步/定时任务纠正。
            // 不置 fail 以免解锁原支付(alloc_status=none)导致商户换号重发引发重复分账。
            this.registerDelaySync(allocOrder.getAllocNo());
            throw new BizInfoException(DaxPayErrorCode.TRADE_FAIL, "pay.error.alloc.syncProcessing");
        }
        // 通道已返回，后续校验或落库异常不能再按通道明确拒绝处理。
        try {
            // 回写通道分账号(如有)
            if (Objects.nonNull(result.getOutAllocNo())) {
                assistService.processing(allocOrder, result.getOutAllocNo());
            }
            // 按逐明细结果聚合订单状态
            aggregateResult(allocOrder, result.getDetails());
        } catch (Exception e) {
            log.warn("分账结果未能落库, 交由同步核实: allocNo={}", allocOrder.getAllocNo(), e);
            this.registerDelaySync(allocOrder.getAllocNo());
            // 通道可能已受理，保持处理中。
            throw new ChannelResultUnknownException("pay.error.channelResultUnknown", e);
        }
    }

    /// 按逐明细结果聚合订单状态
    ///
    /// 三通道分账均为异步: 发起成功时明细一律返回 pending, 此时须保持 processing 并注册延迟同步,
    /// 由 [registerDelaySync] 与定时任务兜底推进, 切勿误判为 partial 终态(会导致明细永久 pending 且锁死原支付)。
    /// 参照 [cn.daxpay.open.payment.trade.alloc.runtime.service.AllocSyncService#syncWithLock] 的守卫写法。
    private void aggregateResult(AllocOrder allocOrder, List<AllocResultBo.DetailResult> detailResults) {
        if (Objects.isNull(detailResults) || detailResults.isEmpty()) {
            // 无明细结果(通道异常前或未返回明细): 保持 processing, 注册延迟同步兜底
            this.registerDelaySync(allocOrder.getAllocNo());
            return;
        }
        long successCount = detailResults.stream()
                .filter(d -> Objects.equals(d.getResult(), AllocDetailResultEnum.SUCCESS.getCode()))
                .count();
        long failCount = detailResults.stream()
                .filter(d -> Objects.equals(d.getResult(), AllocDetailResultEnum.FAIL.getCode()))
                .count();
        long total = detailResults.size();

        if (successCount == total) {
            // 全部成功
            assistService.success(allocOrder, detailResults);
        } else if (failCount == total) {
            // 全部失败
            String errorMsg = detailResults.stream()
                    .map(AllocResultBo.DetailResult::getErrorMsg)
                    .filter(Objects::nonNull)
                    .findFirst()
                    .orElse(null);
            assistService.fail(allocOrder, detailResults, errorMsg);
        } else if (successCount + failCount == total) {
            // 全部明细已有终态结果(部分成功): 终态, 不可再追加
            assistService.partial(allocOrder, detailResults);
        } else {
            // 仍有 pending 明细(异步分账尚未完成): 保持 processing, 注册延迟同步兜底推进
            this.registerDelaySync(allocOrder.getAllocNo());
        }
    }

    /// 按 tradeType 解析分账源容器(normal / gateway)
    private AllocatableContainer resolveContainer(PayTrade trade) {
        if (Objects.equals(trade.getTradeType(), PayTradeTypeEnum.GATEWAY.getCode())) {
            return gatewayPayOrderManager.findById(trade.getContainerId()).orElse(null);
        }
        return normalPayOrderManager.findById(trade.getContainerId()).orElse(null);
    }

    /// 定位原支付资金凭证(锁内二次读, 保证读到最新 alloc_status 状态)
    private PayTrade resolveTrade(AllocParam param) {
        String tradeNo = this.resolveTradeNo(param);
        return payTradeManager.findByTradeNoAndMch(tradeNo, paymentContext.getMchNo())
                .orElseThrow(() -> new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.orderNotFound"));
    }

    /// 解析原支付资金交易号(只读, 供构造订单维度锁 key)
    private String resolveTradeNo(AllocParam param) {
        if (Objects.nonNull(param.getTradeNo()) && !param.getTradeNo().isBlank()) {
            return param.getTradeNo();
        }
        if (Objects.nonNull(param.getBizOrderNo()) && !param.getBizOrderNo().isBlank()) {
            String bizOrderNo = param.getBizOrderNo();
            // bizOrderNo 幂等唯一维度为商户(uk_normal_order_mch_biz), 定位必须带商户号:
            // 运营端忽略租户, 缺商户条件会跨商户同单号串单
            String mchNo = paymentContext.getMchNo();
            // bizOrderNo → 容器 → trade: 普通/网关两表都要查, 两表同时命中属二义性,
            // 与开放 API 查单口径一致, 禁止静默按普通单处理
            Optional<NormalPayOrder> normalOpt = normalPayOrderManager.findByBizOrderNoAndMch(bizOrderNo, mchNo);
            Optional<GatewayPayOrder> gatewayOpt = gatewayPayOrderManager.findByBizOrderNoAndMch(bizOrderNo, mchNo);
            if (normalOpt.isPresent() && gatewayOpt.isPresent()) {
                // 支付: 该业务订单号存在多笔交易
                throw new BizInfoException(PayErrorCode.TRADE_STATUS_ERROR,
                        "pay.error.lookup.bizOrderNoAmbiguous");
            }
            if (normalOpt.isPresent()) {
                return payTradeManager.findByContainerId(normalOpt.get().getId(), PayTradeTypeEnum.NORMAL.getCode())
                        .map(PayTrade::getTradeNo)
                        .orElseThrow(() -> new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.orderNotFound"));
            }
            return gatewayOpt
                    .flatMap(gateway -> payTradeManager.findByContainerId(gateway.getId(), PayTradeTypeEnum.GATEWAY.getCode()))
                    .map(PayTrade::getTradeNo)
                    .orElseThrow(() -> new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.orderNotFound"));
        }
        throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.tradeNoRequired");
    }

    /// 校验原支付可分账(多次分账语义)
    private void validateAllocatable(PayTrade trade, AllocParam param, AllocatableContainer container,
                                     long available) {
        // 原支付须成功
        if (!Objects.equals(trade.getStatus(), PayFundStatusEnum.SUCCESS.getCode())) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.orderNotSuccess");
        }
        String allocStatus = trade.getAllocStatus();
        // 支付产品不支持分账(下单时已降级普通收款, 终态不可发起)
        if (Objects.equals(allocStatus, TradeAllocStatusEnum.UNSUPPORTED.getCode())) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.unsupported");
        }
        // 在途拦截: 配合订单维度锁, 保证同一订单同时最多一笔在途分账/完结单
        if (Objects.equals(allocStatus, TradeAllocStatusEnum.PROCESSING.getCode())) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.allocProcessing");
        }
        // 已完结拦截(单次模式 success 即 finished; 历史存量为 done)
        if (TradeAllocStatusEnum.FINISHED.getCode().equals(allocStatus)
                || TradeAllocStatusEnum.DONE.getCode().equals(allocStatus)) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.alreadyFinished");
        }
        // 二次分账(allocated): 通道须声明多次分账能力, 否则单次即完结档拒绝
        boolean reAlloc = Objects.equals(allocStatus, TradeAllocStatusEnum.ALLOCATED.getCode());
        if (reAlloc && !capabilityService.supports(trade.getChannel(), AllocCapabilityEnum.MULTI)) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.singleOnly");
        }
        // 原支付容器须声明为分账订单
        if (!Boolean.TRUE.equals(container.getAllocation())) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.notAllocOrder");
        }
        // 接收方列表路径的接收方校验(按组路径的明细由组成员比例折算, 金额天然不超过可分基数)
        if (this.hasReceivers(param)) {
            // 接收方账号去重(同账号不可重复, 否则明细重复且通道侧可能重复打款)
            long distinctAccounts = param.getReceivers().stream()
                    .map(AllocParam.AllocReceiverParam::getReceiverAccount)
                    .distinct().count();
            if (distinctAccounts < param.getReceivers().size()) {
                throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.duplicateReceiver");
            }
        }
        // 支付产品分账能力拦截: 服务商产品(wechat_isv/alipay_isv)与未实现分账策略的通道一律拒绝。
        // 仅按通道判定会把服务商产品放进来(产品→通道映射后应到直连策略), 策略固定用直连凭证必然失败。
        String product = container.getProduct();
        ProductEnum productEnum = (Objects.isNull(product) || product.isBlank())
                ? null : ProductEnum.findByCodeOrNull(product);
        if (Objects.isNull(productEnum) || !capabilityService.supports(productEnum)) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.unsupported");
        }
        // 分账额度校验(多次分账累计口径): 本次申请额 ≤ 当前可分额度(扣已退与在途退款)
        // 金额入参已是分，逐项扣减避免直接汇总溢出。
        if (this.hasReceivers(param)) {
            long remaining = available;
            for (var receiver : param.getReceivers()) {
                if (receiver.getAmount() > remaining) {
                    throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.amountExceed");
                }
                remaining -= receiver.getAmount();
            }
            this.validateArchives(param, trade.getChannelMchNo(), productEnum, container.getChannelAppId());
        }
        // 多次分账模式(manual)须通道具备多次能力, 否则该笔分账即解冻剩余不可追加
        if (AllocFinishModeEnum.MANUAL == this.resolveFinishMode(param)
                && !capabilityService.supports(trade.getChannel(), AllocCapabilityEnum.MULTI)) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.singleOnly");
        }
    }

    /// Web 已绑定档案在预览和建单时均核验最新状态，手工输入仍按通道原规则校验。
    private void validateArchives(AllocParam param, String channelMchNo, ProductEnum product, String appId) {
        var selected = param.getReceivers().stream().filter(item -> item.getReceiverRefId() != null).toList();
        if (selected.isEmpty()) {
            return;
        }
        List<AllocReceiverArchiveView> archives = receiverArchiveService.listByChannelMchNo(channelMchNo, product);
        for (var receiver : selected) {
            boolean bound = archives.stream().anyMatch(archive ->
                    receiver.getReceiverRefId().equals(archive.getId())
                    && AllocReceiverStatusEnum.BOUND.getCode().equals(archive.getStatus())
                    && Objects.equals(archive.getReceiverType(), receiver.getReceiverType())
                    && Objects.equals(archive.getReceiverAccount(), receiver.getReceiverAccount())
                    && Objects.toString(archive.getReceiverName(), "").trim()
                            .equals(Objects.toString(receiver.getReceiverName(), "").trim())
                    && (AllocReceiverTypeEnum.MERCHANT_ID.getCode().equals(archive.getReceiverType())
                        || archive.getChannelAppId() == null || archive.getChannelAppId().isBlank()
                        || Objects.equals(archive.getChannelAppId(), appId)));
            if (!bound) {
                // 已选接收方档案发生变化，请重新预览。
                throw new BizInfoException(CommonCode.FAIL_CODE, "pay.alloc.previewChanged");
            }
        }
    }

    /// 明细来源二选一校验(接收方列表 / 分账组)
    ///
    /// 同时指定会让"按组比例折算"与"手填金额"口径冲突, 同时为空则没有任何分账明细, 一律拒绝。
    private void validateReceiverOrGroup(AllocParam param) {
        boolean hasReceivers = this.hasReceivers(param);
        boolean hasGroupNo = this.hasGroupNo(param);
        if (hasReceivers && hasGroupNo) {
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "pay.error.alloc.receiverGroupConflict");
        }
        if (!hasReceivers && !hasGroupNo) {
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "pay.error.alloc.receiverGroupRequired");
        }
    }

    /// 是否携带接收方列表
    private boolean hasReceivers(AllocParam param) {
        return Objects.nonNull(param.getReceivers()) && !param.getReceivers().isEmpty();
    }

    /// 是否按分账组发起
    private boolean hasGroupNo(AllocParam param) {
        return Objects.nonNull(param.getGroupNo()) && !param.getGroupNo().isBlank();
    }

    /// 按组分账解析(手工路径返回 null)
    ///
    /// 组成员按比例折算金额, 组须属于订单的通道商户; 档案非已绑定/应用不一致/折算金额为零的成员会被剔除,
    /// 剔除后无可用成员由组服务抛 `pay.error.alloc.groupNoReceiverAvailable`。
    private AllocGroupAllocBo resolveGroupAlloc(AllocParam param, PayTrade trade, AllocatableContainer container,
                                                long available) {
        if (!this.hasGroupNo(param)) {
            return null;
        }
        AllocGroupAllocBo group = allocGroupService.resolveForAlloc(param.getGroupNo(), trade.getChannelMchNo(),
                container.getChannelAppId(), available);
        if (!Objects.equals(group.getGroup().getMchNo(), container.getMchNo())) {
            // 分账组必须归属于订单商户。
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.groupChannelMchMismatch");
        }
        return group;
    }

    /// 构建按分账组折算后的明细(落成员比例快照)
    private List<AllocDetail> buildGroupDetails(List<AllocGroupAllocItemBo> items, String allocNo) {
        List<AllocDetail> details = new ArrayList<>();
        for (AllocGroupAllocItemBo item : items) {
            AllocDetail detail = new AllocDetail()
                    .setAllocNo(allocNo)
                    .setReceiverType(item.getReceiverType())
                    .setReceiverAccount(item.getReceiverAccount())
                    .setReceiverName(item.getReceiverName())
                    .setAmount(item.getAmount())
                    .setRatio(item.getRatio())
                    .setResult(AllocDetailResultEnum.PENDING.getCode());
            details.add(detail);
        }
        return details;
    }

    /// 当前可分账额度(多次分账累计口径): 可退金额 − 已分累计 − 在途分账
    ///
    /// 可分账金额以可退金额(pay_trade.refundable_balance)为上限: 该字段以支付金额为初值,
    /// 退款发起即预占扣减(成功退款与在途退款均已扣除, 失败/关闭回滚), 故无需再单独累加在途退款单金额。
    /// 后续自动分账执行前也按本口径预估可分基数(判断"可分金额不足"), 故公开给编排层复用。
    public long resolveAllocatableAmount(PayTrade trade) {
        return resolveAllocatableAmount(trade, allocOrderManager.sumProcessingAmountByTradeNo(trade.getTradeNo()));
    }

    private long resolveAllocatableAmount(PayTrade trade, long processing) {
        long allocated = Objects.nonNull(trade.getAllocatedAmount()) ? trade.getAllocatedAmount() : 0L;
        // 存量交易可退金额为空时回退订单金额(与退款校验口径一致)
        long refundable = Objects.nonNull(trade.getRefundableBalance())
                ? trade.getRefundableBalance()
                : (Objects.nonNull(trade.getAmount()) ? trade.getAmount() : 0L);
        return refundable - allocated - processing;
    }

    /// 通道分账能力上限校验(属性由通道策略声明, 见 [AbsAllocStrategy])
    ///
    /// - 单次接收方条数: 超通道上限时通道侧整单拒绝, 发起前拦截
    /// - 支付成功后最小间隔: 微信无要求(0), 支付宝建议 30 秒, 抖音 60 秒; 未满间隔发起易被通道拒绝或延迟处理
    private void validateChannelLimits(PayTrade trade, int receiverCount, AbsAllocStrategy strategy) {
        int maxReceivers = strategy.getMaxReceiversPerRequest();
        if (receiverCount > maxReceivers) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.receiverCountExceed", maxReceivers);
        }
        int minDelaySeconds = strategy.getMinDelaySecondsAfterPay();
        if (minDelaySeconds <= 0) {
            return;
        }
        OffsetDateTime payTime = trade.getPayTime();
        if (Objects.isNull(payTime)) {
            // 支付成功时间缺失(存量/异常数据)无法判定间隔, 放行由通道侧兜底
            return;
        }
        if (Duration.between(payTime, OffsetDateTime.now()).getSeconds() < minDelaySeconds) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.minDelayNotReached", minDelaySeconds);
        }
    }

    /// 解析分账完结模式(未传默认 auto, 兼容存量单次分账语义)
    private AllocFinishModeEnum resolveFinishMode(AllocParam param) {
        String finishMode = param.getFinishMode();
        if (Objects.isNull(finishMode) || finishMode.isBlank()) {
            return AllocFinishModeEnum.AUTO;
        }
        try {
            return AllocFinishModeEnum.findByCode(finishMode.trim().toLowerCase(Locale.ROOT));
        } catch (StatusNotExistException e) {
            // 分账完结模式无效: {0}
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "pay.error.alloc.finishModeInvalid", finishMode);
        }
    }

    /// 构建分账主单(继承原支付通道快照)
    private AllocOrder buildAllocOrder(AllocParam param, PayTrade trade, AllocatableContainer container,
                                       String allocNo, String mchNo, AllocGroup allocGroup) {
        AllocOrder order = new AllocOrder()
                .setAllocNo(allocNo)
                .setBizAllocNo(param.getBizAllocNo())
                .setTradeNo(trade.getTradeNo())
                .setTradeType(trade.getTradeType())
                .setBizOrderNo(container.getBizOrderNo())
                .setOutOrderNo(trade.getOutOrderNo())
                .setTitle(param.getTitle())
                .setDescription(param.getDescription())
                .setOrderAmount(trade.getAmount())
                .setCurrency(CurrencyEnum.CNY.getCode())
                .setStatus(AllocOrderStatusEnum.PROCESSING.getCode())
                .setAllocType(AllocOrderTypeEnum.ALLOC.getCode())
                .setFinishMode(this.resolveFinishMode(param).getCode())
                .setChannel(trade.getChannel())
                .setProvider(trade.getProvider())
                .setProduct(container.getProduct())
                .setChannelMchNo(trade.getChannelMchNo())
                .setCapability(container.getCapability())
                .setChannelAppId(container.getChannelAppId())
                .setRequestChannelAppId(container.getRequestChannelAppId())
                .setSpAppId(container.getSpAppId())
                .setSubAppId(container.getSubAppId())
                .setGroupId(Objects.nonNull(allocGroup) ? allocGroup.getId() : null)
                .setNotifyUrl(param.getNotifyUrl())
                .setAttach(param.getAttach())
                .setAppId(container.getAppId());
        // 商户号独立赋值(父类 setter 返回 MchBaseEntity, 禁止链式)
        order.setMchNo(mchNo);
        return order;
    }

    /// 构建分账明细列表
    private List<AllocDetail> buildDetails(AllocParam param, String allocNo) {
        List<AllocDetail> details = new ArrayList<>();
        for (AllocParam.AllocReceiverParam rp : param.getReceivers()) {
            AllocDetail detail = new AllocDetail()
                    .setAllocNo(allocNo)
                    .setReceiverType(rp.getReceiverType())
                    .setReceiverAccount(rp.getReceiverAccount())
                    .setReceiverName(rp.getReceiverName())
                    .setAmount(rp.getAmount())
                    .setResult(AllocDetailResultEnum.PENDING.getCode());
            details.add(detail);
        }
        return details;
    }

    /// 注册延迟同步(发起返回处理中后, 多级延时投递 MQ)
    ///
    /// 参照 [cn.daxpay.open.payment.trade.transfer.runtime.service.TransferStartService#registerDelaySync]:
    /// 异步分账发起成功且仍有 pending 明细时调用, 失败仅告警由定时任务兜底。
    /// 各级别独立投递, 单级失败不影响后续级别。
    private void registerDelaySync(String allocNo) {
        for (int delaySeconds : DELAY_SYNC_SECONDS) {
            try {
                AllocSyncMessage message = new AllocSyncMessage().setAllocNo(allocNo);
                artemisTemplateService.sendDelay(PayArtemisConstants.ALLOC_SYNC_QUEUE,
                        JacksonUtil.toJson(message), delaySeconds);
            } catch (Exception e) {
                log.warn("注册分账延迟同步失败, 由定时任务兜底, allocNo={}, delay={}s", allocNo, delaySeconds, e);
            }
        }
    }
}
