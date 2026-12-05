package cn.daxpay.open.channel.douyin.client.req;

import cn.daxpay.open.channel.douyin.client.credential.DouyinSdkCredential;
import lombok.Data;

/// # 抖音投诉图片下载请求
///
/// 用户投诉图片为抖音侧临时 media_id, 前端不可直连, 经主应用鉴权后代理拉取。
@Data
public class DouyinComplaintDownloadImageReq {

    /// 抖音投诉工单ID
    private String complaintId;

    /// 图片媒体 ID(同步时落库的 imageMediaIds 元素)
    private String mediaId;

    /// 通道调用凭证
    private DouyinSdkCredential credential;
}
