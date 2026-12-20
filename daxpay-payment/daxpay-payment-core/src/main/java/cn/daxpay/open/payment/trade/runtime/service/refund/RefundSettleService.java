package cn.daxpay.open.payment.trade.runtime.service.refund;

import cn.daxpay.open.payment.common.lock.TradeLockKeys;
import cn.daxpay.open.payment.trade.enums.RefundOrderStatusEnum;
import cn.daxpay.open.payment.trade.runtime.bo.RefundResultBo;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.dao.RefundOrderManager;
import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.notice.service.TradeNoticeBridge;
import cn.daxpay.open.payment.trade.flow.service.FundFlowService;
import cn.daxpay.open.payment.trade.runtime.service.plugin.PayPluginAssistService;
import cn.daxpay.open.platform.common.i18n.util.BizErrorMessageUtil;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.code.DaxPayErrorCode;
import cn.daxpay.open.platform.common.redis.lock.LockExecutor;
import cn.daxpay.open.platform.core.enums.pay.notice.NoticeEventEnum;
import cn.daxpay.open.platform.core.exception.BizErrorException;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Objects;
import java.util.Set;

/// # 退款结算服务
///
/// 资金口径采用 **发起时预占可退余额**:
/// - 建单时从 [PayTrade#getRefundableBalance] 预扣
/// - SUCCESS 仅改退款单状态, **不再扣余额**
/// - FAIL/CLOSE 回滚预占金额
///
/// 发起 / 同步 / 回调三条入口共用, 以 trade 级锁保证幂等与并发安全。
/// 锁键: `payment:refund:trade:{tradeNo}`。
@Slf4j
@Service
@RequiredArgsConstructor
public class RefundSettleService {

    private final RefundOrderManager refundOrderManager;
    private final PayTradeManager payTradeManager;
    private final LockExecutor lockExecutor;
    private final PayPluginAssistService payPluginAssistService;
    private final TradeNoticeBridge tradeNoticeBridge;
    private final FundFlowService fundFlowService;

    /// 自身注入: 使 UnderLock 的 @Transactional 方法经代理调用生效(锁外层 + 事务内层),
    /// 消除"自行加锁路径下 this 调用导致事务失效"的隐患(同步路径无外层事务时尤为关键)
    @Lazy
    private final RefundSettleService self;

    /// 预占可退余额(调用方须已持有退款结算锁 [TradeLockKeys#refundTrade])
    @Transactional(rollbackFor = Exception.class)
    public void reserveBalanceUnderLock(PayTrade trade, long amount) {
        // 退款金额必须大于零（防止零值/负值放行导致 refundableBalance 反增）
        if (amount <= 0) {
            // 退款: 退款金额必须大于零
            throw new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR, "pay.error.refund.amountInvalid");
        }
        long balance = Objects.isNull(trade.getRefundableBalance()) ? 0 : trade.getRefundableBalance();
        if (amount > balance) {
            // 退款: 退款金额不能大于支付金额
            throw new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR, "pay.error.refund.amountExceed");
        }
        trade.setRefundableBalance(balance - amount);
        // 原支付并发变更时，PayTradeManager 会抛出异常阻止建单。
        payTradeManager.updateById(trade);
    }

    private static final String AMOUNT_CONFLICT = "error.payment.callback.payAmountMismatch";
    private static final String REF_CONFLICT = "pay.error.refund.channelReferenceMismatch";

    /// 在退款锁内以最新退款单核对所有通道结果，统一同步、回调和手动关闭的校验。
    public boolean applyChannelResult(RefundOrder order, RefundResultBo result) {
        return lockExecutor.execute(
                TradeLockKeys.refundTrade(order.getTradeNo()),
                () -> applyChannelResultUnderLock(order, result),
                () -> new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.refund.processing")
        );
    }

    /// 退款发起已持有同一把锁。变更由代理事务提交，金额冲突需先留证再报告。
    public boolean applyChannelResultUnderLock(RefundOrder order, RefundResultBo result) {
        RefundOrder latest = refundOrderManager.findById(order.getId())
                .orElseThrow(() -> new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR, "pay.error.refund.orderNotFound"));
        checkChannelRefs(latest, result.getOutRefundNo(), result.getRelationOrderNo());
        boolean progress = RefundOrderStatusEnum.PROGRESS.getCode().equals(latest.getStatus());
        if (!result.matchesAmount(latest.getAmount())) {
            var conflict = BizErrorMessageUtil.of(AMOUNT_CONFLICT, latest.getAmount(), result.getRefundAmount());
            if (progress) {
                self.applyProgressResult(latest, null, null, null, conflict);
            }
            throw new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR,
                    AMOUNT_CONFLICT, latest.getAmount(), result.getRefundAmount());
        }
        if (AMOUNT_CONFLICT.equals(latest.getErrorKey())
                && (result.getStatus() != RefundOrderStatusEnum.SUCCESS || result.getRefundAmount() == null)) {
            throw new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR, "pay.error.refund.amountConflictPending");
        }
        if (!progress) {
            if (result.getStatus() == RefundOrderStatusEnum.SUCCESS
                    && !RefundOrderStatusEnum.SUCCESS.getCode().equals(latest.getStatus())) {
                throw new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR,
                        "error.payment.callback.refundTerminalSuccess", latest.getStatus());
            }
            return false;
        }
        return switch (result.getStatus()) {
            case SUCCESS -> self.settleSuccessUnderLock(latest.getId(), result.getFinishTime(),
                    result.getOutRefundNo(), result.getRelationOrderNo());
            case FAIL, CLOSE -> self.settleFailOrCloseUnderLock(latest.getId(),
                    result.getStatus() == RefundOrderStatusEnum.CLOSE, result.getFinishTime(),
                    result.getOutRefundNo(), result.getRelationOrderNo(), result.getSyncErrorMsg());
            case PROGRESS -> {
                self.applyProgressResult(latest, result.getFinishTime(),
                        result.getOutRefundNo(), result.getRelationOrderNo(), result.getSyncErrorMsg());
                yield false;
            }
        };
    }

    /// 历史微信、抖音退款的上送号可能被保存为流水占位，只允许以真实流水替换。
    void checkChannelRefs(RefundOrder order, String outRefundNo, String relationOrderNo) {
        boolean audited = "wechat".equals(order.getChannel()) || "alipay".equals(order.getChannel());
        boolean placeholder = ("wechat".equals(order.getChannel()) || "douyin".equals(order.getChannel()))
                && Objects.equals(order.getOutRefundNo(), order.getRelationOrderNo());
        boolean changedOut = StrUtil.isNotBlank(outRefundNo) && !outRefundNo.equals(order.getOutRefundNo());
        boolean occupied = changedOut && audited && refundOrderManager.existsOtherChannelRefund(order, outRefundNo);
        if (occupied || (changedOut && StrUtil.isNotBlank(order.getOutRefundNo()) && !placeholder)
                || (StrUtil.isNotBlank(relationOrderNo) && StrUtil.isNotBlank(order.getRelationOrderNo())
                && !relationOrderNo.equals(order.getRelationOrderNo()))) {
            log.warn("退款关联号冲突: refundNo={}, outRefundNo={}, relationOrderNo={}",
                    order.getRefundNo(), outRefundNo, relationOrderNo);
            throw new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR, REF_CONFLICT);
        }
    }

    /// 退款成功结算(自行加锁)。返回 true 表示本次首次进入 SUCCESS。
    public boolean settleSuccess(Long refundOrderId, OffsetDateTime finishTime,
                                 String outRefundNo, String relationOrderNo) {
        RefundOrder boot = refundOrderManager.findById(refundOrderId)
                .orElseThrow(() -> new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR, "pay.error.refund.orderNotFound"));
        return lockExecutor.execute(
                TradeLockKeys.refundTrade(boot.getTradeNo()),
                () -> self.settleSuccessUnderLock(refundOrderId, finishTime, outRefundNo, relationOrderNo),
                () -> new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.refund.processing")
        );
    }

    /// 调用方已持有退款结算锁 [TradeLockKeys#refundTrade] 时使用。
    /// SUCCESS 不改可退余额(发起时已预占); 已 SUCCESS 幂等返回 false。
    @Transactional(rollbackFor = Exception.class)
    public boolean settleSuccessUnderLock(Long refundOrderId, OffsetDateTime finishTime,
                                          String outRefundNo, String relationOrderNo) {
        RefundOrder refundOrder = refundOrderManager.findById(refundOrderId)
                .orElseThrow(() -> new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR, "pay.error.refund.orderNotFound"));
        String oldStatus = refundOrder.getStatus();
        if (Objects.equals(oldStatus, RefundOrderStatusEnum.SUCCESS.getCode())) {
            log.info("退款成功结算幂等: refundNo={} 已是 SUCCESS", refundOrder.getRefundNo());
            return false;
        }
        // 失败/关闭等终态不可再成功
        if (Objects.equals(oldStatus, RefundOrderStatusEnum.FAIL.getCode())
                || Objects.equals(oldStatus, RefundOrderStatusEnum.CLOSE.getCode())) {
            log.warn("退款成功结算忽略: refundNo={} 已是终态 {}", refundOrder.getRefundNo(), oldStatus);
            return false;
        }

        applyChannelRefs(refundOrder, finishTime, outRefundNo, relationOrderNo);
        // 通道同步即时成功但响应无时间字段时(如盛付通退款接口无 refundTime) finishTime 为空,
        // 退款报表按 finish_time 过滤会漏单, 以结算时刻兜底作为事实完成时刻
        if (Objects.isNull(refundOrder.getFinishTime())) {
            refundOrder.setFinishTime(OffsetDateTime.now(ZoneOffset.UTC));
        }
        refundOrder.setStatus(RefundOrderStatusEnum.SUCCESS.getCode());
        // 成功终态同时清空结构化错误, 避免读时残留旧 error_key 覆盖已清空的 error_msg
        refundOrder.setErrorMsg(null);
        refundOrder.setErrorKey(null);
        refundOrder.setErrorArgs(null);
        // CAS: 仅 PROGRESS 可转 SUCCESS（锁内防御性兜底，与支付侧对称）
        boolean updated = refundOrderManager.casUpdateStatus(
                refundOrder, Set.of(RefundOrderStatusEnum.PROGRESS.getCode()));
        if (!updated) {
            log.info("退款成功结算CAS竞争失败: refundNo={} 状态已被其他线程改变",
                    refundOrder.getRefundNo());
            return false;
        }
        // 资金流水(退款支出, 幂等)
        fundFlowService.saveRefundFlow(refundOrder);
        // 商户出站通知(系统协议)
        tradeNoticeBridge.dispatchRefund(refundOrder, NoticeEventEnum.REFUND_SUCCESS);
        // 插件: 按原支付 tradeNo 回查资金单后广播退款成功
        payTradeManager.findByTradeNo(refundOrder.getTradeNo()).ifPresent(trade ->
                payPluginAssistService.refundSuccess(trade, refundOrder));
        return true;
    }

    /// 退款失败结算(自行加锁)。progress→fail 时回滚预占。
    ///
    /// 仅传原始文案(如通道回调/同步原文), 无结构化 key/args。
    public boolean settleFail(Long refundOrderId, OffsetDateTime finishTime,
                              String outRefundNo, String relationOrderNo, String errorMsg) {
        return settleFailOrClose(refundOrderId, false, finishTime, outRefundNo, relationOrderNo, errorMsg);
    }

    /// 退款失败结算(结构化错误明细)
    public boolean settleFail(Long refundOrderId, OffsetDateTime finishTime,
                              String outRefundNo, String relationOrderNo,
                              BizErrorMessageUtil.BizErrorDetail detail) {
        return settleFailOrClose(refundOrderId, false, finishTime, outRefundNo, relationOrderNo, detail);
    }

    /// 退款关闭结算(自行加锁)。progress→close 时回滚预占。
    ///
    /// 仅传原始文案, 无结构化 key/args。
    public boolean settleClose(Long refundOrderId, OffsetDateTime finishTime,
                               String outRefundNo, String relationOrderNo, String errorMsg) {
        return settleFailOrClose(refundOrderId, true, finishTime, outRefundNo, relationOrderNo, errorMsg);
    }

    /// 退款关闭结算(结构化错误明细)
    public boolean settleClose(Long refundOrderId, OffsetDateTime finishTime,
                               String outRefundNo, String relationOrderNo,
                               BizErrorMessageUtil.BizErrorDetail detail) {
        return settleFailOrClose(refundOrderId, true, finishTime, outRefundNo, relationOrderNo, detail);
    }

    /// 失败/关闭结算(自行加锁)
    ///
    /// 仅传原始文案, 无结构化 key/args。
    public boolean settleFailOrClose(Long refundOrderId, boolean close,
                                     OffsetDateTime finishTime, String outRefundNo,
                                     String relationOrderNo, String errorMsg) {
        return this.settleFailOrClose(refundOrderId, close, finishTime, outRefundNo, relationOrderNo,
                new BizErrorMessageUtil.BizErrorDetail(errorMsg, null, null));
    }

    /// 失败/关闭结算(自行加锁, 结构化错误明细)
    public boolean settleFailOrClose(Long refundOrderId, boolean close,
                                     OffsetDateTime finishTime, String outRefundNo,
                                     String relationOrderNo, BizErrorMessageUtil.BizErrorDetail detail) {
        RefundOrder boot = refundOrderManager.findById(refundOrderId)
                .orElseThrow(() -> new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR, "pay.error.refund.orderNotFound"));
        return lockExecutor.execute(
                TradeLockKeys.refundTrade(boot.getTradeNo()),
                () -> self.settleFailOrCloseUnderLock(refundOrderId, close, finishTime, outRefundNo, relationOrderNo, detail),
                () -> new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.refund.processing")
        );
    }

    /// 调用方已持有锁: progress→fail/close 并回滚预占。
    ///
    /// 仅传原始文案, 无结构化 key/args。
    @Transactional(rollbackFor = Exception.class)
    public boolean settleFailOrCloseUnderLock(Long refundOrderId, boolean close,
                                              OffsetDateTime finishTime, String outRefundNo,
                                              String relationOrderNo, String errorMsg) {
        return this.settleFailOrCloseUnderLock(refundOrderId, close, finishTime, outRefundNo, relationOrderNo,
                new BizErrorMessageUtil.BizErrorDetail(errorMsg, null, null));
    }

    /// 调用方已持有锁: progress→fail/close 并回滚预占(结构化错误明细)
    ///
    /// error_msg 落固定中文文案(按 500 截断), error_key/error_args 供查询时按请求语言重译。
    @Transactional(rollbackFor = Exception.class)
    public boolean settleFailOrCloseUnderLock(Long refundOrderId, boolean close,
                                              OffsetDateTime finishTime, String outRefundNo,
                                              String relationOrderNo, BizErrorMessageUtil.BizErrorDetail detail) {
        RefundOrder refundOrder = refundOrderManager.findById(refundOrderId)
                .orElseThrow(() -> new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR, "pay.error.refund.orderNotFound"));
        String oldStatus = refundOrder.getStatus();
        // 已成功不可改失败
        if (Objects.equals(oldStatus, RefundOrderStatusEnum.SUCCESS.getCode())) {
            log.warn("退款失败结算忽略: refundNo={} 已是 SUCCESS", refundOrder.getRefundNo());
            return false;
        }
        String target = close ? RefundOrderStatusEnum.CLOSE.getCode() : RefundOrderStatusEnum.FAIL.getCode();
        // 已是目标终态幂等
        if (Objects.equals(oldStatus, target)
                || Objects.equals(oldStatus, RefundOrderStatusEnum.FAIL.getCode())
                || Objects.equals(oldStatus, RefundOrderStatusEnum.CLOSE.getCode())) {
            log.info("退款失败/关闭结算幂等: refundNo={} status={}", refundOrder.getRefundNo(), oldStatus);
            return false;
        }

        if (AMOUNT_CONFLICT.equals(refundOrder.getErrorKey())) {
            throw new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR, "pay.error.refund.amountConflictPending");
        }
        checkChannelRefs(refundOrder, outRefundNo, relationOrderNo);
        // 先 CAS 改退款单状态, 成功后才回滚预占余额;
        // 若先回滚余额再 CAS, 一旦 CAS 失败(CAS 前事务未回滚)会导致"余额已回滚但状态仍 PROGRESS",
        // 定时同步再次进入将重复回滚余额造成超发
        applyChannelRefs(refundOrder, finishTime, outRefundNo, relationOrderNo);
        refundOrder.setStatus(target);
        if (Objects.nonNull(detail) && Objects.nonNull(detail.message())) {
            refundOrder.setErrorMsg(StrUtil.maxLength(detail.message(), 500));
            refundOrder.setErrorKey(detail.errorKey());
            refundOrder.setErrorArgs(detail.errorArgsJson());
        } else {
            refundOrder.setErrorMsg(null);
            refundOrder.setErrorKey(null);
            refundOrder.setErrorArgs(null);
        }
        // CAS: 仅 PROGRESS 可转 FAIL/CLOSE（锁内防御性兜底）
        boolean updated = refundOrderManager.casUpdateStatus(
                refundOrder, Set.of(RefundOrderStatusEnum.PROGRESS.getCode()));
        if (!updated) {
            // CAS 失败: 状态已被其他线程改为终态, 抛异常回滚事务(含 applyChannelRefs 的内存改动),
            // restoreBalance 尚未执行, 无超发风险; 不抛异常会导致事务正常提交留下不一致
            throw new BizErrorException(CommonErrorCode.SYSTEM_ERROR,
                    "pay.error.refund.casConflict", refundOrder.getRefundNo());
        }
        // CAS 成功后才回滚预占金额(progress → 终态)
        if (Objects.equals(oldStatus, RefundOrderStatusEnum.PROGRESS.getCode())) {
            restoreBalance(refundOrder);
        }
        // 商户出站通知: 关闭终态发 refund.close；失败终态发 refund.fail
        if (close) {
            tradeNoticeBridge.dispatchRefund(refundOrder, NoticeEventEnum.REFUND_CLOSE);
        } else {
            tradeNoticeBridge.dispatchRefund(refundOrder, NoticeEventEnum.REFUND_FAIL);
        }
        // 插件: 失败/关闭广播
        payTradeManager.findByTradeNo(refundOrder.getTradeNo()).ifPresent(trade ->
                payPluginAssistService.refundClose(trade, refundOrder));
        return true;
    }

    /// 非终态回写(如 PROGRESS 补 outRefundNo / relationOrderNo)。不触碰可退余额。
    ///
    /// 仅传原始文案, 无结构化 key/args。
    @Transactional(rollbackFor = Exception.class)
    public void applyProgressResult(RefundOrder refundOrder, OffsetDateTime finishTime,
                                    String outRefundNo, String relationOrderNo, String errorMsg) {
        this.applyProgressResult(refundOrder, finishTime, outRefundNo, relationOrderNo,
                new BizErrorMessageUtil.BizErrorDetail(errorMsg, null, null));
    }

    /// 非终态回写(结构化错误明细)。不触碰可退余额。
    @Transactional(rollbackFor = Exception.class)
    public void applyProgressResult(RefundOrder refundOrder, OffsetDateTime finishTime,
                                    String outRefundNo, String relationOrderNo,
                                    BizErrorMessageUtil.BizErrorDetail detail) {
        // 仅非终态可更新
        String status = refundOrder.getStatus();
        if (Objects.equals(status, RefundOrderStatusEnum.SUCCESS.getCode())
                || Objects.equals(status, RefundOrderStatusEnum.FAIL.getCode())
                || Objects.equals(status, RefundOrderStatusEnum.CLOSE.getCode())) {
            return;
        }
        // 查询或上送返回的其他处理中原因不得覆盖已经确认的金额冲突。
        if (AMOUNT_CONFLICT.equals(refundOrder.getErrorKey())
                && (detail == null || !AMOUNT_CONFLICT.equals(detail.errorKey()))) {
            return;
        }
        applyChannelRefs(refundOrder, finishTime, outRefundNo, relationOrderNo);
        refundOrder.setStatus(RefundOrderStatusEnum.PROGRESS.getCode());
        if (Objects.nonNull(detail) && Objects.nonNull(detail.message())) {
            refundOrder.setErrorMsg(StrUtil.maxLength(detail.message(), 500));
            refundOrder.setErrorKey(detail.errorKey());
            refundOrder.setErrorArgs(detail.errorArgsJson());
        } else {
            refundOrder.setErrorMsg(null);
            refundOrder.setErrorKey(null);
            refundOrder.setErrorArgs(null);
        }
        // CAS: 仅非终态(PROGRESS)可回写（防御性兜底）
        refundOrderManager.casUpdateStatus(
                refundOrder, Set.of(RefundOrderStatusEnum.PROGRESS.getCode()));
    }

    /// 回写通道关联号/完成时间
    private void applyChannelRefs(RefundOrder refundOrder, OffsetDateTime finishTime,
                                  String outRefundNo, String relationOrderNo) {
        if (Objects.nonNull(finishTime)) {
            refundOrder.setFinishTime(finishTime);
        }
        if (StrUtil.isNotBlank(outRefundNo)) {
            refundOrder.setOutRefundNo(outRefundNo);
        }
        if (StrUtil.isNotBlank(relationOrderNo)) {
            refundOrder.setRelationOrderNo(relationOrderNo);
        }
    }

    /// 回滚预占金额到原支付 Trade
    private void restoreBalance(RefundOrder refundOrder) {
        PayTrade trade = payTradeManager.findByTradeNo(refundOrder.getTradeNo())
                .orElseThrow(() -> new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR, "pay.error.notExists"));
        long balance = Objects.isNull(trade.getRefundableBalance()) ? 0 : trade.getRefundableBalance();
        long amount = Objects.isNull(refundOrder.getAmount()) ? 0 : refundOrder.getAmount();
        trade.setRefundableBalance(balance + amount);
        // 余额回补未命中时，PayTradeManager 抛出的异常会连同退款单状态一起回滚。
        payTradeManager.updateById(trade);
        log.info("退款预占回滚: refundNo={}, amount={}, newBalance={}",
                refundOrder.getRefundNo(), amount, trade.getRefundableBalance());
    }
}
