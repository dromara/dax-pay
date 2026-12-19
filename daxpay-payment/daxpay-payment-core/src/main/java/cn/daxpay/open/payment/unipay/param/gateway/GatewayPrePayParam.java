package cn.daxpay.open.payment.unipay.param.gateway;

import cn.daxpay.open.payment.common.json.UnipayTimeFormat;
import cn.daxpay.open.payment.trade.enums.GatewayPayTypeEnum;
import cn.daxpay.open.payment.unipay.param.MerchantPaymentCommonParam;
import cn.daxpay.open.payment.unipay.param.trade.pay.GoodsDetail;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.OffsetDateTime;
import java.util.List;

/// # 网关预下单参数
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(title = "网关预下单参数")
public class GatewayPrePayParam extends MerchantPaymentCommonParam {

    @Schema(description = "商户订单号")
    @NotBlank(message = "{validation.field.bizOrderNo.notBlank}")
    @Size(max = 100, message = "{validation.field.bizOrderNo.size}")
    private String bizOrderNo;

    @Schema(description = "支付标题")
    @NotBlank(message = "{validation.field.title.notBlank}")
    @Size(max = 100, message = "{validation.field.title.size}")
    private String title;

    @Schema(description = "支付描述")
    @Size(max = 50, message = "{validation.field.description.size}")
    private String description;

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

    /// @see GatewayPayTypeEnum
    @Schema(description = "网关支付类型 cashier/aggregate")
    @NotBlank(message = "{validation.field.gatewayPayType.notBlank}")
    @Size(max = 32, message = "{validation.field.gatewayPayType.size}")
    private String gatewayPayType;

    /// 支付产品编码(可选): 预下单时显式声明后按该产品校验商户封禁; 不传则由收银台/聚合支付阶段路由解析
    /// @see cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum
    @Schema(description = "支付产品编码(可选)")
    @Size(max = 32, message = "{validation.field.product.size}")
    private String product;

    /// 异步通知地址(仅允许 http/https 绝对地址, 实际发送前另有通知地址安全守卫校验地址族)
    @Schema(description = "异步通知地址")
    @Size(max = 200, message = "{validation.field.notifyUrl.size}")
    @Pattern(regexp = "(?i)^$|^https?://.+$", message = "{validation.field.notifyUrl.pattern}")
    private String notifyUrl;

    /// 同步跳转地址，支付完毕后用户浏览器返回到该地址
    /// 仅允许 http/https 绝对地址, 防止被当作开放重定向跳板(空串按未传处理)
    @Schema(description = "同步跳转地址")
    @Size(max = 200, message = "{validation.field.returnUrl.size}")
    @Pattern(regexp = "(?i)^$|^https?://.+$", message = "{validation.field.returnUrl.pattern}")
    private String returnUrl;

    @Schema(description = "商户附加参数")
    @Size(max = 500, message = "{validation.field.attach.size}")
    private String attach;

    /// 支付扩展参数（JSON 格式，通道特有的长尾参数；与 [NormalPayParam#extraParam] 对齐）
    @Schema(description = "支付扩展参数")
    @Size(max = 2048, message = "{validation.field.extraParam.size}")
    private String extraParam;

    @Schema(description = "过期时间(北京时间)")
    @JsonFormat(pattern = UnipayTimeFormat.PATTERN, timezone = UnipayTimeFormat.ZONE)
    private OffsetDateTime expiredTime;

    /// 门店号（线下经营归属，可空；对应 mch_store_info.store_no）
    @Schema(description = "门店号")
    @Size(max = 64, message = "{validation.field.storeNo.size}")
    private String storeNo;

    /// 订单商品明细(嵌套字段校验与列表长度同 [cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam#goodsDetail])
    @Valid
    @Size(max = 50, message = "{validation.field.goodsDetail.size}")
    @Schema(description = "商品明细")
    private List<GoodsDetail> goodsDetail;

    /// 是否分账订单(传 true 后资金冻结, 仅可通过发起分账拆分)
    @Schema(description = "是否分账订单")
    private Boolean allocation;

    /// 显式指定的通道应用，省略时仍按原配置解析
    @Size(max = 128, message = "{validation.field.channelAppId.size}")
    private String channelAppId;
}
