package cn.daxpay.open.platform.core.enums.pay.pay;

import lombok.AllArgsConstructor;
import lombok.Getter;

/// # 支付订单关闭类型
///
/// 字典值 close_type
@Getter
@AllArgsConstructor
public enum CloseTypeEnum {

    /// 关闭
    CLOSE("close", PayStatusEnum.CLOSE),
    /// 撤销
    CANCEL("cancel", PayStatusEnum.CANCEL),
    /// 超时关闭(资金态与 CLOSE 等价, 容器态置 EXPIRED, 区分关闭原因)
    TIMEOUT("timeout", PayStatusEnum.CLOSE),
    /// 仅在平台关闭，未向上游发出关单或撤销请求
    LOCAL_CLOSE("local_close", PayStatusEnum.CLOSE),
    LOCAL_CANCEL("local_cancel", PayStatusEnum.CANCEL),
    LOCAL_TIMEOUT("local_timeout", PayStatusEnum.CLOSE),
    ;

    private final String code;
    private final PayStatusEnum payStatus;
}
