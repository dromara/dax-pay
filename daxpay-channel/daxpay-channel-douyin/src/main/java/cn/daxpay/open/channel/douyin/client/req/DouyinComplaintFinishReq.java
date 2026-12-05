package cn.daxpay.open.channel.douyin.client.req;

import cn.daxpay.open.channel.douyin.client.credential.DouyinSdkCredential;
import lombok.Data;

/// # 抖音投诉处理完结请求
///
/// 与子应用 dax-pay-channel-one 的 `DouyinComplaintFinishReq` 镜像, 经声明式 HTTP 客户端序列化传输, 字段对齐。
@Data
public class DouyinComplaintFinishReq {

    /// 抖音投诉工单ID
    private String complaintId;

    /// 完结说明(可空)
    private String desc;

    /// 通道调用凭证
    private DouyinSdkCredential credential;
}
