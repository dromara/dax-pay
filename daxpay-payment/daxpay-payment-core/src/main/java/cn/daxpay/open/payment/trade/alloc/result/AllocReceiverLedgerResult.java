package cn.daxpay.open.payment.trade.alloc.result;

import lombok.Data;

/// 分账接收方公共列表。具体业务动作进入原通道页面，列表不返回密钥及绑定参数。
@Data
public class AllocReceiverLedgerResult {
    private Long id;
    private String mchNo;
    private String mchName;
    private String channelMchNo;
    private String channelMerchantName;
    private String product;
    private String receiverType;
    private String receiverAccount;
    private String receiverName;
    private String alias;
    private String status;
}
