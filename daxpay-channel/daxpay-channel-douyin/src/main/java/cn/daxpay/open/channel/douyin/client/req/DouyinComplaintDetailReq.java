package cn.daxpay.open.channel.douyin.client.req;

import cn.daxpay.open.channel.douyin.client.credential.DouyinSdkCredential;
import lombok.Data;

/// # 抖音投诉详情查询请求
///
/// 与子应用 dax-pay-channel-one 的 `DouyinComplaintDetailReq` 镜像, 经声明式 HTTP 客户端序列化传输, 字段对齐。
@Data
public class DouyinComplaintDetailReq {

    /// 抖音投诉工单ID
    private String complaintId;

    /// 通道调用凭证
    private DouyinSdkCredential credential;
}
