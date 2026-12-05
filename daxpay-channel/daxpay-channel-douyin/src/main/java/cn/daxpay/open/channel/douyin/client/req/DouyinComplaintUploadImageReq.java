package cn.daxpay.open.channel.douyin.client.req;

import cn.daxpay.open.channel.douyin.client.credential.DouyinSdkCredential;
import lombok.Data;

/// # 抖音投诉凭证图片上传请求
///
/// 与子应用 dax-pay-channel-one 的 `DouyinComplaintUploadImageReq` 镜像, 经声明式 HTTP 客户端序列化传输, 字段对齐。
@Data
public class DouyinComplaintUploadImageReq {

    /// 图片文件名(含扩展名)
    private String fileName;

    /// 图片内容(Base64)
    private String fileBase64;

    /// 通道调用凭证
    private DouyinSdkCredential credential;
}
