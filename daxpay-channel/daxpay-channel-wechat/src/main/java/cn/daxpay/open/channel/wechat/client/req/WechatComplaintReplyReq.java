package cn.daxpay.open.channel.wechat.client.req;

import cn.daxpay.open.channel.wechat.client.credential.WechatSdkCredential;
import lombok.Data;

import java.util.List;

/// # 微信投诉留言回复请求
///
/// 与子应用 dax-pay-channel-one 的 `WechatComplaintReplyReq` 镜像, 经声明式 HTTP 客户端序列化传输, 字段对齐。
@Data
public class WechatComplaintReplyReq {

    /// 投诉单号(complaint_id)
    private String complaintId;

    /// 回复内容
    private String content;

    /// 回复图片 media_id 列表(可空, 经上传接口取得)
    private List<String> imageMediaIds;

    /// 通道调用凭证
    private WechatSdkCredential credential;
}
