package cn.daxpay.open.payment.strategy.complaint;

/// # 投诉回复限制
///
/// 通道对回复内容长度与图片张数的上限, 由策略声明并随投诉详情下发,
/// 前端据此限制输入, 避免各端各自硬编码导致文案与通道校验不一致。
///
/// @param maxContentLength 回复内容最大字数
/// @param maxImages        图片凭证最大张数
public record ComplaintReplyLimit(int maxContentLength, int maxImages) {

    /// 默认上限(通道未单独声明时使用)
    public static final ComplaintReplyLimit DEFAULT = new ComplaintReplyLimit(1000, 4);
}
