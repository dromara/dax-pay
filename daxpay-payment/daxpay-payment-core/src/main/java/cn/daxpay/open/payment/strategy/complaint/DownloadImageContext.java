package cn.daxpay.open.payment.strategy.complaint;

import cn.daxpay.open.payment.trade.complaint.entity.PayComplaint;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 投诉图片下载上下文
///
/// 用户投诉图片为临时 media_id, 前端不可直连渠道, 经主应用鉴权后代理拉取。
@Data
@Accessors(chain = true)
public class DownloadImageContext {

    /// 投诉单(凭证组装要素取自实体)
    private PayComplaint complaint;

    /// 图片媒体 ID(通道侧 media_id/image_id 或图片 URL)
    private String mediaId;
}
