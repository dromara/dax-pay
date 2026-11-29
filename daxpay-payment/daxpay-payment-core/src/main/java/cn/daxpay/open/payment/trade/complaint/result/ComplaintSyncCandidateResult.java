package cn.daxpay.open.payment.trade.complaint.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 投诉同步候选渠道商户
///
/// 运营端手动触发的渠道商户下拉候选: 全部启用的渠道商户, 附产品推导出的支付通道。
@Data
@Accessors(chain = true)
@Schema(title = "投诉同步候选渠道商户")
public class ComplaintSyncCandidateResult {

    /// 商户号
    @Schema(description = "商户号")
    private String mchNo;

    /// 渠道商户号
    @Schema(description = "渠道商户号")
    private String channelMchNo;

    /// 商户名称
    @Schema(description = "商户名称")
    private String channelMerchantName;

    /// 支付通道
    @Schema(description = "支付通道")
    private String channel;

    /// 支付产品
    @Schema(description = "支付产品")
    private String product;
}
