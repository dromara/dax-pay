package cn.daxpay.open.payment.trade.alloc.param;

import lombok.Data;
import lombok.experimental.Accessors;

/// 跨产品分账接收方查询
@Data
@Accessors(chain = true)
public class AllocReceiverLedgerQuery {
    private String mchNo;
    private String product;
    private String channelMchNo;
    private String status;
}
