package cn.daxpay.open.channel.alipay.client.req;

import cn.daxpay.open.channel.alipay.client.credential.AlipaySdkCredential;
import lombok.Data;

/// # 支付宝投诉单笔查询请求
///
/// 与子应用 dax-pay-channel-one 的 `AlipayComplaintDetailReq` 镜像, 经声明式 HTTP 客户端序列化传输, 字段对齐。
@Data
public class AlipayComplaintDetailReq {

    /// 投诉工单ID(支付宝投诉主键 id)
    private String complaintId;

    /// 通道调用凭证
    private AlipaySdkCredential credential;
}
