package cn.daxpay.open.plugin.ai.tool;

import cn.daxpay.open.payment.trade.order.dao.RefundOrderManager;
import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

/// # 退款查询工具组
///
/// 退款单只读点查工具, 线程纪律见 [AiToolGroup]。
@Slf4j
@Component
@RequiredArgsConstructor
public class RefundQueryTools implements AiToolGroup {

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
