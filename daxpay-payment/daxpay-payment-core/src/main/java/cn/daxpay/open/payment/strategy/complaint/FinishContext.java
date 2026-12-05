package cn.daxpay.open.payment.strategy.complaint;

import cn.daxpay.open.payment.trade.complaint.entity.PayComplaint;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 投诉完结上下文
///
/// 商家侧反馈处理完成(部分通道要求完结前至少一次有效回复)。
@Data
@Accessors(chain = true)
public class FinishContext {

    /// 投诉单
    private PayComplaint complaint;

    /// 完结结果码(支付宝 RiskGO 必填, 其他通道为空)
    private String resultCode;

    /// 完结说明/备注(部分结果码必填)
    private String content;
}
