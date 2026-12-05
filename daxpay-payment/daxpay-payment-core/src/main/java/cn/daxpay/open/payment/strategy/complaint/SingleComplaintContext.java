package cn.daxpay.open.payment.strategy.complaint;

import lombok.Data;
import lombok.experimental.Accessors;

/// # 单笔投诉同步上下文
///
/// 投诉回调与未完结单刷新按单笔投诉构建, 通道凭证由策略实现按
/// mchNo + channelMchNo + product 自行组装; 平台编码入参用于通道内校验。
@Data
@Accessors(chain = true)
public class SingleComplaintContext {

    /// 商户号
    private String mchNo;

    /// 渠道商户号
    private String channelMchNo;

    /// 支付产品形态码(凭证组装分流用, 直连/服务商/聚合通道各有取值)
    private String product;

    /// 投诉平台编码(wechat/alipay/douyin)
    private String platform;

    /// 通道投诉单号(微信 complaint_id / 支付宝 complain_event_id / 抖音 complaint_id)
    private String channelComplaintId;
}
