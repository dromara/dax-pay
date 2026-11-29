package cn.daxpay.open.channel.wechat.client.req;

import cn.daxpay.open.channel.wechat.client.credential.WechatSdkCredential;
import lombok.Data;

/// # 微信投诉通知地址查询/删除请求
///
/// 与子应用 dax-pay-channel-one 的 `WechatComplaintNotifyUrlQueryReq` 镜像, 经声明式 HTTP 客户端序列化传输, 字段对齐。
@Data
public class WechatComplaintNotifyUrlQueryReq {

    /// 通道调用凭证
    private WechatSdkCredential credential;
}
