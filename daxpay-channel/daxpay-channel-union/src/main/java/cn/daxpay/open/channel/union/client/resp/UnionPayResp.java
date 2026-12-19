package cn.daxpay.open.channel.union.client.resp;

import cn.daxpay.open.channel.union.client.enums.UnionPayBodyType;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 云闪付通道支付响应
@Data
@Accessors(chain = true)
public class UnionPayResp {

    /// 商户订单号(回显)
    private String outTradeNo;

    /// 支付内容(主扫: qrNo 二维码内容; H5: 跳转 HTML form)
    private String payBody;

    /// 支付内容类型
    private UnionPayBodyType payBodyType;

    /// 被扫同步结果，SUCCESS 或 PROGRESS。主扫、H5 和旧版通道响应为空。
    private String tradeStatus;

    /// 银联原交易查询凭证，成功后用于退款、关单。
    private String queryId;
}
