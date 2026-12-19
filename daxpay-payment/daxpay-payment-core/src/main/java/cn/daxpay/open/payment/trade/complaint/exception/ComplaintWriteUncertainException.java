package cn.daxpay.open.payment.trade.complaint.exception;

/// 已向通道提交写请求，暂时无法确定执行结果
public class ComplaintWriteUncertainException extends RuntimeException {

    public ComplaintWriteUncertainException(Throwable cause) {
        super(cause);
    }
}
