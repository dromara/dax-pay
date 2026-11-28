package cn.daxpay.open.channel.wechat.client.req;

import cn.daxpay.open.channel.wechat.client.credential.WechatSdkCredential;
import lombok.Data;

/// # 微信投诉凭证图片上传请求
///
/// 与子应用 dax-pay-channel-one 的 `WechatComplaintUploadImageReq` 镜像, 经声明式 HTTP 客户端序列化传输, 字段对齐。
@Data
public class WechatComplaintUploadImageReq {

    /// 图片文件名(含扩展名, 通道对格式有要求)
    private String fileName;

    /// 图片内容(Base64)
    private String fileBase64;

    /// 通道调用凭证
    private WechatSdkCredential credential;
}
