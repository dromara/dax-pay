package cn.daxpay.open.payment.trade.complaint.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 投诉同步参数
///
/// 手动触发同步时的过滤条件, 全部可选: 不传即全量扫描启用的渠道商户,
/// 传入即只同步命中的渠道商户(四个条件同时生效, 取交集)。
@Data
@Accessors(chain = true)
@Schema(title = "投诉同步参数")
public class ComplaintSyncParam {

    /// 商户号
    @Schema(description = "商户号(空表示不按商户过滤)")
    private String mchNo;

    /// 渠道商户号
    @Schema(description = "渠道商户号(空表示不按渠道商户过滤)")
    private String channelMchNo;

    /// 支付通道
    @Schema(description = "支付通道(空表示不按通道过滤)")
    private String channel;

    /// 支付产品
    @Schema(description = "支付产品(空表示不按产品过滤)")
    private String product;
}
