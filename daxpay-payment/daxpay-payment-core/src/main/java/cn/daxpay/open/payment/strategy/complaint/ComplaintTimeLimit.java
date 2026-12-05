package cn.daxpay.open.payment.strategy.complaint;

/// # 投诉处理时限模板
///
/// 官方通道接口未返回处理时限时(微信), 按通道运营规则推导两条截止时间:
/// 首响截止 = 投诉时间 + [firstReplyHours], 完结截止 = 投诉时间 + [finishHours].
/// 支付宝等接口直接返回截止时间的通道不声明本模板, 以通道返回值为准;
/// 平台配置可按通道覆盖本模板小时数(见 PlatformConfigProperties 的首响/完结时限覆盖).
///
/// @param firstReplyHours 首响时限(小时)
/// @param finishHours     完结时限(小时)
public record ComplaintTimeLimit(int firstReplyHours, int finishHours) {

    /// 构造时限模板
    public static ComplaintTimeLimit of(int firstReplyHours, int finishHours) {
        return new ComplaintTimeLimit(firstReplyHours, finishHours);
    }
}
