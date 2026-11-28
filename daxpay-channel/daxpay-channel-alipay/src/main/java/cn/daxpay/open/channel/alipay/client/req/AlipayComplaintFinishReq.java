package cn.daxpay.open.channel.alipay.client.req;

import cn.daxpay.open.channel.alipay.client.credential.AlipaySdkCredential;
import lombok.Data;

/// # 支付宝投诉完结请求
///
/// 与子应用 dax-pay-channel-one 的 `AlipayComplaintFinishReq` 镜像, 经声明式 HTTP 客户端序列化传输, 字段对齐。
@Data
public class AlipayComplaintFinishReq {

    /// 投诉工单ID(支付宝投诉主键)
    private String complaintId;

    /// 商家处理结果码(见支付宝投诉处理文档)
    private String processCode;

    /// 处理备注(可空)
    private String remark;

    /// 通道调用凭证
    private AlipaySdkCredential credential;
}
