package cn.daxpay.open.channel.wechat.client.req;

import cn.daxpay.open.channel.wechat.client.credential.WechatSdkCredential;
import lombok.Data;

/// # 微信投诉通知地址注册请求
///
/// 与子应用 dax-pay-channel-one 的 `WechatComplaintNotifyUrlReq` 镜像, 经声明式 HTTP 客户端序列化传输, 字段对齐。
@Data
public class WechatComplaintNotifyUrlReq {

    /// 通道调用凭证
    private WechatSdkCredential credential;

    /// 投诉通知回调地址(HTTPS)
    private String url;
}
