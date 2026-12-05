package cn.daxpay.open.payment.trade.complaint.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 投诉与异常待办汇总
///
/// 工作台待办卡片使用: 投诉待处理数、投诉临期数、投诉超时数、异常订单待处理数。
/// 统计口径与列表筛选一致(未完结投诉; 超时含首响与完结两类)。
@Data
@Accessors(chain = true)
@Schema(title = "投诉与异常待办汇总")
public class ComplaintTodoSummaryResult {

    /// 投诉待处理数
    @Schema(description = "投诉待处理数")
    private long pendingCount;

    /// 投诉临期数(首响或完结截止进入提前量窗口)
    @Schema(description = "投诉临期数")
    private long nearExpiryCount;

    /// 投诉超时数(首响或完结已超时)
    @Schema(description = "投诉超时数")
    private long overdueCount;

    /// 异常订单待处理数
    @Schema(description = "异常订单待处理数")
    private long abnormalPendingCount;
}
