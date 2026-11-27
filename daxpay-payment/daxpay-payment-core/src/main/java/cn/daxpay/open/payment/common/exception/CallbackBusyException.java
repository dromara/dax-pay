package cn.daxpay.open.payment.common.exception;

import cn.daxpay.open.platform.core.code.DaxPayErrorCode;
import cn.daxpay.open.platform.core.exception.PayFailureException;

/// # 回调并发处理中异常
///
/// 同一交易/退款/转账的通道回调抢锁失败(已有回调、同步或关单正在持锁处理)时抛出。
/// 回调适配器据此应答通道"处理失败"以触发通道重发: 静默应答成功会让本次回调被丢弃,
/// 而通道不再重发, 订单只能等定时同步兜底。
///
/// @see cn.daxpay.open.payment.trade.runtime.service.callback.PayCallbackService
/// @see cn.daxpay.open.payment.trade.runtime.service.callback.RefundCallbackService
/// @see cn.daxpay.open.payment.trade.transfer.runtime.service.TransferCallbackService
public class CallbackBusyException extends PayFailureException {

    /// 使用固定文案(回调正在处理中, 请稍后重试)
    public CallbackBusyException() {
        super(DaxPayErrorCode.UNCLASSIFIED_ERROR, "pay.error.callback.busy");
    }
}
