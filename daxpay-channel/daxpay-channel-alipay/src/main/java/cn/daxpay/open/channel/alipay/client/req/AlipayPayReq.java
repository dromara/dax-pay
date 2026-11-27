package cn.daxpay.open.channel.alipay.client.req;

import cn.daxpay.open.channel.alipay.client.credential.AlipaySdkCredential;
import cn.daxpay.open.channel.alipay.client.enums.AlipayPayMethod;
import cn.daxpay.open.payment.unipay.param.trade.pay.GoodsDetail;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.List;

/// # 支付宝通道支付请求
///
/// 与子应用 dax-pay-channel-one 的 `AlipayPayReq` 镜像, 经声明式 HTTP 客户端 [cn.daxpay.open.channel.alipay.client.AlipayChannelClient] 序列化传输, 字段对齐。
@Data
public class AlipayPayReq {
    /// 商户订单号(主应用支付交易号, 作为支付宝 out_trade_no)
    private String outTradeNo;
    /// 订单金额(单位: 分)
    private Long amount;
    /// 订单标题
    private String subject;
    /// 订单描述(对应支付宝 body)
    private String body;
    /// 支付方式
    private AlipayPayMethod method;
    /// 订单过期时间
    private OffsetDateTime expireTime;
    /// 异步通知地址
    private String notifyUrl;
    /// 同步跳转地址(仅 PC/WAP 网页支付生效)
    /// 支付完成后用户浏览器被带回此地址, 由主应用拼为平台 H5 结果页
    /// {paymentGatewayBaseUrl}/pay-result/{tradeNo}, 透传给子应用
    private String returnUrl;
    /// 付款码(BARCODE 付款码支付必填)
    private String authCode;
    /// 买家标识(JSAPI 小程序支付必填; 2088 开头为支付宝用户ID, 否则视为小程序 openid)
    private String openId;
    /// 小程序应用ID(对应支付宝 op_app_id, JSAPI 支付必填)
    /// 指最终唤起收银台支付所在的小程序应用ID; 为空时子应用直接拒绝下单并返回明确错误,
    /// 避免报文缺参交由支付宝网关报"op_app_id不能为空"而难以定位
    private String opAppId;
    /// 是否分账订单(透传支付宝 royalty_freeze=true 冻结分账资金)
    private Boolean allocation;
    /// 商品明细(子应用映射为支付宝 goods_detail; 金额由分转元)
    private List<GoodsDetail> goodsDetail;
    /// 通道调用凭证
    private AlipaySdkCredential credential;
}
