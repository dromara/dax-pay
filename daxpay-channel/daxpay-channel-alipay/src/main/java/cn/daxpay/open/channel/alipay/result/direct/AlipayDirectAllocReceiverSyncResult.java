package cn.daxpay.open.channel.alipay.result.direct;

/// # 支付宝直连分账接收方同步统计
public record AlipayDirectAllocReceiverSyncResult(int applied, int skipped, int failed) {

    /// 预览行。冲突及已一致的记录仅供核对。
    public record Item(String key, String action, String receiverType, String receiverAccount,
                       String receiverName, Long receiverId, String status, boolean referenced) {
    }
}
