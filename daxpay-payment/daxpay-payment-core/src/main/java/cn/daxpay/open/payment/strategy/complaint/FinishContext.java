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
}
