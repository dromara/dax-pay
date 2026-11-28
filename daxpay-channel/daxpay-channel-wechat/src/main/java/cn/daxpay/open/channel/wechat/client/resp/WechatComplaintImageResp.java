package cn.daxpay.open.channel.wechat.client.resp;

import lombok.Data;

/// # 微信投诉图片传输响应
///
/// 与子应用 dax-pay-channel-one 的 `WechatComplaintImageResp` 镜像, 经声明式 HTTP 客户端序列化传输, 字段对齐。
/// 上传与下载共用一个响应体: 上传返回 mediaId, 下载返回 fileBase64, 两者互斥。
@Data
public class WechatComplaintImageResp {

    /// 上传结果: 图片 media_id(回复时引用)
    private String mediaId;

    /// 下载结果: 图片内容(Base64)
    private String fileBase64;
}
