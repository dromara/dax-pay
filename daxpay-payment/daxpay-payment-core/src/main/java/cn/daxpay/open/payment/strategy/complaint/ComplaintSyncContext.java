package cn.daxpay.open.payment.strategy.complaint;

import cn.daxpay.open.payment.trade.complaint.bo.ComplaintSyncBo;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.function.Consumer;

/// # 投诉同步上下文
///
/// 轮询任务按渠道商户构建(时间窗默认近 7 天, 首次同步可拉更早),
/// 通道凭证由策略实现按 mchNo + channelMchNo + product 自行组装。
@Data
@Accessors(chain = true)
public class ComplaintSyncContext {

    /// 支持逐条保存的策略通过此回调提交已核实归属的工单
    private Consumer<ComplaintSyncBo> resultConsumer;

    /// 记录单条工单或协商记录失败
    private Consumer<String> failureConsumer;

    /// 正式任务隔离单条异常，直接调用策略时保留异常供调用者处理
    public void reportFailure(String message, RuntimeException cause) {
        if (failureConsumer == null) {
            throw cause;
        }
        failureConsumer.accept(message);
    }

    /// 有保存回调时逐条提交，避免后续分页失败丢掉前页
    public void accept(ComplaintSyncBo item,
                       List<ComplaintSyncBo> items) {
        if (resultConsumer == null) {
            items.add(item);
        } else {
            resultConsumer.accept(item);
        }
    }

    /// 本次同步的投诉平台
    private String platform;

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
