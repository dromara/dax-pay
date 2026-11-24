package cn.daxpay.open.payment.trade.order.result;

import cn.daxpay.open.payment.trade.notice.result.MchNoticeTaskResult;
import cn.daxpay.open.payment.trade.record.result.PayCallbackRecordResult;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/// # 退款订单聚合详情
///
/// 退款详情(独立路由页)的聚合出参: 退款单 + 原支付资金交易 + 原支付单摘要 + 通道回调 + 商户通知。
///
/// 分节权限: 关联分节(trade/callback/notice)按当前登录用户权限码过滤, 未通过的分节返回空列表
/// 且不写入 [RefundOrderDetailResult#getPermittedSections]; 退款单本身由端点权限码控制。
@Data
@Accessors(chain = true)
@Schema(title = "退款订单聚合详情")
public class RefundOrderDetailResult {

    /// 退款订单
    @Schema(description = "退款订单")
    private RefundOrderResult refund;

    /// 原支付资金交易凭证(按权限过滤, 无交易时为空)
    @Schema(description = "原支付资金交易凭证")
    private PayTradeResult trade;

    /// 原支付订单摘要(按权限过滤, 随 trade 分节一同下发)
    @Schema(description = "原支付订单摘要")
    private PayOrderBriefResult order;

    /// 通道入站回调记录(按退款单号查询, 按权限过滤, 最多50条, 创建时间倒序)
    @Schema(description = "通道入站回调记录")
    private List<PayCallbackRecordResult> callbacks = List.of();

    /// 商户出站通知任务(按退款单号查询, 按权限过滤, 最多50条, 创建时间倒序)
    @Schema(description = "商户出站通知任务")
    private List<MchNoticeTaskResult> notices = List.of();

    /// 当前用户有权查看的分节标识集合(取值: trade/callback/notice)
    @Schema(description = "有权查看的分节标识集合")
    private List<String> permittedSections = List.of();
}
