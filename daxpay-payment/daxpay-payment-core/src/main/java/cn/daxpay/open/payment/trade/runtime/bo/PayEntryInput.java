package cn.daxpay.open.payment.trade.runtime.bo;

/// # 支付入口内部输入
///
/// 承载「服务端入口产生、不来自公网」的支付输入, 与对外契约
/// [cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam] 严格分离:
/// 后者只允许商户可传字段, 本类只允许服务端入口(码牌/商户收银台/易支付)构造。
///
/// **禁止**将本类用于 `@RequestBody` 或任何公网反序列化入口。
///
/// @param source 交易来源, 空则由建单环节兜底为 [cn.daxpay.open.platform.core.enums.pay.trade.TradeSourceEnum#MCH_API]
/// @param qrCode 码牌编码(仅码牌入口), 落普通订单容器供来源审计/详情展示
public record PayEntryInput(String source, String qrCode) {

    /// 无内部输入: 商户 API 直连下单
    public static final PayEntryInput EMPTY = new PayEntryInput(null, null);
}
