package cn.daxpay.open.payment.trade.runtime.service.callback;

import cn.daxpay.open.payment.common.exception.CallbackBusyException;
import cn.daxpay.open.payment.common.lock.TradeLockKeys;
import cn.daxpay.open.payment.trade.runtime.bo.RefundCallbackData;
import cn.daxpay.open.payment.trade.runtime.bo.RefundResultBo;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.payment.trade.enums.RefundOrderStatusEnum;
import cn.daxpay.open.payment.trade.order.dao.RefundOrderManager;
import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import cn.daxpay.open.payment.trade.runtime.service.refund.RefundSettleService;
import cn.daxpay.open.platform.common.redis.lock.LockExecutor;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.enums.pay.notice.CallbackStatusEnum;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Objects;

/// # 退款回调处理
///
/// 与 [PayCallbackService] 对称:支付回调用 tradeNo 反查支付单,
/// 退款回调用 refundNo / relationOrderNo / outRefundNo 反查退款单。
/// 成功/失败结算委托 [RefundSettleService](预占模型, 与发起/同步共用 trade 级锁)。
///
/// 回调数据通过函数参数显式传递([RefundCallbackData]),不依赖线程上下文。
@Slf4j
@Service
@RequiredArgsConstructor
public class RefundCallbackService {

    private final RefundOrderManager refundOrderManager;
    private final RefundSettleService refundSettleService;
    private final LockExecutor lockExecutor;

    /// 退款统一回调处理(锁外层, 无事务)
    ///
    /// 抢锁失败抛 [CallbackBusyException](本次回调未处理, 由通道重发); 退款单不存在等分支静默返回(不触发重试)。
    ///
    /// 本方法自身不写库: 查退款单只读, 终态判定只改入参 DTO(由回调适配器落库), 全部数据写入在
    /// [RefundSettleService] 的「锁外持锁 + 代理事务内层」方法内。所以这里不能加 @Transactional:
    /// 否则结算的内层事务会加入外层事务, 内层锁释放时外层尚未提交, 重新出现"锁释放早于事务提交"窗口
    /// (与 [PayCallbackService] 锁包事务模式的约束一致)。
    public void refundCallback(RefundCallbackData callbackData) {
        process(callbackData, null);
    }

    /// 仅按实际上送的退款关联号定位，校验回调路由归属。找不到或数据冲突时通知通道重试。
    public boolean refundByRelation(RefundCallbackData data, String mchNo, String channelMchNo, ProductEnum product) {
        if (StrUtil.hasBlank(data.getRelationOrderNo(), mchNo, channelMchNo) || product == null) {
            data.setCallbackStatus(CallbackStatusEnum.NOT_FOUND)
                    .setCallbackError("error.payment.callback.refundNotFound");
            return false;
        }
        process(data, new RefundScope(mchNo, channelMchNo, product));
        return data.getCallbackStatus() == CallbackStatusEnum.SUCCESS
                || data.getCallbackStatus() == CallbackStatusEnum.IGNORE;
    }

    private record RefundScope(String mchNo, String channelMchNo, ProductEnum product) {
        boolean matches(RefundOrder order) {
            return mchNo.equals(order.getMchNo()) && channelMchNo.equals(order.getChannelMchNo())
                    && product.getCode().equals(order.getProduct());
        }
    }

    private void process(RefundCallbackData callbackData, RefundScope scope) {
        String lockId = StrUtil.blankToDefault(callbackData.getRefundNo(),
                StrUtil.blankToDefault(callbackData.getRelationOrderNo(), callbackData.getOutRefundNo()));
        // 锁键统一挂 payment: 命名空间(历史为 callback:refund:, 收编时对齐)
        if (!lockExecutor.tryRun(TradeLockKeys.refundCallback(lockId), () -> {
            RefundOrder refundOrder = scope == null ? resolveRefundOrder(callbackData)
                    : refundOrderManager.findByRelationOrderNo(callbackData.getRelationOrderNo())
                            .filter(scope::matches).orElse(null);
            if (Objects.isNull(refundOrder)) {
                callbackData.setCallbackStatus(CallbackStatusEnum.NOT_FOUND)
                        .setCallbackError("error.payment.callback.refundNotFound");
                log.warn("退款回调: 退款订单不存在 refundNo={} relationOrderNo={} outRefundNo={}",
                        callbackData.getRefundNo(), callbackData.getRelationOrderNo(), callbackData.getOutRefundNo());
                return;
            }
            if (StrUtil.isNotBlank(callbackData.getRefundNo())
                    && !Objects.equals(callbackData.getRefundNo(), refundOrder.getRefundNo())
                    && !Objects.equals(callbackData.getRefundNo(), refundOrder.getRelationOrderNo())) {
                callbackData.setCallbackStatus(CallbackStatusEnum.EXCEPTION)
                        .setCallbackError("pay.error.refund.channelReferenceMismatch");
                return;
            }
            callbackData.setRefundNo(refundOrder.getRefundNo());
            boolean wechat = scope != null
                    && (scope.product() == ProductEnum.WECHAT_PAY || scope.product() == ProductEnum.WECHAT_ISV);
            settle(refundOrder, callbackData, wechat);
        })) {
            callbackData.setCallbackStatus(CallbackStatusEnum.IGNORE)
                    .setCallbackError("error.payment.callback.refundProcessing");
            log.warn("退款号: {} 回调正在处理中，本次回调未处理，等待通道重试", lockId);
            // 抢锁失败不能静默丢弃: 抛出让回调适配器应答通道处理失败, 由通道重发本次回调
            throw new CallbackBusyException();
        }
    }

    /// 反查退款单: refundNo → relationOrderNo → outRefundNo
    private RefundOrder resolveRefundOrder(RefundCallbackData callbackData) {
        if (StrUtil.isNotBlank(callbackData.getRefundNo())) {
            var byRefundNo = refundOrderManager.findByRefundNo(callbackData.getRefundNo());
            if (byRefundNo.isPresent()) {
                return byRefundNo.get();
            }
        }
        // 特殊通道仅回传变形上送串
        if (StrUtil.isNotBlank(callbackData.getRelationOrderNo())) {
            var byRelation = refundOrderManager.findByRelationOrderNo(callbackData.getRelationOrderNo());
            if (byRelation.isPresent()) {
                return byRelation.get();
            }
        }
        // 容错: 部分通道仅回传其内部退款号
        if (StrUtil.isNotBlank(callbackData.getOutRefundNo())) {
            return refundOrderManager.findByOutRefundNo(callbackData.getOutRefundNo()).orElse(null);
        }
        return null;
    }

    /// 回调非终态保持 PROGRESS，明确成功、失败或关闭才进入结算。
    private void settle(RefundOrder order, RefundCallbackData data, boolean wechat) {
        RefundOrderStatusEnum status;
        if (CallbackStatusEnum.SUCCESS.getCode().equals(data.getTradeStatus())) {
            status = RefundOrderStatusEnum.SUCCESS;
        } else if (CallbackStatusEnum.CLOSE.getCode().equals(data.getTradeStatus())) {
            status = RefundOrderStatusEnum.CLOSE;
        } else if (CallbackStatusEnum.FAIL.getCode().equals(data.getTradeStatus())) {
            status = RefundOrderStatusEnum.FAIL;
        } else {
            status = RefundOrderStatusEnum.PROGRESS;
        }
        var result = new RefundResultBo().setStatus(status)
                .setRefundAmount(data.getRefundAmount()).setOutRefundNo(data.getOutRefundNo())
                .setRelationOrderNo(data.getRelationOrderNo()).setFinishTime(data.getFinishTime())
                .setSyncErrorMsg(data.getTradeErrorMsg());
        try {
            // 保留非微信通道原有忽略无金额中间态的行为。
            if (status == RefundOrderStatusEnum.PROGRESS && !wechat && result.matchesAmount(order.getAmount())) {
                data.setCallbackStatus(CallbackStatusEnum.IGNORE)
                        .setCallbackError("error.payment.callback.refundNonFinalIgnore", data.getTradeErrorMsg());
                return;
            }
            boolean settled = refundSettleService.applyChannelResult(order, result);
            if (status == RefundOrderStatusEnum.PROGRESS) {
                data.setCallbackStatus(CallbackStatusEnum.IGNORE)
                        .setCallbackError("error.payment.callback.refundNonFinalIgnore", data.getTradeErrorMsg());
            } else if (!settled) {
                data.setCallbackStatus(CallbackStatusEnum.IGNORE)
                        .setCallbackError("error.payment.callback.refundAlreadyHandled");
            }
        } catch (BizInfoException e) {
            data.setCallbackStatus(CallbackStatusEnum.EXCEPTION)
                    .setCallbackError(e.resolveMessageKey(), e.getArgs());
            log.warn("退款回调需核实: refundNo={}, error={}", order.getRefundNo(), e.resolveMessageKey());
        }
    }
}
