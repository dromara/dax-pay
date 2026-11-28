package cn.daxpay.open.channel.alipay.client.resp;

import lombok.Data;

/// # 支付宝投诉凭证图片上传响应
///
/// 与子应用 dax-pay-channel-one 的 `AlipayComplaintUploadImageResp` 镜像, 经声明式 HTTP 客户端序列化传输, 字段对齐。
@Data
public class AlipayComplaintUploadImageResp {

    /// 图片 URL(file_url)
    private String fileUrl;

    /// 图片标识(file_key)
    private String fileKey;
}
