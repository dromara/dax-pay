package cn.daxpay.open.payment.trade.order.result;

import cn.daxpay.open.payment.trade.abnormal.result.AbnormalOrderResult;
import cn.daxpay.open.payment.trade.alloc.result.AllocOrderResult;
import cn.daxpay.open.payment.trade.complaint.result.ComplaintResult;
import cn.daxpay.open.payment.trade.flow.result.FundFlowResult;
import cn.daxpay.open.payment.trade.notice.result.MchNoticeTaskResult;
import cn.daxpay.open.payment.trade.record.result.PayCallbackRecordResult;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/// # 支付订单聚合详情
///
/// 交易订单详情(独立路由页)的聚合出参: 主单(普通/网关二选一) + 资金交易 + 退款/分账/资金流水/
/// 通道回调/商户通知/异常单/投诉工单各分节, 供详情页一次性渲染。
///
/// 分节权限: 各关联分节按当前登录用户的权限码过滤, 未通过的分节返回空列表且不写入
/// [PayOrderDetailResult#getPermittedSections], 前端据此隐藏对应区块。
@Data
@Accessors(chain = true)
@Schema(title = "支付订单聚合详情")
public class PayOrderDetailResult {

    /// 订单类型(normal-普通支付 / gateway-网关支付)
    @Schema(description = "订单类型(normal/gateway)")
    private String orderType;

    /// 普通支付业务单(仅 orderType=normal 时有值)
    @Schema(description = "普通支付业务单")
    private NormalPayOrderResult normalOrder;

    /// 网关支付业务单(仅 orderType=gateway 时有值)
    @Schema(description = "网关支付业务单")
    private GatewayPayOrderResult gatewayOrder;

    /// 资金交易凭证(未支付/无交易时为空)
    @Schema(description = "资金交易凭证")
    private PayTradeResult trade;

    @Schema(description = "分账通道是否支持追加分账")
    private boolean multiAllocSupported;

    @Schema(description = "分账通道是否支持独立完结")
    private boolean finishAllocSupported;

    @Schema(description = "超时关单进度，仅处理中的支付交易返回")
    private RetryInfo closeRetry;

    public record RetryInfo(String status, String reason, java.time.OffsetDateTime nextRetryTime) {}

    /// 退款订单列表(按权限过滤, 最多50条, 创建时间倒序)
    @Schema(description = "退款订单列表")
    private List<RefundOrderResult> refunds = List.of();

    /// 分账订单列表(按权限过滤, 最多50条, 创建时间倒序)
    @Schema(description = "分账订单列表")
    private List<AllocOrderResult> allocs = List.of();

    /// 资金流水列表(按权限过滤, 最多50条, 创建时间倒序)
    @Schema(description = "资金流水列表")
    private List<FundFlowResult> fundFlows = List.of();

    /// 通道入站回调记录(支付回调 + 各退款单回调, 按权限过滤, 最多50条, 创建时间倒序)
    @Schema(description = "通道入站回调记录")
    private List<PayCallbackRecordResult> callbacks = List.of();

    /// 商户出站通知任务(支付通知 + 各退款单通知, 按权限过滤, 最多50条, 创建时间倒序)
    @Schema(description = "商户出站通知任务")
    private List<MchNoticeTaskResult> notices = List.of();

    /// 异常订单列表(按权限过滤, 最多50条, 创建时间倒序)
    @Schema(description = "异常订单列表")
    private List<AbnormalOrderResult> abnormalOrders = List.of();

    /// 投诉工单列表(按权限过滤, 最多50条, 创建时间倒序)
    @Schema(description = "投诉工单列表")
    private List<ComplaintResult> complaints = List.of();

    /// 当前用户有权查看的分节标识集合
    /// 取值: trade/refund/alloc/fundFlow/callback/notice/abnormal/complaint
    @Schema(description = "有权查看的分节标识集合")
    private List<String> permittedSections = List.of();
}
