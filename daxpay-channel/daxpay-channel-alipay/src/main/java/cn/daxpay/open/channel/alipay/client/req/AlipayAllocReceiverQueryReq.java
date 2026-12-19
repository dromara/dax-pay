package cn.daxpay.open.channel.alipay.client.req;

import cn.daxpay.open.channel.alipay.client.credential.AlipaySdkCredential;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 支付宝直连分账关系查询
@Data
@Accessors(chain = true)
public class AlipayAllocReceiverQueryReq {

    /// 选定应用凭证
    private AlipaySdkCredential credential;
}
