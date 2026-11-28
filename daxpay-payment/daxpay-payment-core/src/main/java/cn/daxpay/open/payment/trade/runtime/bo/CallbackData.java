package cn.daxpay.open.payment.trade.runtime.bo;

import cn.daxpay.open.platform.common.i18n.util.BizErrorMessageUtil;
import cn.daxpay.open.platform.core.enums.pay.channel.PayProviderEnum;
import cn.daxpay.open.platform.core.enums.pay.notice.CallbackStatusEnum;
import cn.daxpay.open.platform.core.enums.pay.pay.PayStatusEnum;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;

/// # 回调数据(函数传参,非线程上下文)
///
/// 通道回调解析后的结果数据,由回调入口创建并显式传递给回调处理服务。
/// 不挂 ThreadLocal:它是"流程数据流"而非"线程身份",避免线程池复用时的脏数据残留。
@Data
@Accessors(chain = true)
public class CallbackData {

    /// 回调数据内容
    private Map<String, ?> callbackData = new HashMap<>();

    /// 交易号
    private String tradeNo;

    /// 通道交易号
    private String outTradeNo;

    /// 交易状态
    /// @see PayStatusEnum 支付状态
    private String tradeStatus;

    /// 交易错误信息
    private String tradeErrorMsg;

    /// 回调金额(最小货币单位)
    ///
    /// 通道回调报文解析出的订单金额, 由主应用与订单金额比对(不等时不确认成功, 转异常订单人工核实);
    /// 通道报文未携带金额时保持 null, 不做比对
    private Long amount;

    /// 完成时间(UTC)
    private OffsetDateTime finishTime;

    /// 付款用户标识（支付宝 user_id、微信 openid 等；事后风控补录）
    private String buyerId;

    /// 实际付款钱包（聚合支付一码多付语义：通道回调带回的实付钱包，如 wechat/alipay/union_pay）
    ///
    /// 仅聚合类通道会填：下单渠道与实付钱包分离，回调成功后按此回填订单/资金凭证的 provider
    /// （provider 用于按付款钱包维度看资金）；分钱包通道与未携带该字段的通道保持 null，无覆盖语义。
    private PayProviderEnum provider;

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
    public CallbackData setCallbackError(String errorKey, Object... args) {
        BizErrorMessageUtil.BizErrorDetail detail = BizErrorMessageUtil.of(errorKey, args);
        this.callbackErrorMsg = detail.message();
        this.callbackErrorKey = detail.errorKey();
        this.callbackErrorArgs = detail.errorArgsJson();
        return this;
    }
}
