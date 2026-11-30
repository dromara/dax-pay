package cn.daxpay.open.payment.strategy.complaint;

import lombok.Data;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;

/// # 投诉同步上下文
///
/// 轮询任务按渠道商户构建(时间窗默认近 7 天, 首次同步可拉更早),
/// 通道凭证由策略实现按 mchNo + channelMchNo + product 自行组装。
@Data
@Accessors(chain = true)
public class ComplaintSyncContext {

    /// 商户号
    private String mchNo;

    /// 渠道商户号
    private String channelMchNo;

    /// 支付产品形态码(凭证组装分流用, 直连/服务商/聚合通道各有取值)
    private String product;

    /// 同步时间窗起点(带时区偏移, 含)
    private OffsetDateTime startTime;

    /// 同步时间窗终点(带时区偏移, 含)
    private OffsetDateTime endTime;

    /// 是否逐单拉取协商历史(定时轮询传 false 降低调用量, 手动同步默认 true)
    private boolean withNegos = true;
}
