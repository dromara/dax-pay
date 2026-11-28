package cn.daxpay.open.channel.wechat.client.req;

import cn.daxpay.open.channel.wechat.client.credential.WechatSdkCredential;
import lombok.Data;

/// # 微信投诉完结请求
///
/// 与子应用 dax-pay-channel-one 的 `WechatComplaintFinishReq` 镜像, 经声明式 HTTP 客户端序列化传输, 字段对齐。
@Data
public class WechatComplaintFinishReq {

    /// 投诉单号(complaint_id)
    private String complaintId;

    /// 通道调用凭证
    private WechatSdkCredential credential;
}
