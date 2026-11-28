package cn.daxpay.open.channel.alipay.client.req;

import cn.daxpay.open.channel.alipay.client.credential.AlipaySdkCredential;
import lombok.Data;

/// # 支付宝投诉凭证图片上传请求
///
/// 与子应用 dax-pay-channel-one 的 `AlipayComplaintUploadImageReq` 镜像, 经声明式 HTTP 客户端序列化传输, 字段对齐。
@Data
public class AlipayComplaintUploadImageReq {

    /// 图片文件名(含扩展名, 通道对格式有要求)
    private String fileName;

    /// 图片内容(Base64)
    private String fileBase64;

    /// 通道调用凭证
    private AlipaySdkCredential credential;
}
