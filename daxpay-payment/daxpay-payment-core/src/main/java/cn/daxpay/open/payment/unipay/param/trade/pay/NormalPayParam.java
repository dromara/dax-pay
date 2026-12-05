package cn.daxpay.open.payment.unipay.param.trade.pay;

import cn.daxpay.open.payment.common.json.UnipayTimeFormat;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.enums.pay.channel.PayMethodEnum;
import cn.daxpay.open.payment.unipay.param.MerchantPaymentCommonParam;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.OffsetDateTime;
import java.util.List;

/// # 普通支付下单参数
///
/// 本类仅含商户可传字段(对外契约), 服务端入口信息(交易来源/码牌编码等)走
/// [cn.daxpay.open.payment.trade.runtime.bo.PayEntryInput], 禁止回加内部字段。
///
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(title = "支付参数")
public class NormalPayParam extends MerchantPaymentCommonParam {

    // ===== 业务核心 =====

    /// 商户订单号
    @Schema(description = "商户订单号")
    @NotBlank(message = "{validation.field.bizOrderNo.notBlank}")
    @Size(max = 100, message = "{validation.field.bizOrderNo.size}")
    private String bizOrderNo;

    /// 支付标题
    @Schema(description = "支付标题")
    @NotBlank(message = "{validation.field.title.notBlank}")
    @Size(max = 100, message = "{validation.field.title.size}")
    private String title;

    /// 支付描述
    @Schema(description = "支付描述")
    @Size(max = 50, message = "{validation.field.description.size}")
    private String description;

    /// 支付金额（分，最小货币单位）
    @Schema(description = "支付金额(分)")
    @NotNull(message = "{validation.field.amount.notNull}")
    @Min(value = 1, message = "{validation.field.amount.min}")
    @Max(value = 9999999999L, message = "{validation.field.amount.max}")
    private Long amount;

    /// 币种(ISO 4217 三位字母代码, 如 cny/usd/jpy/eur/hkd/gbp)
    /// 可空, 缺省 cny(人民币); 国际通道(Stripe 等)按商户配置或订单参数透传
    /// @see cn.daxpay.open.platform.core.enums.pay.channel.CurrencyEnum
    @Schema(description = "币种(ISO 4217, 缺省 cny)")
    @Size(max = 8, message = "{validation.field.currency.size}")
    private String currency;

    // ===== 支付路由 =====

    /// 支付产品编码，为空时由通道路由引擎自动选择
    /// @see ProductEnum
    @Schema(description = "支付产品编码")
    @Size(max = 32, message = "{validation.field.product.size}")
    private String product;

    /// 支付方式编码
    /// - 路由模式: 一般必填; 被扫场景可空, 有 authCode 时由平台按前缀识别回填分钱包 method
    /// - 付款码自动识别: 显式置 autoBarcode=true 时本字段必须留空; 也可直接传 `auto_barcode`(平台虚拟方式)
    /// - 直接指定(已传 channelMchNo+capability): 可空, 由 PayRouteService 按能力反推回填
    /// - 聚合扫码: 传 `aggregate_pay_qrcode` 走通道原生聚合码主扫, 不消费 authCode
    /// @see PayMethodEnum
    @Schema(description = "支付方式编码(跟随通道路由时一般必填; 被扫可仅传authCode; 直接指定可空)")
    @Size(max = 32, message = "{validation.field.method.size}")
    private String method;

    /// 支付能力编码：跟随通道路由时由路由引擎回填；直接指定(已传 channelMchNo)时作为输入参与校验
    /// @see cn.daxpay.open.platform.core.enums.pay.channel.PayCapabilityEnum
    @Schema(description = "支付能力编码")
    @Size(max = 32, message = "{validation.field.capability.size}")
    private String capability;

    // ===== 通道专属参数（策略层校验）=====

    /// 用户标识 OpenId（微信 jsapi/mini 场景必填）
    @Size(max = 128, message = "{validation.field.openId.size}")
    @Schema(description = "用户标识OpenId")
    private String openId;

    /// 通道应用 AppId（微信 wxAppId 等）；非空则强制使用（微信应用未登记时按透传处理，支付宝/抖音须已登记），空则按 capability 路由解析
    @Size(max = 128, message = "{validation.field.channelAppId.size}")
    @Schema(description = "通道应用AppId")
    private String channelAppId;

    /// 付款码（被扫支付必填）
    @Size(max = 128, message = "{validation.field.authCode.size}")
    @Schema(description = "付款码")
    private String authCode;

    /// 付款码自动识别：置 true 时不传 method，由平台按付款码前缀识别为分钱包付款码方式
    /// 仅跟随通道路由可用，不可与具体 method / channelMchNo 同时指定；为空按 false 处理
    /// （method 留空 + 有 authCode 时仍按历史行为隐式识别，本字段用于显式声明并可获得更准确的参数提示）
    @Schema(description = "付款码自动识别(true 时 method 留空, 由平台按前缀识别)")
    private Boolean autoBarcode;

    /// 限制支付类型列表，如限制信用卡(元素限长与单值字段一致)
    /// 当前版本仅落库回显, 未透传通道(no_credit 实际不生效)
    /// @see cn.daxpay.open.platform.core.enums.unipay.PayLimitPayEnum
    @Schema(description = "限制支付类型")
    @Size(max = 10, message = "{validation.field.limitPay.size}")
    private List<@Size(max = 32, message = "{validation.field.limitPay.itemSize}") String> limitPay;

    /// 支付扩展参数（JSON 格式，通道特有的长尾参数）
    /// 当前版本仅落库, 通道侧未读取
    @Schema(description = "支付扩展参数")
    @Size(max = 2048, message = "{validation.field.extraParam.size}")
    private String extraParam;

    /// 订单商品明细列表
    /// 传给支付渠道（支付宝 goods_detail / 微信 detail.goods_detail），
    /// 用于单品营销、电子发票等场景
    @Valid
    @Size(max = 50, message = "{validation.field.goodsDetail.size}")
    @Schema(description = "订单商品明细列表")
    private List<GoodsDetail> goodsDetail;

    // ===== 通知回调 =====

    /// 异步通知地址(仅允许 http/https 绝对地址, 实际发送前另有通知地址安全守卫校验地址族)
    @Schema(description = "异步通知地址")
    @Size(max = 200, message = "{validation.field.notifyUrl.size}")
    @Pattern(regexp = "(?i)^$|^https?://.+$", message = "{validation.field.notifyUrl.pattern}")
    private String notifyUrl;

    /// 同步跳转地址，支付完毕后用户浏览器返回到该地址
    /// 仅允许 http/https 绝对地址, 防止被当作开放重定向跳板(空串按未传处理)
    @Schema(description = "同步通知URL")
    @Size(max = 200, message = "{validation.field.returnUrl.size}")
    @Pattern(regexp = "(?i)^$|^https?://.+$", message = "{validation.field.returnUrl.pattern}")
    private String returnUrl;

    /// 商户扩展参数，回调时会原样返回
    @Schema(description = "商户扩展参数")
    @Size(max = 500, message = "{validation.field.attach.size}")
    private String attach;

    // ===== 时间 =====

    /// 过期时间（北京时间，格式 yyyy-MM-dd HH:mm:ss，空则默认 30 分钟）
    /// 注: 序列化按 unipay 契约输出北京时间(@JsonFormat 生效); 反序列化仍由全局
    /// DaxpayOffsetDateTimeDeserializer 处理(宽松兼容 ISO 带偏移与北京时间字面量)
    @Schema(description = "过期时间(北京时间，yyyy-MM-dd HH:mm:ss)")
    @JsonFormat(pattern = UnipayTimeFormat.PATTERN, timezone = UnipayTimeFormat.ZONE)
    private OffsetDateTime expiredTime;

    // ===== 终端信息（线下场景选填）=====

    /// 终端信息（线下 POS/收银台场景）
    @Valid
    @Schema(description = "终端信息")
    private TerminalInfo terminal;

    /// 是否分账订单(下单时透传通道分账标识, 如支付宝 royalty_freeze / 微信 profit_sharing / 抖音 split_info)
    /// 传 true 后该笔订单资金将被冻结, 仅可通过发起分账进行拆分。
    @Schema(description = "是否分账订单")
    private Boolean allocation;

}
