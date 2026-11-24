package cn.daxpay.open.payment.merchant.result.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 配置不完整的通道商户摘要(商户端)
///
/// 「功能导航」页「通道商户」卡片「待配置」角标的悬浮提示取数,
/// 由 [cn.daxpay.open.payment.merchant.service.dashboard.MchDashboardMerchantService#counts] 组装。
@Data
@Accessors(chain = true)
@Schema(title = "配置不完整的通道商户摘要")
public class MchChannelMerchantUnconfiguredItem {

    /// 所属支付产品编码
    @Schema(description = "所属支付产品编码")
    private String product;

    /// 通道商户号
    @Schema(description = "通道商户号")
    private String channelMchNo;

    /// 通道商户名称(缺省时前端按通道商户号展示)
    @Schema(description = "通道商户名称")
    private String channelMerchantName;
}
