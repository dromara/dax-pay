package cn.daxpay.open.channel.wechat.client.req;

import cn.daxpay.open.channel.wechat.client.credential.WechatSdkCredential;
import lombok.Data;

/// # 微信投诉图片下载请求
///
/// 与子应用 dax-pay-channel-one 的 `WechatComplaintDownloadImageReq` 镜像, 经声明式 HTTP 客户端序列化传输, 字段对齐。
@Data
public class WechatComplaintDownloadImageReq {

    /// 图片资源 URL(投诉详情/协商历史 mediaUrl 原值, 临时资源有时效)
    private String mediaUrl;

    /// 通道调用凭证
    private WechatSdkCredential credential;
}
