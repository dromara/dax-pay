package cn.daxpay.open.channel.douyin.client.resp;

import lombok.Data;
import lombok.experimental.Accessors;

/// # 抖音投诉图片下载响应
///
/// 与子应用 dax-pay-channel-one 的 `DouyinComplaintDownloadImageResp` 镜像, 字段对齐。
@Data
@Accessors(chain = true)
public class DouyinComplaintDownloadImageResp {

    /// 图片内容(Base64)
    private String fileBase64;

    /// 图片内容类型(如 image/jpeg)
    private String contentType;
}
