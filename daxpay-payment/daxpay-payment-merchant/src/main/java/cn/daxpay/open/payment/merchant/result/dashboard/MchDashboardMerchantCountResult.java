package cn.daxpay.open.payment.merchant.result.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/// # 商户功能导航计数(商户端)
///
/// 聚合商户端 Web「功能导航」页分组卡片的数字角标,
/// 由 [cn.daxpay.open.payment.merchant.service.dashboard.MchDashboardMerchantService#counts] 组装。
/// 计数字段一律用 Integer(全局 Long/long 序列化为字符串契约, 前端按 number 接收)。
@Data
@Accessors(chain = true)
@Schema(title = "商户功能导航计数")
public class MchDashboardMerchantCountResult {

    /// 商户用户数
    @Schema(description = "商户用户数")
    private Integer merchantUserCount;

    /// 门店数
    @Schema(description = "门店数")
    private Integer storeCount;

    /// 商户应用数
    @Schema(description = "商户应用数")
    private Integer appCount;

    /// 通道商户数
    @Schema(description = "通道商户数")
    private Integer channelMerchantCount;

    /// 启用且配置不完整的通道商户数
    @Schema(description = "启用且配置不完整的通道商户数")
    private Integer channelMerchantUnconfiguredCount;

    /// 配置不完整的通道商户摘要(「待配置」角标悬浮提示用)
    @Schema(description = "配置不完整的通道商户摘要")
    private List<MchChannelMerchantUnconfiguredItem> channelMerchantUnconfiguredList;

    /// 域名校验文件数
    @Schema(description = "域名校验文件数")
    private Integer wxVerifyCount;

    /// 微信应用数
    @Schema(description = "微信应用数")
    private Integer wxAppCount;

    /// 抖音应用数
    @Schema(description = "抖音应用数")
    private Integer dyAppCount;

    /// 码牌张数
    @Schema(description = "码牌张数")
    private Integer qrCodeCount;

    /// 商户终端数
    @Schema(description = "商户终端数")
    private Integer terminalCount;

    /// 虚拟设备台数
    @Schema(description = "虚拟设备台数")
    private Integer virtualDeviceCount;
}
