package cn.daxpay.open.payment.strategy.complaint;

import cn.daxpay.open.payment.trade.complaint.entity.PayComplaint;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/// # 投诉回复上下文
///
/// 商家侧回复留言(用户协商), 凭证图片先经上传能力取得通道侧 ID 后在此引用。
@Data
@Accessors(chain = true)
public class ReplyContext {

    /// 投诉单(通道工单ID/凭证组装要素均取自实体)
    private PayComplaint complaint;

    /// 回复内容
    private String content;

    /// 凭证图片 ID 列表(通道侧 ID, 经上传能力取得, 可空)
    private List<String> imageIds;
}
