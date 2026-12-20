package cn.daxpay.open.payment.trade.runtime.service.refund;

import cn.daxpay.open.payment.trade.runtime.TradeCapabilities;
import cn.daxpay.open.platform.core.code.DaxPayErrorCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.payment.trade.enums.RefundOrderStatusEnum;
import cn.daxpay.open.payment.strategy.PaymentStrategyFactory;
import cn.daxpay.open.payment.strategy.refund.AbsSyncRefundStrategy;
import cn.daxpay.open.payment.trade.runtime.bo.RefundResultBo;
import cn.daxpay.open.payment.trade.order.dao.RefundOrderManager;
import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Objects;

/// # 退款同步服务
///
/// 查询通道网关方的退款最终状态, 回写退款单。
/// 成功/失败结算委托 [RefundSettleService](预占模型: SUCCESS 不二次扣, FAIL/CLOSE 回滚)。
@Slf4j
@Service
@RequiredArgsConstructor
public class RefundSyncService {

    private final RefundOrderManager refundOrderManager;
    private final RefundSettleService refundSettleService;

    /// 退款同步(传入退款单ID)
    public RefundOrder syncById(Long refundOrderId) {
        RefundOrder refundOrder = refundOrderManager.findById(refundOrderId)
                .orElseThrow(() -> new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR, "pay.error.refund.orderNotFound"));
        return this.sync(refundOrder);
    }

    /// 退款同步
    public RefundOrder sync(RefundOrder refundOrder) {
        // 终态不重复同步
        if (Objects.equals(refundOrder.getStatus(), RefundOrderStatusEnum.SUCCESS.getCode())
                || Objects.equals(refundOrder.getStatus(), RefundOrderStatusEnum.FAIL.getCode())
                || Objects.equals(refundOrder.getStatus(), RefundOrderStatusEnum.CLOSE.getCode())) {
            return refundOrder;
        }

        // 调用通道退款同步策略
        TradeCapabilities.requireRefundQuery(refundOrder.getProduct());
        AbsSyncRefundStrategy strategy = PaymentStrategyFactory.createByProduct(
                refundOrder.getProduct(), AbsSyncRefundStrategy.class);
        RefundResultBo result = strategy.doSync(refundOrder);

        // 同步失败(通道未返回明确结果)
        if (!result.isSyncSuccess() || Objects.isNull(result.getStatus())) {
            log.warn("退款同步未获取明确结果, refundNo={}, error={}", refundOrder.getRefundNo(), result.getSyncErrorMsg());
            return refundOrder;
        }

        if (Objects.equals(result.getStatus(), RefundOrderStatusEnum.SUCCESS)) {
            if (!result.matchesAmount(refundOrder.getAmount())) {
                log.error("退款查询金额不符，保留预占: refundNo={}, expected={}, actual={}",
                        refundOrder.getRefundNo(), refundOrder.getAmount(), result.getRefundAmount());
                return refundOrder;
            }
            refundSettleService.settleSuccess(
                    refundOrder.getId(), result.getFinishTime(),
                    result.getOutRefundNo(), result.getRelationOrderNo());
        } else if (Objects.equals(result.getStatus(), RefundOrderStatusEnum.FAIL)) {
            refundSettleService.settleFail(
                    refundOrder.getId(), result.getFinishTime(),
                    result.getOutRefundNo(), result.getRelationOrderNo(), result.getSyncErrorMsg());
        } else if (Objects.equals(result.getStatus(), RefundOrderStatusEnum.CLOSE)) {
            refundSettleService.settleClose(
                    refundOrder.getId(), result.getFinishTime(),
                    result.getOutRefundNo(), result.getRelationOrderNo(), result.getSyncErrorMsg());
        } else {
            // PROGRESS: 补写字段, 不改余额
            refundSettleService.applyProgressResult(
                    refundOrder, result.getFinishTime(),
                    result.getOutRefundNo(), result.getRelationOrderNo(), result.getSyncErrorMsg());
        }
        return refundOrderManager.findById(refundOrder.getId()).orElse(refundOrder);
    }

    /// 手动关闭前只接受明确终态，通道仍在处理时不得释放额度。
    public RefundResultBo queryForManualClose(RefundOrder order) {
        RefundResultBo result = queryChannel(order);
        if (!result.isSyncSuccess() || result.getStatus() == null) {
            // 通道查单失败，无法确认状态，拒绝关闭。
            throw new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR, "pay.error.refund.closeChannelQueryFailed");
        }
        if (result.getStatus() == RefundOrderStatusEnum.SUCCESS) {
            if (!result.matchesAmount(order.getAmount())) {
                // 通道回传金额不一致，需要人工核实。
                throw new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR,
                        "error.payment.callback.payAmountMismatch", order.getAmount(), result.getRefundAmount());
            }
        } else if (result.getStatus() != RefundOrderStatusEnum.FAIL && result.getStatus() != RefundOrderStatusEnum.CLOSE) {
            // 退款处理中，请勿重复操作。
            throw new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR, "pay.error.refund.processing");
        }
        return result;
    }

    /// 仅查询通道退款状态, 不结算/不落流水
    ///
    /// 供 manualClose 等场景在关闭前确认通道真实状态, 避免误关已成功的退款导致平台双重支出
    /// (通道已退款 + 本地关闭回滚余额 → 商户可再次退款 → 平台双重支出)。
    /// 调用方须自行判断 [RefundResultBo#isSyncSuccess] 与 [RefundResultBo#getStatus]。
    public RefundResultBo queryChannel(RefundOrder refundOrder) {
        TradeCapabilities.requireRefundQuery(refundOrder.getProduct());
        AbsSyncRefundStrategy strategy = PaymentStrategyFactory.createByProduct(
                refundOrder.getProduct(), AbsSyncRefundStrategy.class);
        return strategy.doSync(refundOrder);
    }
}
