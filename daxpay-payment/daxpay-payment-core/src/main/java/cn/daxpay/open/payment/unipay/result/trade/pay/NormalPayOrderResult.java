package cn.daxpay.open.payment.unipay.result.trade.pay;

import cn.daxpay.open.payment.common.json.UnipayAmount;
import cn.daxpay.open.payment.common.json.UnipayTimeFormat;
import cn.daxpay.open.platform.core.enums.pay.channel.*;
import cn.daxpay.open.platform.core.enums.pay.pay.*;
import cn.daxpay.open.platform.core.enums.pay.trade.*;
import cn.daxpay.open.platform.core.enums.pay.notice.*;
import cn.daxpay.open.platform.core.enums.unipay.PayLimitPayEnum;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;

/// # 支付订单(统一出参)
///
/// 普通支付单与网关支付单共用同一出参, 通过 `tradeType` 区分来源;
/// `status` 为对外统一状态([PayStatusEnum]),
/// `fundStatus`/`containerStatus` 为内部原始态, 供排查使用。
@Data
@Accessors(chain = true)
@Schema(title = "支付订单")
public class NormalPayOrderResult {

    /// 商户订单号
    @Schema(description = "商户订单号")
    private String bizOrderNo;

    /// 平台业务单号(容器 orderNo)
    @Schema(description = "平台订单号")
    private String orderNo;

    /// 资金交易号(tradeNo)
    @Schema(description = "资金交易号")
    private String tradeNo;

    /// 交易形态: normal-普通支付 / gateway-网关支付
    @Schema(description = "支付订单类型")
    private String tradeType;

    /// 网关支付类型(仅网关单: cashier-统一收银台 / aggregate-聚合扫码)
    /// @see cn.daxpay.open.payment.trade.enums.GatewayPayTypeEnum
    @Schema(description = "网关支付类型")
    private String gatewayType;

    /// 通道系统交易号
    @Schema(description = "通道支付订单号")
    private String outOrderNo;

    /// 标题
    @Schema(description = "标题")
    private String title;

    /// 描述
    @Schema(description = "描述")
    private String description;

    /// 支付通道
    /// @see ChannelEnum
    @Schema(description = "支付通道")
    private String channel;

    /// 支付方式
    @Schema(description = "支付方式")
    private String method;

    /// 支付产品
    @Schema(description = "支付产品")
    private String product;

    /// 限制用户支付类型, 目前支持限制信用卡
    /// @see PayLimitPayEnum
    @Schema(description = "限制用户支付类型")
    private String limitPay;

    /// 金额（分，最小货币单位）
    @UnipayAmount
    @Schema(description = "金额(分)")
    private Long amount;

    /// 币种(ISO 4217 三位字母代码, 如 cny/usd/jpy)
    /// @see CurrencyEnum
    @Schema(description = "币种(ISO 4217)")
    private String currency;

    /// 实收金额（分，最小货币单位）
    @UnipayAmount
    @Schema(description = "实收金额(分)")
    private Long realAmount;

    /// 可退款余额（分，最小货币单位）
    @UnipayAmount
    @Schema(description = "可退款余额(分)")
    private Long refundableBalance;

    /// 支付状态(对外统一枚举, 值域 wait/progress/success/fail/close/cancel/timeout)
    /// @see PayStatusEnum
    @Schema(description = "支付状态")
    private String status;

    /// 资金态原始编码(PayFundStatusEnum: init/processing/success/fail/close/cancel),
    /// 排查用; 网关未支付时为空
    @Schema(description = "资金态原始编码")
    private String fundStatus;

    /// 容器业务态原始编码(普通单 NormalPayOrderStatusEnum / 网关单 GatewayOrderStatusEnum)
    @Schema(description = "容器业务态原始编码")
    private String containerStatus;

    /// 退款状态
    /// @see PayRefundStatusEnum
    @Schema(description = "退款状态")
    private String refundStatus;

    /// 支付渠道 微信/支付宝/银联
    /// @see PayProviderEnum
    @Schema(description = "支付渠道")
    private String provider;

    /// 创建时间
    @Schema(description = "创建时间(北京时间)")
    @JsonFormat(pattern = UnipayTimeFormat.PATTERN, timezone = UnipayTimeFormat.ZONE)
    private OffsetDateTime createTime;

    /// 支付时间
    @Schema(description = "支付时间(北京时间)")
    @JsonFormat(pattern = UnipayTimeFormat.PATTERN, timezone = UnipayTimeFormat.ZONE)
    private OffsetDateTime payTime;

    /// 关闭时间
    @Schema(description = "关闭时间(北京时间)")
    @JsonFormat(pattern = UnipayTimeFormat.PATTERN, timezone = UnipayTimeFormat.ZONE)
    private OffsetDateTime closeTime;

    /// 过期时间
    @Schema(description = "过期时间(北京时间)")
    @JsonFormat(pattern = UnipayTimeFormat.PATTERN, timezone = UnipayTimeFormat.ZONE)
    private OffsetDateTime expiredTime;

    /// 终端设备编码
    @Schema(description = "终端设备编码")
    private String terminalNo;

    /// 通道侧终端号(支付时按绑定关系解析落库, 未解析到为空)
    @Schema(description = "通道侧终端号")
    private String outTerminalNo;

    /// 门店号（线下经营归属，可空）
    @Schema(description = "门店号")
    private String storeNo;

    /// 付款用户ID
    @Schema(description = "付款用户ID")
    private String buyerId;

    /// 商户扩展参数,回调时会原样返回
    @Schema(description = "商户扩展参数")
    private String attach;

    /// 错误信息
    @Schema(description = "错误信息")
    private String errorMsg;

    /// 网关回跳地址(仅网关单)
    @Schema(description = "网关回跳地址")
    private String returnUrl;
}

