package cn.daxpay.open.payment.admin.result.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 配置不完整的通道商户摘要项(运营端商户工作台)
///
/// 供「通道商户」磁贴 tooltip 列出哪些通道商户没配齐(产品 + 通道商户号 + 名称);
/// 字段码级缺失明细不在统计接口返回, 由通道商户列表页的 configured/missingFields 承载。
@Data
@Accessors(chain = true)
@Schema(title = "配置不完整的通道商户摘要项")
public class ChannelMerchantUnconfiguredItem {

    /// 所属支付产品
    @Schema(description = "所属支付产品")
    private String product;

    /// 通道商户号
    @Schema(description = "通道商户号")
    private String channelMchNo;

    /// 通道商户名称
    @Schema(description = "通道商户名称")
    private String channelMerchantName;
}
