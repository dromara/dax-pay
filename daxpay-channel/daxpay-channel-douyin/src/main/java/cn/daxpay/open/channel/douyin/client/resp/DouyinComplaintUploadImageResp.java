package cn.daxpay.open.channel.douyin.client.resp;

import lombok.Data;
import lombok.experimental.Accessors;

/// # 抖音投诉凭证图片上传响应
///
/// 与子应用 dax-pay-channel-one 的 `DouyinComplaintUploadImageResp` 镜像, 字段对齐。
@Data
@Accessors(chain = true)
public class DouyinComplaintUploadImageResp {

    /// 图片媒体 ID(回复投诉时引用)
    private String mediaId;
}
