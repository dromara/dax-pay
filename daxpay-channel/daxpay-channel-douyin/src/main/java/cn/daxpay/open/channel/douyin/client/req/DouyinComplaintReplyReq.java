package cn.daxpay.open.channel.douyin.client.req;

import cn.daxpay.open.channel.douyin.client.credential.DouyinSdkCredential;
import lombok.Data;

import java.util.List;

/// # 抖音投诉留言回复请求
///
/// 与子应用 dax-pay-channel-one 的 `DouyinComplaintReplyReq` 镜像, 经声明式 HTTP 客户端序列化传输, 字段对齐。
@Data
public class DouyinComplaintReplyReq {

    /// 抖音投诉工单ID
    private String complaintId;

    /// 回复内容
    private String content;

    /// 回复附件图片 media_id 列表(先经上传接口取得, 可空)
    private List<String> imageMediaIds;

    /// 通道调用凭证
    private DouyinSdkCredential credential;
}
