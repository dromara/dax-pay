package cn.daxpay.open.payment.trade.runtime.bo;

import cn.daxpay.open.platform.common.i18n.util.BizErrorMessageUtil;
import cn.daxpay.open.platform.core.enums.pay.notice.CallbackStatusEnum;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;

/// # 退款回调数据(函数传参,非线程上下文)
///
/// 通道退款回调解析后的结果数据,由退款回调入口创建并显式传递给 [RefundCallbackService]。
/// 与 [CallbackData] 对称:支付回调用 tradeNo 反查支付单,退款回调用 refundNo/relationOrderNo 反查退款单。
/// 不挂 ThreadLocal,避免线程池复用时的脏数据残留。
@Data
@Accessors(chain = true)
public class RefundCallbackData {

    /// 回调数据内容(原始解析结果,供日志/溯源)
    private Map<String, ?> callbackData = new HashMap<>();

    /// 平台退款号(对应通道 out_request_no,反查退款单)
    private String refundNo;

    /// 实际上送通道的商户退款关联号(特殊通道变形号, 回调容错反查)
    private String relationOrderNo;

    /// 通道退款流水号(三方通道返回的退款流水号)
    private String outRefundNo;

    /// 通道返回的本次退款金额(分)，缺失时不作金额断言
    private Long refundAmount;

    /// 退款交易状态(抽象态, success 表示退款成功)
    /// @see CallbackStatusEnum
    private String tradeStatus;

    /// 退款交易错误信息
    private String tradeErrorMsg;

    /// 退款完成时间(UTC)
    private OffsetDateTime finishTime;

    /// 回调信息错误信息(固定中文文案, 供无词条/历史版本兜底)
    private String callbackErrorMsg;

    /// 回调处理错误消息 key(i18n, 落回调记录后查询时按请求语言重译)
    private String callbackErrorKey;

    /// 回调处理错误消息参数(JSON 数组文本)
    private String callbackErrorArgs;

    /// 回调处理状态
    /// @see CallbackStatusEnum
    private CallbackStatusEnum callbackStatus = CallbackStatusEnum.SUCCESS;

    /// 记录回调处理错误: 固定中文文案落 [callbackErrorMsg], 同时保留 i18n key/参数供查询时按请求语言重译
    ///
    /// 与 [BizErrorMessageUtil.BizErrorDetail] 落库口径一致; 通道返回原文(tradeErrorMsg)不走这里, 保持原文不翻译。
    public RefundCallbackData setCallbackError(String errorKey, Object... args) {
        BizErrorMessageUtil.BizErrorDetail detail = BizErrorMessageUtil.of(errorKey, args);
        this.callbackErrorMsg = detail.message();
        this.callbackErrorKey = detail.errorKey();
        this.callbackErrorArgs = detail.errorArgsJson();
        return this;
    }
}
