package cn.daxpay.open.plugin.ai.tool;

import cn.daxpay.open.payment.admin.service.dashboard.AdminDashboardTradeService;
import cn.daxpay.open.payment.trade.order.dao.NormalPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.entity.NormalPayOrder;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.report.param.TradeRangeQuery;
import cn.daxpay.open.payment.trade.report.result.TradeOverviewResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/// # 支付查询工具集
///
/// 供 AI 模型调用的只读查询工具, 底层复用既有 Manager/Service.
///
/// ## 线程无关纪律(重要)
/// 流式对话下工具在 Reactive IO 线程执行, ThreadLocal 上下文(PaymentContext/请求属性)不可用,
/// 因此工具必须:
/// - 只依赖入参与 [ToolContext] 注入的身份, 不读任何线程本地状态
/// - 查询只用 NotTenant 变体(运营端工具天然跨商户)
/// - 返回给模型的紧凑文本摘要, 不返回大对象
@Slf4j
@Component
@RequiredArgsConstructor
public class PayQueryTools {

    private final PayTradeManager payTradeManager;
    private final NormalPayOrderManager normalPayOrderManager;
    private final AdminDashboardTradeService adminDashboardTradeService;

    /// 展示时区(GMT+8, 对外信息固定东八区)
    private static final ZoneOffset DISPLAY_OFFSET = ZoneOffset.ofHours(8);

    /// 展示时间格式
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /// 根据资金交易号查询支付交易详情
    @Tool(description = "根据资金交易号(tradeNo)查询一笔支付交易: 标题、金额、实收金额、可退余额、状态、支付时间、商户号、通道信息。当用户提供交易号需要查单时调用")
    public String queryPayTrade(
            @ToolParam(description = "资金交易号 tradeNo") String tradeNo,
            ToolContext toolContext) {
        return payTradeManager.findByTradeNoNotTenant(tradeNo)
                .map(this::formatTrade)
                .orElse("未找到交易号为 " + tradeNo + " 的支付交易。");
    }

    /// 根据平台业务订单号查询支付订单
    @Tool(description = "根据平台业务订单号(orderNo)查询支付订单: 商户订单号、标题、金额、状态、支付时间、通道。当用户提供平台订单号需要查单时调用")
    public String queryPayOrder(
            @ToolParam(description = "平台业务订单号 orderNo") String orderNo,
            ToolContext toolContext) {
        return normalPayOrderManager.findByOrderNoNotTenant(orderNo)
                .map(this::formatOrder)
                .orElse("未找到订单号为 " + orderNo + " 的支付订单。");
    }

    /// 查询全平台今日交易概览
    @Tool(description = "查询全平台今日交易概览: 成交金额与笔数、退款金额与笔数、总下单笔数、上一周期(昨日)对比。当用户询问今日/当天交易额、交易量、退款情况时调用")
    public String todayTradeOverview(ToolContext toolContext) {
        TradeOverviewResult result = adminDashboardTradeService.overview(new TradeRangeQuery().setDate("today"));
        return """
                今日交易概览:
                - 成交金额: %s 元
                - 成交笔数: %s
                - 退款金额: %s 元
                - 退款笔数: %s
                - 总下单笔数: %s
                - 上期(昨日)成交金额: %s 元, 成交笔数: %s
                """.formatted(
                yuan(result.getSuccessAmount()),
                nvl(result.getSuccessCount()),
                yuan(result.getRefundAmount()),
                nvl(result.getRefundCount()),
                nvl(result.getTotalOrders()),
                yuan(result.getPrevSuccessAmount()),
                nvl(result.getPrevSuccessCount()));
    }

    /// 格式化支付交易摘要
    private String formatTrade(PayTrade trade) {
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
                text(trade.getTradeNo()),
                text(trade.getTitle()),
                text(trade.getTradeType()),
                yuan(trade.getAmount()),
                yuan(trade.getPostedAmount()),
                yuan(trade.getRefundableBalance()),
                text(trade.getStatus()),
                time(trade.getPayTime()),
                text(trade.getMchNo()),
                text(trade.getChannel()),
                text(trade.getChannelMchNo()),
                text(trade.getOutOrderNo()));
    }

    /// 格式化支付订单摘要
    private String formatOrder(NormalPayOrder order) {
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
                text(order.getOrderNo()),
                text(order.getBizOrderNo()),
                text(order.getTitle()),
                yuan(order.getAmount()),
                text(order.getStatus()),
                time(order.getPayTime()),
                text(order.getMchNo()),
                text(order.getChannel()),
                text(order.getMethod()));
    }

    /// 金额分转元(保留两位小数)
    private String yuan(Long fen) {
        if (Objects.isNull(fen)) {
            return "0.00";
        }
        return BigDecimal.valueOf(fen)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
                .toPlainString();
    }

    /// 空值兜底
    private String text(String value) {
        return Objects.isNull(value) || value.isBlank() ? "-" : value;
    }

    /// 时间转东八区展示格式
    private String time(OffsetDateTime time) {
        if (Objects.isNull(time)) {
            return "-";
        }
        return time.withOffsetSameInstant(DISPLAY_OFFSET).format(TIME_FORMATTER);
    }

    /// 计数空值兜底
    private long nvl(Long value) {
        return Objects.isNull(value) ? 0L : value;
    }
}
