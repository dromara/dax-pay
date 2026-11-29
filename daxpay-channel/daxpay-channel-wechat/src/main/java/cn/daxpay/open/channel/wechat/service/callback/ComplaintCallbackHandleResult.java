package cn.daxpay.open.channel.wechat.service.callback;

import lombok.Data;
import lombok.experimental.Accessors;

/// # 投诉回调处理结果
///
/// 微信 v3 以 HTTP 状态码判定是否重发: 验签/解密失败返回非 2xx 触发重试,
/// 成功或重复通知返回 2xx 结束投递。
@Data
@Accessors(chain = true)
public class ComplaintCallbackHandleResult {

    /// 是否应答成功
    private boolean success;

    /// 失败原因
    private String errorMsg;

    /// 成功
    public static ComplaintCallbackHandleResult ok() {
        return new ComplaintCallbackHandleResult().setSuccess(true);
    }

    /// 失败(非 2xx, 触发微信重试)
    public static ComplaintCallbackHandleResult fail(String errorMsg) {
        return new ComplaintCallbackHandleResult().setSuccess(false).setErrorMsg(errorMsg);
    }
}
