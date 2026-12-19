package cn.daxpay.open.channel.alipay.client.resp;

import lombok.Data;
import lombok.experimental.Accessors;

/// # 支付宝直连分账关系
@Data
@Accessors(chain = true)
public class AlipayAllocReceiverQueryResp {

    /// 平台接收方类型
    private String receiverType;

    /// 支付宝账号或用户 ID
    private String receiverAccount;

    /// 接收方名称
    private String receiverName;
}
