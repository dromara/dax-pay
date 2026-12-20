package cn.daxpay.open.payment.trade.runtime.service.refund;

import cn.daxpay.open.payment.merchant.service.channel.UnsettledBusinessGuard;

import cn.daxpay.open.payment.trade.runtime.TradeCapabilities;
import cn.daxpay.open.payment.common.context.MerchantContextLoader;
import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.common.lock.TradeLockKeys;
import cn.daxpay.open.payment.route.service.runtime.PayRouteService;
import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.code.DaxPayErrorCode;
import cn.daxpay.open.platform.core.code.PayErrorCode;
import cn.daxpay.open.platform.core.exception.BizException;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.ChannelResultUnknownException;
import cn.daxpay.open.platform.core.exception.operation.OperationFailException;
import cn.daxpay.open.platform.common.i18n.util.BizErrorMessageUtil;
import cn.daxpay.open.platform.common.spring.util.WebServletUtil;
import cn.daxpay.open.platform.capability.sensitiveword.enums.SensitiveWordSceneEnum;
import cn.daxpay.open.platform.capability.sensitiveword.service.SensitiveWordCheckService;
import cn.daxpay.open.platform.core.util.TradeNoGenerateUtil;
import cn.daxpay.open.payment.trade.enums.PayFundStatusEnum;
import cn.daxpay.open.payment.trade.enums.PayTradeTypeEnum;
import cn.daxpay.open.payment.trade.enums.RefundOrderStatusEnum;
import cn.daxpay.open.payment.trade.alloc.dao.AllocOrderManager;
import cn.daxpay.open.payment.trade.alloc.enums.TradeAllocStatusEnum;
import cn.daxpay.open.payment.trade.alloc.param.AllocFinishParam;
import cn.daxpay.open.payment.trade.alloc.runtime.service.AllocFinishService;
import cn.daxpay.open.payment.strategy.PaymentStrategyFactory;
import cn.daxpay.open.payment.strategy.refund.AbsRefundStrategy;
import cn.daxpay.open.payment.trade.runtime.bo.RefundResultBo;
import cn.daxpay.open.payment.trade.runtime.service.lookup.PayTradeLookupService;
import cn.daxpay.open.payment.trade.order.dao.GatewayPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.NormalPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.RefundOrderManager;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.entity.GatewayPayOrder;
import cn.daxpay.open.payment.trade.order.entity.NormalPayOrder;
import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.runtime.param.RefundParam;
import cn.daxpay.open.platform.common.redis.lock.LockExecutor;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

/// # 退款服务
///
/// 退款编排: 查找原支付交易 → 加载原支付容器快照 → 创建退款策略 → 预占可退余额 → 创建退款单 → 调通道 → 终态结算。
/// 资金预占/成功/失败回滚委托 [RefundSettleService], 与同步/回调共用 trade 级锁。
/// 支持 [PayTradeTypeEnum#NORMAL] 与 [PayTradeTypeEnum#GATEWAY] 两种容器。
/// 通道/产品继承自原支付容器快照，不调用 [PayRouteService] 二次选路。
@Slf4j
@Service
@RequiredArgsConstructor
public class RefundService {
    private final UnsettledBusinessGuard unsettledBusinessGuard;

    private final PayTradeManager payTradeManager;
    private final NormalPayOrderManager payNormalOrderManager;
    private final GatewayPayOrderManager gatewayPayOrderManager;
    private final PayTradeLookupService payTradeLookupService;
    private final RefundOrderManager refundOrderManager;
    private final RefundSettleService refundSettleService;
    private final LockExecutor lockExecutor;
    private final MerchantContextLoader merchantContextLoader;
    private final PaymentContext paymentContext;
    private final SensitiveWordCheckService sensitiveWordCheckService;
    private final AllocOrderManager allocOrderManager;
    private final AllocFinishService allocFinishService;

    /// 自身注入: 使 @Transactional 方法经代理调用生效（锁内层事务模式）
    @Lazy
    private final RefundService self;

    /// 发起退款
    public RefundOrder refund(RefundParam param) {
        if (StrUtil.isBlank(param.getTradeNo()) && StrUtil.isBlank(param.getBizOrderNo())) {
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.orderNoRequired");
        }

        // 敏感词: 退款原因(开放 API 不走 Spring @Validated 注解注入, 编程式校验)
        sensitiveWordCheckService.assertClean(param.getReason(), SensitiveWordSceneEnum.REFUND_REASON);

        // 商户身份装载(运营端代发用 param.mchNo; 商户端/开放API已装载, MERCHANT 端忽略参数强制登录上下文)
        merchantContextLoader.initMch(param.getMchNo());
        String mchNo = paymentContext.getMchNo();

        // 商户退款幂等: 同 bizRefundNo 已有处理中单则直接返回(幂等), 已终态则拒绝重复退款
        // 维度 (mch_no, biz_refund_no): 与唯一约束 uk_refund_order_mch_biz 一致;
        // 运营端忽略租户, 须显式商户条件防跨商户同退款号串单
        RefundOrder existing = findExistingRefund(param, mchNo);
        if (Objects.nonNull(existing)) {
            return existing;
        }

        // 查找原支付交易(支持 normal / gateway)
        PayTrade trade = resolveTrade(param.getTradeNo(), param.getBizOrderNo(), mchNo);

        // 分布式锁: 预占与结算共用, 防止并发超退
        // 锁租期 60s 覆盖通道 HTTP 超时(40s), 等待 3s(并发退款排队而非立即失败)
        try {
            return lockExecutor.execute(
                    TradeLockKeys.refundTrade(trade.getTradeNo()),
                    TradeLockKeys.LONG_EXPIRE,
                    TradeLockKeys.LONG_WAIT,
                    () -> {
                        // 排队期间同号请求可能已建单并预占，先复核幂等，再校验余额或完结分账。
                        RefundOrder concurrent = findExistingRefund(param, mchNo);
                        if (Objects.nonNull(concurrent)) {
                            return concurrent;
                        }
                        PayTrade lockedTrade = payTradeManager.findById(trade.getId()).orElseThrow();
                        validateRefundable(lockedTrade, param.getAmount());
                        // 按 tradeType 加载原支付容器快照(非二次路由)，不支持退款时不得触发分账完结或预占
                        RefundOrderSnapshot snapshot = loadContainerSnapshot(lockedTrade);
                        TradeCapabilities.requireRefund(snapshot.getProduct());
                        // 分账感知校验: 在途分账拒绝 / 已分账且退款额超未分冻结额时先发起完结解冻(返回最新快照)
                        lockedTrade = this.prepareAllocBeforeRefund(lockedTrade, param.getAmount());

                        // 策略创建提到预占前: product 无退款策略时 fail-fast, 避免余额预扣后泄漏
                        AbsRefundStrategy strategy = PaymentStrategyFactory.createByProduct(
                                snapshot.getProduct(), AbsRefundStrategy.class);

                        // 预占余额 + 创建退款单（原子事务，经自身注入调用使代理生效）
                        RefundOrder refundOrder;
                        try {
                            refundOrder = self.reserveAndCreateRefundOrder(
                                    lockedTrade, param.getAmount(), snapshot, param);
                        } catch (DuplicateKeyException e) {
                            // DB 唯一约束兜底: 并发情况下锁外查重未命中, 子事务已回滚本次预占,
                            // 复用完整幂等参数校验与终态拦截(防同号不同参数或已终态单据被直接放行)
                            log.info("退款单唯一约束冲突, 按幂等规则校验已存在单: bizRefundNo={}", param.getBizRefundNo());
                            RefundOrder exist = refundOrderManager.findByBizRefundNoAndMch(param.getBizRefundNo(), mchNo)
                                    .orElseThrow(() -> e);
                            return this.handleExistingRefundOrder(exist, param, mchNo);
                        }

                        // 调用通道退款策略(事务外，避免长事务持有数据库连接)
                        RefundResultBo result;
                        try {
                            strategy.doBeforeRefund(refundOrder);
                            result = strategy.doRefund(refundOrder);
                        } catch (ChannelResultUnknownException e) {
                            // 通道结果未知(网络超时/连接异常等): 保持 PROGRESS(预占不回滚),
                            // 交由定时同步查单纠正, 避免误判 FAIL 后商户重试导致双扣
                            log.warn("通道退款结果未知, 保持处理中交由同步纠正: refundNo={}",
                                    refundOrder.getRefundNo(), e);
                            // 失败明细结构化留存 key/args, 查询时按请求语言重译
                            refundSettleService.applyProgressResult(
                                    refundOrder, null, null, null, BizErrorMessageUtil.resolveDetail(e));
                            throw e;
                        } catch (Exception e) {
                            log.error("通道退款失败, refundNo={}", refundOrder.getRefundNo(), e);
                            // 预占回滚 + 退款单 FAIL（独立补偿事务）, 失败明细结构化留存 key/args
                            refundSettleService.settleFailOrCloseUnderLock(
                                    refundOrder.getId(), false, null, null, null, BizErrorMessageUtil.resolveDetail(e));
                            throw e;
                        }

                        // 回写结果(SUCCESS 不二次扣; FAIL 回滚; PROGRESS 保持预占)
                        applyRefundResult(refundOrder, result);
                        return refundOrderManager.findById(refundOrder.getId()).orElse(refundOrder);
                    },
                    () -> new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.refund.processing")
            );
        } catch (BizInfoException e) {
            throw e;
        } catch (Exception e) {
            log.error("退款处理失败, tradeNo={}", param.getTradeNo(), e);
            // BizException 直接透传, 保留通道原始 messageKey 与错误码(由 RestExceptionHandler 按请求 locale 解析):
            // 尤其是"通道结果未知"须以原始语义透出(退款单实为 PROGRESS 等待同步), 报成"操作失败"会诱导商户重试;
            // 非 BizException(如网络异常)无 messageKey, 兜底包装; 写法对齐 [TransferStartService#start]
            if (e instanceof BizException biz) {
                throw biz;
            }
            // 退款: 退款处理失败
            throw new OperationFailException(CommonCode.FAIL_CODE, "pay.error.operateFailed");
        }
    }

    private RefundOrder findExistingRefund(RefundParam param, String mchNo) {
        if (StrUtil.isBlank(param.getBizRefundNo())) {
            return null;
        }
        return refundOrderManager.findByBizRefundNoAndMch(param.getBizRefundNo(), mchNo)
                .map(order -> handleExistingRefundOrder(order, param, mchNo))
                .orElse(null);
    }

    /// 已有退款单幂等处理: 参数一致性校验 + 仅处理中单据幂等返回, 终态单据拒绝重复退款
    ///
    /// 锁外查重、锁内复核与 [DuplicateKeyException] 兜底共用, 确保并发撞车路径与常规幂等路径口径一致。
    private RefundOrder handleExistingRefundOrder(RefundOrder exist, RefundParam param, String mchNo) {
        // 幂等命中参数校验: 同号重入须是同一笔退款, 否则视为退款号复用
        this.checkIdempotentRefundRequest(exist, param, mchNo);
        if (Objects.equals(exist.getStatus(), RefundOrderStatusEnum.PROGRESS.getCode())) {
            log.info("退款幂等命中: bizRefundNo={} 已有处理中退款单 {}",
                    param.getBizRefundNo(), exist.getRefundNo());
            return exist;
        }
        // 退款: 该商户退款号已存在, 请勿重复退款
        throw new BizInfoException(CommonErrorCode.REPETITIVE_OPERATION_ERROR,
                "pay.error.refund.duplicate");
    }

    /// 退款幂等命中参数校验: 同号重入须与首次退款的金额、原支付单一致
    ///
    /// 金额或原支付单不一致说明商户退款号被复用为另一笔退款, 若照旧返回原单,
    /// 商户会把「别人的退款」当成自己的退款结果(差额无人察觉), 故直接拒绝, 由商户更换退款号重新发起。
    /// 只比对双方都有的维度: 退款入参无支付方式/产品, 方式维度以「原支付单」体现。
    private void checkIdempotentRefundRequest(RefundOrder exist, RefundParam param, String mchNo) {
        // 金额校验: 部分退款场景金额是退款本身的核心参数
        if (Objects.nonNull(param.getAmount()) && Objects.nonNull(exist.getAmount())
                && !Objects.equals(param.getAmount(), exist.getAmount())) {
            // 退款: 该商户退款号已存在且退款金额不一致
            throw new BizInfoException(CommonErrorCode.REPETITIVE_OPERATION_ERROR,
                    "pay.error.refund.amountMismatch");
        }
        // 原支付单校验: 商户业务单号双方都有时直接比对(首次退款从原支付容器快照冗余)
        if (StrUtil.isNotBlank(param.getBizOrderNo()) && StrUtil.isNotBlank(exist.getBizOrderNo())
                && !Objects.equals(param.getBizOrderNo(), exist.getBizOrderNo())) {
            // 退款: 该商户退款号已存在但指向另一笔支付订单
            throw new BizInfoException(CommonErrorCode.REPETITIVE_OPERATION_ERROR,
                    "pay.error.refund.payOrderMismatch");
        }
        // 原支付单校验: 退款入参的 tradeNo 兼容资金交易号与容器单号两种形态,
        // 统一经单号解析器定位后再比对资金交易号, 避免容器单号直比误判
        if (StrUtil.isNotBlank(param.getTradeNo())) {
            PayTrade requested = resolveTrade(param.getTradeNo(), param.getBizOrderNo(), mchNo);
            if (!Objects.equals(requested.getTradeNo(), exist.getTradeNo())) {
                // 退款: 该商户退款号已存在但指向另一笔支付订单
                throw new BizInfoException(CommonErrorCode.REPETITIVE_OPERATION_ERROR,
                        "pay.error.refund.payOrderMismatch");
            }
        }
    }

    /// 解析原支付交易
    ///
    /// 单号解析统一委托 [PayTradeLookupService](与查单/同步/关单口径一致):
    /// tradeNo 兼容资金交易号与容器单号, bizOrderNo 匹配普通/网关两种容器, 归属校验由解析器完成。
    private PayTrade resolveTrade(String tradeNo, String bizOrderNo, String mchNo) {
        return payTradeLookupService.resolveTrade(mchNo, tradeNo, bizOrderNo, null);
    }

    /// 按 tradeType 从原支付容器加载退款建单快照(继承通道/产品, 不二次路由)
    private RefundOrderSnapshot loadContainerSnapshot(PayTrade trade) {
        // 预授权/代扣/合单等预留形态尚无容器表: 禁止按普通容器兜底(会按 containerId 误读)
        if (!Objects.equals(trade.getTradeType(), PayTradeTypeEnum.GATEWAY.getCode())
                && !Objects.equals(trade.getTradeType(), PayTradeTypeEnum.NORMAL.getCode())) {
            throw new BizInfoException(PayErrorCode.TRADE_STATUS_ERROR,
                    "pay.error.containerTypeUnsupported", trade.getTradeType());
        }
        if (Objects.equals(trade.getTradeType(), PayTradeTypeEnum.GATEWAY.getCode())) {
            GatewayPayOrder order = gatewayPayOrderManager.findById(trade.getContainerId())
                    .orElseThrow(() -> new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR, "pay.error.notExists"));
            if (StrUtil.isBlank(order.getProduct())) {
                throw new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR, "pay.error.refund.statusNotAllow", trade.getStatus());
            }
            return new RefundOrderSnapshot()
                    .setProduct(order.getProduct())
                    .setChannel(order.getChannel())
                    .setChannelMchNo(order.getChannelMchNo())
                    .setCapability(order.getCapability())
                    .setChannelAppId(order.getChannelAppId())
                    .setRequestChannelAppId(order.getRequestChannelAppId())
                    .setSpAppId(order.getSpAppId())
                    .setSubAppId(order.getSubAppId())
                    .setTitle(order.getTitle())
                    .setBizOrderNo(order.getBizOrderNo())
                    .setNotifyUrl(order.getNotifyUrl())
                    .setClientIp(order.getClientIp())
                    .setAttach(order.getAttach())
                    // 门店号: 继承原支付容器
                    .setStoreNo(order.getStoreNo());
        }
        // 默认普通支付
        NormalPayOrder order = payNormalOrderManager.findById(trade.getContainerId())
                .orElseThrow(() -> new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR, "pay.error.notExists"));
        if (StrUtil.isBlank(order.getProduct())) {
            throw new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR, "pay.error.refund.statusNotAllow", trade.getStatus());
        }
        return new RefundOrderSnapshot()
                .setProduct(order.getProduct())
                .setChannel(order.getChannel())
                .setChannelMchNo(order.getChannelMchNo())
                .setCapability(order.getCapability())
                .setChannelAppId(order.getChannelAppId())
                .setRequestChannelAppId(order.getRequestChannelAppId())
                .setSpAppId(order.getSpAppId())
                .setSubAppId(order.getSubAppId())
                .setTitle(order.getTitle())
                .setBizOrderNo(order.getBizOrderNo())
                .setNotifyUrl(order.getNotifyUrl())
                .setClientIp(order.getClientIp())
                .setAttach(order.getAttach())
                // 门店号: 继承原支付容器
                .setStoreNo(order.getStoreNo());
    }

    /// 校验交易可退: 状态须为 SUCCESS, 退款金额必须大于零且不能超过可退余额
    private void validateRefundable(PayTrade trade, Long refundAmount) {
        if (!Objects.equals(PayFundStatusEnum.SUCCESS.getCode(), trade.getStatus())) {
            throw new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR, "pay.error.refund.statusNotAllow", trade.getStatus());
        }
        // 退款金额必须大于零（防止零值/负值放行导致 refundableBalance 反增）
        if (Objects.isNull(refundAmount) || refundAmount <= 0) {
            throw new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR, "pay.error.refund.amountInvalid");
        }
        long refundable = Objects.isNull(trade.getRefundableBalance()) ? 0 : trade.getRefundableBalance();
        if (refundAmount > refundable) {
            throw new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR, "pay.error.refund.amountExceed");
        }
    }

    /// 退款前的分账感知校验(锁内调用)
    ///
    /// 规则:
    /// - 在途分账(交易标记 processing 或库中存在处理中的分账单/完结单) → 拒绝退款
    /// - 非分账订单 / 待分账(none) / 已完结(finished) → 直接放行, 走既有退款规则
    /// - 已分账未完结(allocated)且退款额未超未分冻结额 → 冻结资金足够出款, 直接放行
    /// - 已分账未完结且退款额超过未分冻结额 → 先发起完结解冻剩余资金, 完结同步成功才继续退款
    ///
    /// 只在锁内调用(不在锁外预检重复触发): 完结是资金动作, 须基于锁内最新分账状态判定, 且须串行化同单退款。
    ///
    /// @param trade 原支付交易(锁内最新快照)
    /// @param refundAmount 本次退款金额(调用方已通过 [#validateRefundable] 校验, 非空且大于零)
    /// @return 原支付最新快照(发起完结后必须用最新快照, 否则会把 alloc_status 覆盖回旧值)
    private PayTrade prepareAllocBeforeRefund(PayTrade trade, Long refundAmount) {
        String allocStatus = trade.getAllocStatus();
        // 非分账订单(alloc_status 为空): 无冻结资金, 不介入既有退款规则
        if (Objects.isNull(allocStatus) || allocStatus.isBlank()) {
            return trade;
        }
        // 在途拦截: 交易标记分账中, 或库中仍有处理中的分账单/完结单(容忍状态标记滞后)
        if (Objects.equals(allocStatus, TradeAllocStatusEnum.PROCESSING.getCode())
                || allocOrderManager.existsProcessingByTradeNoExcept(trade.getTradeNo(), null)) {
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.refund.allocProcessing");
        }
        // 仅"已分账未完结"存在未分冻结额口径; 待分账(none)/降级(unsupported)/已完结(finished) 直接放行。
        // none 不在此处完结: 资金整笔冻结未动, 退款走通道原有规则(微信/抖音从冻结资金退款), 避免多解冻一次
        if (!Objects.equals(allocStatus, TradeAllocStatusEnum.ALLOCATED.getCode())) {
            return trade;
        }
        // 未分冻结额 = 可退余额 − 已分账金额(可退余额发起退款即预占, 已含在途退款)
        long refundable = Objects.isNull(trade.getRefundableBalance()) ? 0L : trade.getRefundableBalance();
        long allocated = Objects.isNull(trade.getAllocatedAmount()) ? 0L : trade.getAllocatedAmount();
        long unfrozen = Math.max(0L, refundable - allocated);
        long amount = Objects.isNull(refundAmount) ? 0L : refundAmount;
        if (amount <= unfrozen) {
            // 退款额未超过未分冻结额: 冻结资金足够出款, 无需解冻
            return trade;
        }
        // 退款额超过未分冻结额: 先完结解冻剩余冻结资金, 再走退款
        this.finishAllocForRefund(trade);
        // 完结已发起: 回读最新快照, 仅同步完结(finished)才继续退款, 处理中/结果未知一律拒绝本次退款
        PayTrade latest = payTradeManager.findById(trade.getId()).orElse(trade);
        if (!TradeAllocStatusEnum.FINISHED.getCode().equals(latest.getAllocStatus())) {
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.refund.allocFinishProcessing");
        }
        validateRefundable(latest, refundAmount);
        return latest;
    }

    /// 退款前发起分账完结解冻(内部编排)
    ///
    /// 直接调用 [AllocFinishService#finishUnderTradeLock]: 退款内部编排不受商户分账操作权限约束,
    /// 能力关闭不应连带阻塞已冻结资金的解冻与退款; 订单归属校验仍由完结建单承担。
    /// 幂等键每次生成新单号: 完结失败回退 allocated 后允许再次触发, 固定单号会被完结幂等查重永久拒绝。
    private void finishAllocForRefund(PayTrade trade) {
        AllocFinishParam param = new AllocFinishParam()
                .setBizAllocNo(TradeNoGenerateUtil.alloc())
                .setTradeNo(trade.getTradeNo())
                .setDescription("退款前完结分账，解冻剩余冻结资金")
                // 商户号仅供完结链路留痕/校验, 上下文商户号由 refund 入口装载
                .setMchNo(trade.getMchNo());
        try {
            allocFinishService.finishUnderTradeLock(param, trade.getTradeNo());
        } catch (ChannelResultUnknownException e) {
            // 完结结果未知(网络超时/响应中断等): 完结单保持 processing 由延迟同步纠正, 本次退款直接拒绝
            log.warn("退款前分账完结结果未知, 本次退款拒绝: tradeNo={}", trade.getTradeNo(), e);
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.refund.allocFinishProcessing");
        } catch (BizException e) {
            // 完结被明确拒绝(通道不支持/并发在途/并发完结等): 按原支付最新分账状态给出准确提示
            PayTrade latest = payTradeManager.findById(trade.getId()).orElse(trade);
            if (Objects.equals(latest.getAllocStatus(), TradeAllocStatusEnum.PROCESSING.getCode())) {
                // 并发路径已在完结或分账中: 结果未定, 拒绝本次退款
                throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.refund.allocFinishProcessing");
            }
            if (TradeAllocStatusEnum.FINISHED.getCode().equals(latest.getAllocStatus())) {
                // 并发路径已完成完结: 资金已解冻, 继续退款流程
                log.info("退款前分账完结命中并发完成: tradeNo={}", trade.getTradeNo());
                return;
            }
            log.warn("退款前分账完结失败, 本次退款拒绝: tradeNo={}", trade.getTradeNo(), e);
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "pay.error.refund.allocFinishFailed", BizErrorMessageUtil.resolve(e));
        }
    }

    /// 预占余额 + 创建退款单（原子事务）
    ///
    /// 独立事务包裹预占与建单，防止 JVM 崩溃留孤儿预占（余额已扣但无退款单）。
    /// 通道调用须在事务外执行，失败时由调用方触发补偿回滚。
    /// 经 self 调用使事务代理生效（与 PayCallbackService 锁内层事务模式对齐）。
    @Transactional(rollbackFor = Exception.class)
    public RefundOrder reserveAndCreateRefundOrder(PayTrade trade, long amount,
                                                   RefundOrderSnapshot snapshot, RefundParam param) {
        refundSettleService.reserveBalanceUnderLock(trade, amount);
        RefundOrder refundOrder = buildRefundOrder(trade, snapshot, param);
        refundOrder.setStatus(RefundOrderStatusEnum.PROGRESS.getCode());
        // 并发情况下由 DB 唯一约束 (mch_no, biz_refund_no) 兜底: save 抛 DuplicateKeyException,
        // 子事务回滚本次预占, 由调用方 refund() 锁内 catch 后查询已存在单幂等返回
        unsettledBusinessGuard.lockForCreation(refundOrder.getMchNo(), refundOrder.getAppId(), refundOrder.getChannelMchNo());
        refundOrderManager.save(refundOrder);
        return refundOrder;
    }

    /// 构建退款订单(通道/产品/通知字段来自原支付容器快照)
    private RefundOrder buildRefundOrder(PayTrade trade, RefundOrderSnapshot snapshot, RefundParam param) {
        RefundOrder refundOrder = new RefundOrder();
        // setMchNo 继承自父类, 单独调用避免链式返回父类型
        refundOrder.setMchNo(trade.getMchNo());
        String refundNo = TradeNoGenerateUtil.refund();
        refundOrder.setAppId(trade.getAppId())
                .setRefundNo(refundNo)
                // 实际上送串默认 = 平台退款号; 特殊通道可在策略/结算中改写
                .setRelationOrderNo(refundNo)
                .setBizRefundNo(StrUtil.blankToDefault(param.getBizRefundNo(), TradeNoGenerateUtil.refund()))
                .setTradeNo(trade.getTradeNo())
                // 冗余原支付交易形态，列表/筛选免 JOIN pay_trade
                .setTradeType(trade.getTradeType())
                .setOutOrderNo(trade.getOutOrderNo())
                .setAmount(param.getAmount())
                .setOrderAmount(trade.getAmount())
                .setCurrency(trade.getCurrency())
                .setReason(param.getReason());
        refundOrder.setChannel(snapshot.getChannel())
                .setProduct(snapshot.getProduct())
                .setTitle(snapshot.getTitle())
                .setBizOrderNo(snapshot.getBizOrderNo())
                .setChannelMchNo(snapshot.getChannelMchNo())
                // capability 仅通道凭证组装用，管理端不展示
                .setCapability(snapshot.getCapability())
                .setChannelAppId(snapshot.getChannelAppId())
                .setRequestChannelAppId(snapshot.getRequestChannelAppId())
                .setSpAppId(snapshot.getSpAppId())
                .setSubAppId(snapshot.getSubAppId())
                // notifyUrl 语义: 商户出站通知地址, 通道回调 URL 由各通道 buildRefundNotifyUrl 生成
                .setNotifyUrl(snapshot.getNotifyUrl())
                .setAttach(snapshot.getAttach())
                // 门店号: 继承原支付容器, 禁止退款入参改写
                .setStoreNo(snapshot.getStoreNo());
        // 客户端IP: 优先取下单时留存的原订单IP, 为空则从当前HTTP请求兜底
        String refundClientIp = snapshot.getClientIp();
        if (StrUtil.isBlank(refundClientIp)) {
            refundClientIp = WebServletUtil.getClientIp();
        }
        refundOrder.setClientIp(refundClientIp);
        return refundOrder;
    }

    /// 回写退款结果: SUCCESS 仅改态; FAIL 回滚预占; PROGRESS 保持预占
    void applyRefundResult(RefundOrder refundOrder, RefundResultBo result) {
        if (Objects.isNull(result.getStatus())) {
            return;
        }
        if (Objects.equals(result.getStatus(), RefundOrderStatusEnum.SUCCESS)) {
            if (!result.matchesAmount(refundOrder.getAmount())) {
                // 金额不符保留预占和通道关联号，等待查单或人工核实。
                log.error("退款返回金额不符: refundNo={}, expected={}, actual={}",
                        refundOrder.getRefundNo(), refundOrder.getAmount(), result.getRefundAmount());
                var conflict = BizErrorMessageUtil.of("error.payment.callback.payAmountMismatch",
                        refundOrder.getAmount(), result.getRefundAmount());
                refundSettleService.applyProgressResult(refundOrder, null, result.getOutRefundNo(),
                        result.getRelationOrderNo(), conflict);
                return;
            }
            refundSettleService.settleSuccessUnderLock(
                    refundOrder.getId(), result.getFinishTime(),
                    result.getOutRefundNo(), result.getRelationOrderNo());
            return;
        }
        if (Objects.equals(result.getStatus(), RefundOrderStatusEnum.FAIL)
                || Objects.equals(result.getStatus(), RefundOrderStatusEnum.CLOSE)) {
            boolean close = Objects.equals(result.getStatus(), RefundOrderStatusEnum.CLOSE);
            // 通道结果自带失败态但无异常明细, 显式选 String 重载
            refundSettleService.settleFailOrCloseUnderLock(
                    refundOrder.getId(), close, result.getFinishTime(),
                    result.getOutRefundNo(), result.getRelationOrderNo(), (String) null);
            return;
        }
        // PROGRESS 等中间态: 补写通道退款号/关联号, 余额保持已预占
        refundSettleService.applyProgressResult(
                refundOrder, result.getFinishTime(),
                result.getOutRefundNo(), result.getRelationOrderNo(), (String) null);
    }
}
