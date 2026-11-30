package cn.daxpay.open.payment.trade.complaint.exception;

import cn.daxpay.open.payment.trade.complaint.enums.ComplaintApiScopeEnum;
import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import lombok.Getter;

/// # 投诉通道限流异常
///
/// 通道返回限流(微信 429 / FREQUENCY_LIMIT_EXCEED)时由通道客户端抛出,
/// 同步编排据此写 Redis 冷却并做指数退避; 运营端回复/完结场景直接以友好文案提示。
@Getter
public class ComplaintRateLimitException extends BizInfoException {

    /// 限流接口范围(列表/详情/反馈)
    private final ComplaintApiScopeEnum scope;

    public ComplaintRateLimitException(ComplaintApiScopeEnum scope) {
        super(CommonCode.FAIL_CODE, "pay.error.complaint.channelRateLimited");
        this.scope = scope;
    }

    public ComplaintRateLimitException(ComplaintApiScopeEnum scope, Throwable cause) {
        this(scope);
        initCause(cause);
    }
}
