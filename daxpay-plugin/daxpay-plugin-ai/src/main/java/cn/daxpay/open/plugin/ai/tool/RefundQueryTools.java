package cn.daxpay.open.plugin.ai.tool;

import cn.daxpay.open.payment.trade.order.dao.RefundOrderManager;
import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

/// # 退款查询工具组
///
/// 退款单只读点查工具, 线程纪律见 [AiToolGroup]。
@Slf4j
@Component
@RequiredArgsConstructor
public class RefundQueryTools implements AiToolGroup {

    /// 退款列表最大输出条数(超过时仅展示最新前 10 笔并明示总数)
    private static final int REFUND_MAX_ROWS = 10;

    private final RefundOrderManager refundOrderManager;

    /// 根据退款单号查询退款单
    @Tool(description = "根据退款单号(refundNo)查询退款单: 原支付交易号、退款金额、订单总金额、状态、退款完成时间、商户号、通道、通道退款号、退款原因、错误信息。当用户提供退款单号需要查退款时调用")
    public String queryRefundOrder(
            @ToolParam(description = "退款单号 refundNo") String refundNo,
            ToolContext toolContext) {
        return AiToolCallRecorder.wrap(toolContext, "queryRefundOrder", () ->
                refundOrderManager.findByRefundNoNotTenant(refundNo)
                        .map(RefundQueryTools::formatRefund)
                        .orElse("未找到退款单号为 " + refundNo + " 的退款单。"));
    }

    /// 根据资金交易号查询该交易的退款列表
    @Tool(description = "根据资金交易号(tradeNo)查询该交易的全部退款单列表: 每笔的退款单号、退款金额、状态、完成时间, 并汇总共几笔与累计退款金额。当用户问某笔交易退过几次款/累计退款多少/还能退多少时调用")
    public String queryRefundsByTrade(
            @ToolParam(description = "资金交易号 tradeNo") String tradeNo,
            ToolContext toolContext) {
        return AiToolCallRecorder.wrap(toolContext, "queryRefundsByTrade", () -> {
            List<RefundOrder> refunds = refundOrderManager.findAllByTradeNoNotTenant(tradeNo);
            if (refunds.isEmpty()) {
                return "交易号为 " + tradeNo + " 的交易没有退款记录。";
            }
            long totalFen = refunds.stream()
                    .mapToLong(refund -> refund.getAmount() == null ? 0L : refund.getAmount())
                    .sum();
            StringBuilder builder = new StringBuilder("交易号 ").append(tradeNo)
                    .append(" 共 ").append(refunds.size())
                    .append(" 笔退款, 累计退款 ").append(ToolFormatSupport.yuan(totalFen)).append(" 元:\n");
            List<RefundOrder> shown = refunds.size() > REFUND_MAX_ROWS
                    ? refunds.subList(0, REFUND_MAX_ROWS) : refunds;
            if (shown.size() < refunds.size()) {
                builder.append("(仅展示最新 ").append(shown.size()).append(" 笔)\n");
            }
            for (RefundOrder refund : shown) {
                builder.append("- 退款单号: ").append(ToolFormatSupport.text(refund.getRefundNo()))
                        .append(", 退款金额: ").append(ToolFormatSupport.yuan(refund.getAmount()))
                        .append(" 元, 状态: ").append(ToolFormatSupport.text(refund.getStatus()))
                        .append(", 完成时间: ").append(ToolFormatSupport.time(refund.getFinishTime()))
                        .append("\n");
            }
            return builder.toString();
        });
    }

    /// 格式化退款单摘要
    private static String formatRefund(RefundOrder refund) {
        return """
                退款单号: %s
                商户退款号: %s
                原支付交易号: %s
                标题: %s
                退款金额: %s 元
                订单总金额: %s 元
                状态: %s
                退款完成时间: %s
                商户号: %s
                通道: %s
                通道商户号: %s
                通道退款号: %s
                退款原因: %s
                错误信息: %s
                """.formatted(
                ToolFormatSupport.text(refund.getRefundNo()),
                ToolFormatSupport.text(refund.getBizRefundNo()),
                ToolFormatSupport.text(refund.getTradeNo()),
                ToolFormatSupport.text(refund.getTitle()),
                ToolFormatSupport.yuan(refund.getAmount()),
                ToolFormatSupport.yuan(refund.getOrderAmount()),
                ToolFormatSupport.text(refund.getStatus()),
                ToolFormatSupport.time(refund.getFinishTime()),
                ToolFormatSupport.text(refund.getMchNo()),
                ToolFormatSupport.text(refund.getChannel()),
                ToolFormatSupport.text(refund.getChannelMchNo()),
                ToolFormatSupport.text(refund.getOutRefundNo()),
                ToolFormatSupport.text(refund.getReason()),
                ToolFormatSupport.text(refund.getErrorMsg()));
    }
}
