package cn.daxpay.open.payment.merchant.result.channel;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 通道商户下拉选项
///
/// 供远程搜索选择器使用, 只返回识别所需的最小字段, 不复用分页大结果类
/// (分页结果会逐行填充环境/配置完整性状态, 下拉高频调用无需承担该开销)。
@Data
@Accessors(chain = true)
@Schema(title = "通道商户下拉选项")
public class ChannelMerchantOptionResult {

    /// 通道商户号
    @Schema(description = "通道商户号")
    private String channelMchNo;

    /// 商户全称
    @Schema(description = "商户全称")
    private String channelMerchantName;

    /// 所属支付产品
    @Schema(description = "所属支付产品")
    private String product;

    /// 是否启用
    @Schema(description = "是否启用")
    private Boolean enable;

}
