package cn.daxpay.open.payment.unipay.param.trade.pay;

import cn.daxpay.open.payment.unipay.param.MerchantPaymentCommonParam;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

/// # 支付关闭参数
///
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(title = "支付关闭参数")
public class NormalPayCloseParam extends MerchantPaymentCommonParam {

    /// 平台支付订单号(tradeNo)或网关订单号(orderNo), 优先按 tradeNo 查, 未命中按网关 orderNo 反查
    @Schema(description = "订单号")
    @Size(max = 100, message = "{validation.field.orderNo.size}")
    private String orderNo;

    /// 商户订单号, 支持普通支付与网关支付两种容器, 先普通容器再网关容器查询
    @Schema(description = "商户订单号")
    @Size(max = 100, message = "{validation.field.bizOrderNo.size}")
    private String bizOrderNo;

    /// 是否使用撤销方式进行订单关闭, 只有部分支付通道的支付方式才可以使用,
    /// 如果支付订单不支持撤销, 这个参数将不会生效
    ///
    /// 必须使用包装类型 [Boolean], 不能回退为原始 `boolean`: 开放 API 验签是「报文反序列化为 bean →
    /// 重新序列化 → 计算待签串」, 原始类型无论客户端是否传值都会让待签串恒出现 `useCancel=false`,
    /// 客户端不传该字段时双方待签串不一致, 必然验签失败。
    /// 包装类型在客户端不传时为 null, 待签串构造([cn.daxpay.open.payment.common.util.JsonSignStrUtil])
    /// 跳过 null 字段, 与客户端签名时的字段集一致。
    /// 空值语义: null 与 false 等价, 均按关单(非撤销)处理。
    @Schema(description = "是否使用撤销方式进行订单关闭, 不传按 false 处理")
    private Boolean useCancel;
}

