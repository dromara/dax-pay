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

    /// 商家处理结果码, 支付宝官方六值之一: REFUND(已退款) / OTHER_CHANNEL_REFUND(其他渠道已退款) /
    /// RECTIFICATION_NO_REFUND(不涉及退款已整改) / CONSENSUS_WITH_CLIENT(已联系用户协商一致) /
    /// SUBMIT_PROOF_NOT_CONTACTED(不认可举报的证明材料) / ORTHER(其他); 为空时回落 REFUND
    private String processCode;

    /// 处理说明(子应用写入支付宝 `reply_content` 完结留言; 除 REFUND、SUBMIT_PROOF_NOT_CONTACTED 外必填)
    private String remark;

    /// 通道调用凭证
    private AlipaySdkCredential credential;
}
