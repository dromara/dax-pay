package cn.daxpay.open.plugin.ai.tool;

import cn.daxpay.open.payment.trade.abnormal.dao.AbnormalOrderManager;
import cn.daxpay.open.payment.trade.abnormal.entity.AbnormalOrder;
import cn.daxpay.open.payment.trade.alloc.dao.AllocDetailManager;
import cn.daxpay.open.payment.trade.alloc.dao.AllocOrderManager;
import cn.daxpay.open.payment.trade.alloc.entity.AllocDetail;
import cn.daxpay.open.payment.trade.alloc.entity.AllocOrder;
import cn.daxpay.open.payment.trade.order.dao.GatewayPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.NormalPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.entity.GatewayPayOrder;
import cn.daxpay.open.payment.trade.order.entity.NormalPayOrder;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.transfer.dao.TransferTradeManager;
import cn.daxpay.open.payment.trade.transfer.entity.TransferTrade;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

/// # 交易查询工具组
///
/// 支付交易/订单/网关单/分账单/转账记录的只读点查工具,
/// 线程纪律见 [AiToolGroup]。
@Slf4j
@Component
@RequiredArgsConstructor
public class TradeQueryTools implements AiToolGroup {

    private final PayTradeManager payTradeManager;
    private final NormalPayOrderManager normalPayOrderManager;
    private final GatewayPayOrderManager gatewayPayOrderManager;
    private final AllocOrderManager allocOrderManager;
    private final AllocDetailManager allocDetailManager;
    private final TransferTradeManager transferTradeManager;
    private final AbnormalOrderManager abnormalOrderManager;

    /// 根据资金交易号查询支付交易详情
    @Tool(description = "根据资金交易号(tradeNo)查询一笔支付交易: 标题、金额、实收金额、可退余额、状态、支付时间、商户号、通道信息。当用户提供交易号需要查单时调用")
    public String queryPayTrade(
            @ToolParam(description = "资金交易号 tradeNo") String tradeNo,
            ToolContext toolContext) {
        return AiToolCallRecorder.wrap(toolContext, "queryPayTrade", () ->
                payTradeManager.findByTradeNoNotTenant(tradeNo)
                        .map(TradeQueryTools::formatTrade)
                        .orElse("未找到交易号为 " + tradeNo + " 的支付交易。"));
    }

    /// 根据平台业务订单号查询支付订单
    @Tool(description = "根据平台业务订单号(orderNo)查询支付订单: 商户订单号、标题、金额、状态、支付时间、通道。当用户提供平台订单号需要查单时调用")
    public String queryPayOrder(
            @ToolParam(description = "平台业务订单号 orderNo") String orderNo,
            ToolContext toolContext) {
        return AiToolCallRecorder.wrap(toolContext, "queryPayOrder", () ->
                normalPayOrderManager.findByOrderNoNotTenant(orderNo)
                        .map(TradeQueryTools::formatOrder)
                        .orElse("未找到订单号为 " + orderNo + " 的支付订单。"));
    }

    /// 根据网关支付单号查询网关支付单
    @Tool(description = "根据网关支付单号(orderNo, 聚合扫码/收银台预下单产生的业务单)查询网关支付单: 商户订单号、标题、金额、状态、支付时间、商户号、通道、支付方式。当用户提供的订单号查不到普通支付订单或涉及聚合扫码/收银台场景时调用")
    public String queryGatewayPayOrder(
            @ToolParam(description = "网关支付单号 orderNo") String orderNo,
            ToolContext toolContext) {
        return AiToolCallRecorder.wrap(toolContext, "queryGatewayPayOrder", () ->
                gatewayPayOrderManager.findByOrderNoNotTenant(orderNo)
                        .map(TradeQueryTools::formatGatewayOrder)
                        .orElse("未找到订单号为 " + orderNo + " 的网关支付单。"));
    }

    /// 根据分账单号查询分账单及明细
    @Tool(description = "根据分账单号(allocNo)查询分账单及全部分账明细: 分账类型、总金额、状态、完成时间、商户号、通道, 以及每个接收方的分账金额与结果。当用户需要查分账情况时调用")
    public String queryAllocOrder(
            @ToolParam(description = "分账单号 allocNo") String allocNo,
            ToolContext toolContext) {
        return AiToolCallRecorder.wrap(toolContext, "queryAllocOrder", () ->
                allocOrderManager.findByAllocNoNotTenant(allocNo)
                        .map(order -> formatAllocOrder(order, allocDetailManager.findAllByAllocNoNotTenant(allocNo)))
                        .orElse("未找到分账单号为 " + allocNo + " 的分账单。"));
    }

    /// 根据转账交易号查询转账记录
    @Tool(description = "根据转账交易号(tradeNo)查询一笔转账记录: 转账金额、状态、完成时间、商户号、通道、通道转账单号。当用户需要查转账/付款到零钱或银行卡的结果时调用")
    public String queryTransferTrade(
            @ToolParam(description = "转账交易号 tradeNo") String tradeNo,
            ToolContext toolContext) {
        return AiToolCallRecorder.wrap(toolContext, "queryTransferTrade", () ->
                transferTradeManager.findByTradeNoNotTenant(tradeNo)
                        .map(TradeQueryTools::formatTransfer)
                        .orElse("未找到交易号为 " + tradeNo + " 的转账记录。"));
    }

    /// 根据交易号查待处置异常单
    @Tool(description = "根据资金交易号(tradeNo)查询该交易的待处置异常订单: 异常类型、发现来源、订单资金状态、金额、通道信息、处置状态。当排查终态订单又收到通道收款证据等异常场景时调用")
    public String queryAbnormalOrder(
            @ToolParam(description = "资金交易号 tradeNo") String tradeNo,
            ToolContext toolContext) {
        return AiToolCallRecorder.wrap(toolContext, "queryAbnormalOrder", () ->
                abnormalOrderManager.findPendingByTradeNoNotTenant(tradeNo)
                        .map(TradeQueryTools::formatAbnormalOrder)
                        .orElse("交易号为 " + tradeNo + " 的交易无待处置异常订单。"));
    }

    /// 格式化支付交易摘要
    private static String formatTrade(PayTrade trade) {
        return """
                交易号: %s
                标题: %s
                交易类型: %s
                金额: %s 元
                实收金额: %s 元
                可退余额: %s 元
                状态: %s
                支付时间: %s
                商户号: %s
                通道: %s
                通道商户号: %s
                渠道交易号: %s
                """.formatted(
                ToolFormatSupport.text(trade.getTradeNo()),
                ToolFormatSupport.text(trade.getTitle()),
                ToolFormatSupport.text(trade.getTradeType()),
                ToolFormatSupport.yuan(trade.getAmount()),
                ToolFormatSupport.yuan(trade.getPostedAmount()),
                ToolFormatSupport.yuan(trade.getRefundableBalance()),
                ToolFormatSupport.text(trade.getStatus()),
                ToolFormatSupport.time(trade.getPayTime()),
                ToolFormatSupport.text(trade.getMchNo()),
                ToolFormatSupport.text(trade.getChannel()),
                ToolFormatSupport.text(trade.getChannelMchNo()),
                ToolFormatSupport.text(trade.getOutOrderNo()));
    }

    /// 格式化支付订单摘要
    private static String formatOrder(NormalPayOrder order) {
        return """
                平台订单号: %s
                商户订单号: %s
                标题: %s
                金额: %s 元
                状态: %s
                支付时间: %s
                商户号: %s
                通道: %s
                支付方式: %s
                """.formatted(
                ToolFormatSupport.text(order.getOrderNo()),
                ToolFormatSupport.text(order.getBizOrderNo()),
                ToolFormatSupport.text(order.getTitle()),
                ToolFormatSupport.yuan(order.getAmount()),
                ToolFormatSupport.text(order.getStatus()),
                ToolFormatSupport.time(order.getPayTime()),
                ToolFormatSupport.text(order.getMchNo()),
                ToolFormatSupport.text(order.getChannel()),
                ToolFormatSupport.text(order.getMethod()));
    }

    /// 格式化网关支付单摘要
    private static String formatGatewayOrder(GatewayPayOrder order) {
        return """
                网关订单号: %s
                商户订单号: %s
                标题: %s
                网关类型: %s
                金额: %s 元
                状态: %s
                支付时间: %s
                商户号: %s
                通道: %s
                支付方式: %s
                通道商户号: %s
                """.formatted(
                ToolFormatSupport.text(order.getOrderNo()),
                ToolFormatSupport.text(order.getBizOrderNo()),
                ToolFormatSupport.text(order.getTitle()),
                ToolFormatSupport.text(order.getGatewayType()),
                ToolFormatSupport.yuan(order.getAmount()),
                ToolFormatSupport.text(order.getStatus()),
                ToolFormatSupport.time(order.getPayTime()),
                ToolFormatSupport.text(order.getMchNo()),
                ToolFormatSupport.text(order.getChannel()),
                ToolFormatSupport.text(order.getMethod()),
                ToolFormatSupport.text(order.getChannelMchNo()));
    }

    /// 格式化分账单摘要(含明细列表)
    private static String formatAllocOrder(AllocOrder order, java.util.List<AllocDetail> details) {
        StringBuilder builder = new StringBuilder("""
                分账单号: %s
                商户分账单号: %s
                原支付交易号: %s
                分账类型: %s
                分账总金额: %s 元
                原订单金额: %s 元
                状态: %s
                完成时间: %s
                商户号: %s
                通道: %s
                支付渠道: %s
                明细(%d 条):
                """.formatted(
                ToolFormatSupport.text(order.getAllocNo()),
                ToolFormatSupport.text(order.getBizAllocNo()),
                ToolFormatSupport.text(order.getTradeNo()),
                ToolFormatSupport.text(order.getAllocType()),
                ToolFormatSupport.yuan(order.getAmount()),
                ToolFormatSupport.yuan(order.getOrderAmount()),
                ToolFormatSupport.text(order.getStatus()),
                ToolFormatSupport.time(order.getFinishTime()),
                ToolFormatSupport.text(order.getMchNo()),
                ToolFormatSupport.text(order.getChannel()),
                ToolFormatSupport.text(order.getProvider()),
                details.size()));
        for (AllocDetail detail : details) {
            builder.append("- 接收方: ")
                    .append(ToolFormatSupport.text(detail.getReceiverType()))
                    .append(" ")
                    .append(ToolFormatSupport.text(detail.getReceiverAccount()))
                    .append(ToolFormatSupport.text(detail.getReceiverName()).equals("-") ? "" : "(" + detail.getReceiverName() + ")")
                    .append(", 分账金额: ")
                    .append(ToolFormatSupport.yuan(detail.getAmount()))
                    .append(" 元, 结果: ")
                    .append(ToolFormatSupport.text(detail.getResult()))
                    .append("\n");
        }
        return builder.toString();
    }

    /// 格式化转账记录摘要
    private static String formatTransfer(TransferTrade trade) {
        return """
                转账交易号: %s
                商户转账号: %s
                标题: %s
                转账金额: %s 元
                状态: %s
                完成时间: %s
                商户号: %s
                通道: %s
                支付渠道: %s
                通道转账单号: %s
                """.formatted(
                ToolFormatSupport.text(trade.getTradeNo()),
                ToolFormatSupport.text(trade.getBizTransferNo()),
                ToolFormatSupport.text(trade.getTitle()),
                ToolFormatSupport.yuan(trade.getAmount()),
                ToolFormatSupport.text(trade.getStatus()),
                ToolFormatSupport.time(trade.getFinishTime()),
                ToolFormatSupport.text(trade.getMchNo()),
                ToolFormatSupport.text(trade.getChannel()),
                ToolFormatSupport.text(trade.getProvider()),
                ToolFormatSupport.text(trade.getOutTransferNo()));
    }

    /// 格式化待处置异常单摘要
    private static String formatAbnormalOrder(AbnormalOrder order) {
        return """
                异常单ID: %s
                交易号: %s
                商户订单号: %s
                订单标题: %s
                异常类型: %s
                发现来源: %s
                发现时资金状态: %s
                金额: %s 元
                商户号: %s
                通道: %s
                支付渠道: %s
                通道商户号: %s
                通道交易号: %s
                通道侧订单状态: %s
                处置状态: %s
                处置时间: %s
                处理人: %s
                处置备注: %s
                """.formatted(
                ToolFormatSupport.text(String.valueOf(order.getId())),
                ToolFormatSupport.text(order.getTradeNo()),
                ToolFormatSupport.text(order.getBizOrderNo()),
                ToolFormatSupport.text(order.getTitle()),
                ToolFormatSupport.text(order.getAbnormalType()),
                ToolFormatSupport.text(order.getSource()),
                ToolFormatSupport.text(order.getTradeStatus()),
                ToolFormatSupport.yuan(order.getAmount()),
                ToolFormatSupport.text(order.getMchNo()),
                ToolFormatSupport.text(order.getChannel()),
                ToolFormatSupport.text(order.getProvider()),
                ToolFormatSupport.text(order.getChannelMchNo()),
                ToolFormatSupport.text(order.getOutOrderNo()),
                ToolFormatSupport.text(order.getChannelStatus()),
                ToolFormatSupport.text(order.getHandleStatus()),
                ToolFormatSupport.time(order.getHandleTime()),
                ToolFormatSupport.text(order.getHandler()),
                ToolFormatSupport.text(order.getHandleRemark()));
    }
}
