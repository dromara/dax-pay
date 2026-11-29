package cn.daxpay.open.channel.wechat.client.resp;

import lombok.Data;
import lombok.experimental.Accessors;

/// # 微信投诉通知地址响应(子应用 → 主应用)
///
/// 与子应用 dax-pay-channel-one 的 `WechatComplaintNotifyUrlResp` 镜像, 字段对齐。
@Data
@Accessors(chain = true)
public class WechatComplaintNotifyUrlResp {

    /// 商户号
    private String mchid;

    /// 投诉通知回调地址
    private String url;
}
