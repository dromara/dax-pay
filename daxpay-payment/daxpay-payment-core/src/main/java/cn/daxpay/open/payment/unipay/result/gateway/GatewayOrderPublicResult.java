package cn.daxpay.open.payment.unipay.result.gateway;

import cn.daxpay.open.payment.common.json.UnipayAmount;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;

/// # 网关订单公开结果(H5 侧)
///
/// C 端免签名端点 `GET /unipay/gateway/order` 的响应, 字段同 [GatewayOrderResult], 但不复用契约类:
/// 契约类的时间字段带北京时间注解([cn.daxpay.open.payment.common.json.UnipayTimeFormat]), 不带时区后缀,
/// 下发给 H5 会被非东八区设备按本地时区解读, 倒计时与过期判定随之偏移一个时区差。
/// 本类时间字段不带注解, 走全局序列化输出 UTC 秒精度 ISO 8601, 前端按用户时区展示。
///
/// 只服务 H5 侧调用面, 不进 SDK 契约与接口文档; 商户签名面的网关查单已并入 `/unipay/pay/query`
/// (统一返回 [cn.daxpay.open.payment.unipay.result.trade.pay.NormalPayOrderResult])，不再返回 [GatewayOrderResult]。
/// 金额保留 [UnipayAmount](覆盖全局的 Long → 字符串), 线上形态与契约类一致。
@Data
@Accessors(chain = true)
@Schema(title = "网关订单摘要(公开)")
public class GatewayOrderPublicResult {

    @Schema(description = "平台网关单号")
    private String orderNo;

    @Schema(description = "商户业务单号")
    private String bizOrderNo;

    @Schema(description = "网关类型")
    private String gatewayType;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "描述")
    private String description;

    @UnipayAmount
    @Schema(description = "金额(分)")
    private Long amount;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "业务状态")
    private String status;

    /// 过期时间(ISO-8601 传输; 前端按用户时区展示, 不得加契约时间注解)
    @Schema(description = "过期时间")
    private OffsetDateTime expiredTime;

    /// 支付成功时间(ISO-8601 传输; 前端按用户时区展示, 不得加契约时间注解)
    @Schema(description = "支付成功时间")
    private OffsetDateTime payTime;

    @Schema(description = "支付通道")
    private String channel;

    @Schema(description = "支付方式")
    private String method;

    @Schema(description = "支付产品")
    private String product;

    @Schema(description = "资金交易号")
    private String tradeNo;

    @Schema(description = "通道订单号")
    private String outOrderNo;

    @Schema(description = "资金状态")
    private String fundStatus;

    @Schema(description = "商户附加参数")
    private String attach;

    @Schema(description = "同步跳转地址")
    private String returnUrl;
}
