package cn.daxpay.open.plugin.ai.tool;

import cn.daxpay.open.payment.admin.service.dashboard.AdminDashboardTradeService;
import cn.daxpay.open.payment.trade.report.param.TradeRangeQuery;
import cn.daxpay.open.payment.trade.report.result.MerchantRankItemResult;
import cn.daxpay.open.payment.trade.report.result.ProviderDistItemResult;
import cn.daxpay.open.payment.trade.report.result.RefundTrendItemResult;
import cn.daxpay.open.payment.trade.report.result.ProviderSuccessItemResult;
import cn.daxpay.open.payment.trade.report.result.TradeOverviewResult;
import cn.daxpay.open.payment.trade.report.result.TradeTrendItemResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/// # 交易统计工具组
///
/// 全平台交易统计(运营端工作台口径)的只读查询工具, 底层复用 [AdminDashboardTradeService] 原生 SQL 聚合;
/// 金额统一分转元展示, 线程纪律见 [AiToolGroup]。
@Slf4j
@Component
@RequiredArgsConstructor
public class DashboardTools implements AiToolGroup {

    /// 趋势明细最大输出行数(超过时仅展示最近天数, 防止长区间撑爆模型上下文)
    private static final int TREND_MAX_ROWS = 31;

    private final AdminDashboardTradeService adminDashboardTradeService;

    /// 查询交易概览
    @Tool(description = "查询全平台交易概览: 成交金额与笔数、退款金额与笔数、总下单笔数、上一周期对比。统计区间可选快捷值(today-今日/yesterday-昨日, 默认今日)或自定义起止日期。当用户询问交易额、交易量、退款情况时调用")
    public String tradeOverview(
            @ToolParam(required = false, description = "快捷统计区间: today-今日 / yesterday-昨日, 与 dateStart/dateEnd 二选一") String dateRange,
            @ToolParam(required = false, description = "自定义区间开始日期(yyyy-MM-dd, 与 dateEnd 成对传入, 优先于快捷区间)") String dateStart,
            @ToolParam(required = false, description = "自定义区间结束日期(yyyy-MM-dd, 与 dateStart 成对传入)") String dateEnd,
            ToolContext toolContext) {
        return AiToolCallRecorder.wrap(toolContext, "tradeOverview", () -> {
            TradeRangeQuery query = new TradeRangeQuery();
            String rangeLabel;
            if (Objects.nonNull(dateStart) && Objects.nonNull(dateEnd)) {
                // 区间模式: 上期为等长前移
                query.setStart(dateStart).setEnd(dateEnd);
                rangeLabel = dateStart + "~" + dateEnd;
            } else {
                String shortcut = Objects.isNull(dateRange) ? "today" : dateRange;
                query.setDate(shortcut);
                rangeLabel = "yesterday".equalsIgnoreCase(shortcut) ? "昨日" : "今日";
            }
            TradeOverviewResult result = adminDashboardTradeService.overview(query);
            return """
                    交易概览(%s):
                    - 成交金额: %s 元
                    - 成交笔数: %s
                    - 退款金额: %s 元
                    - 退款笔数: %s
                    - 总下单笔数: %s
                    - 上期成交金额: %s 元, 成交笔数: %s
                    """.formatted(
                    rangeLabel,
                    ToolFormatSupport.yuan(result.getSuccessAmount()),
                    ToolFormatSupport.nvl(result.getSuccessCount()),
                    ToolFormatSupport.yuan(result.getRefundAmount()),
                    ToolFormatSupport.nvl(result.getRefundCount()),
                    ToolFormatSupport.nvl(result.getTotalOrders()),
                    ToolFormatSupport.yuan(result.getPrevSuccessAmount()),
                    ToolFormatSupport.nvl(result.getPrevSuccessCount()));
        });
    }

    /// 查询按日交易趋势
    @Tool(description = "查询全平台按日成交趋势: 每天的成交金额与成交笔数。统计区间可选近 N 天(默认 7)或自定义起止日期。当用户问交易走势/环比变化/每天成交情况时调用")
    public String tradeTrend(
            @ToolParam(required = false, description = "近 N 天(含今天), 默认 7, 上限 365") Integer days,
            @ToolParam(required = false, description = "自定义区间开始日期(yyyy-MM-dd, 与 dateEnd 成对传入, 优先于天数)") String dateStart,
            @ToolParam(required = false, description = "自定义区间结束日期(yyyy-MM-dd, 与 dateStart 成对传入)") String dateEnd,
            ToolContext toolContext) {
        return AiToolCallRecorder.wrap(toolContext, "tradeTrend", () -> {
            TradeRangeQuery query = rangeQuery(days, dateStart, dateEnd);
            List<TradeTrendItemResult> items = adminDashboardTradeService.trend(query);
            String rangeLabel = rangeLabel(query, days, dateStart, dateEnd);
            StringBuilder builder = new StringBuilder("按日成交趋势(").append(rangeLabel).append("):\n");
            List<TradeTrendItemResult> shown = items.size() > TREND_MAX_ROWS
                    ? items.subList(items.size() - TREND_MAX_ROWS, items.size()) : items;
            if (shown.size() < items.size()) {
                builder.append("(区间共 ").append(items.size()).append(" 天, 仅展示最近 ")
                        .append(shown.size()).append(" 天)\n");
            }
            for (TradeTrendItemResult item : shown) {
                builder.append("- ").append(ToolFormatSupport.date(item.getDate()))
                        .append(": 成交 ").append(ToolFormatSupport.yuan(item.getAmount()))
                        .append(" 元, ").append(ToolFormatSupport.nvl(item.getCount())).append(" 笔\n");
            }
            return builder.toString();
        });
    }

    /// 查询按日退款趋势
    @Tool(description = "查询全平台按日退款趋势: 每天的退款金额与退款笔数。统计区间可选近 N 天(默认 7)或自定义起止日期。当用户问退款走势/每天退款情况时调用")
    public String refundTrend(
            @ToolParam(required = false, description = "近 N 天(含今天), 默认 7, 上限 365") Integer days,
            @ToolParam(required = false, description = "自定义区间开始日期(yyyy-MM-dd, 与 dateEnd 成对传入, 优先于天数)") String dateStart,
            @ToolParam(required = false, description = "自定义区间结束日期(yyyy-MM-dd, 与 dateStart 成对传入)") String dateEnd,
            ToolContext toolContext) {
        return AiToolCallRecorder.wrap(toolContext, "refundTrend", () -> {
            TradeRangeQuery query = rangeQuery(days, dateStart, dateEnd);
            List<RefundTrendItemResult> items = adminDashboardTradeService.refundTrend(query);
            StringBuilder builder = new StringBuilder("按日退款趋势(")
                    .append(rangeLabel(query, days, dateStart, dateEnd)).append("):\n");
            List<RefundTrendItemResult> shown = items.size() > TREND_MAX_ROWS
                    ? items.subList(items.size() - TREND_MAX_ROWS, items.size()) : items;
            if (shown.size() < items.size()) {
                builder.append("(区间共 ").append(items.size()).append(" 天, 仅展示最近 ")
                        .append(shown.size()).append(" 天)\n");
            }
            for (RefundTrendItemResult item : shown) {
                builder.append("- ").append(ToolFormatSupport.date(item.getDate()))
                        .append(": 退款 ").append(ToolFormatSupport.yuan(item.getAmount()))
                        .append(" 元, ").append(ToolFormatSupport.nvl(item.getCount())).append(" 笔\n");
            }
            return builder.toString();
        });
    }

    /// 查询渠道成功率排行
    @Tool(description = "查询全平台支付渠道成功率排行: 每个支付渠道(如微信/支付宝)的支付成功率百分比(成功笔数/非初始态总笔数)。统计区间可选近 N 天(默认 7)或自定义起止日期。评估通道表现、排查某渠道支付是否异常时调用")
    public String providerSuccess(
            @ToolParam(required = false, description = "近 N 天(含今天), 默认 7, 上限 365") Integer days,
            @ToolParam(required = false, description = "自定义区间开始日期(yyyy-MM-dd, 与 dateEnd 成对传入, 优先于天数)") String dateStart,
            @ToolParam(required = false, description = "自定义区间结束日期(yyyy-MM-dd, 与 dateStart 成对传入)") String dateEnd,
            ToolContext toolContext) {
        return AiToolCallRecorder.wrap(toolContext, "providerSuccess", () -> {
            TradeRangeQuery query = rangeQuery(days, dateStart, dateEnd);
            List<ProviderSuccessItemResult> items = adminDashboardTradeService.providerSuccess(query);
            StringBuilder builder = new StringBuilder("支付渠道成功率(")
                    .append(rangeLabel(query, days, dateStart, dateEnd)).append("):\n");
            if (items.isEmpty()) {
                return builder.append("区间内无支付数据。\n").toString();
            }
            for (ProviderSuccessItemResult item : items) {
                builder.append("- ").append(ToolFormatSupport.text(item.getProvider()))
                        .append(": 成功率 ").append(ToolFormatSupport.percent(item.getRate())).append("%\n");
            }
            return builder.toString();
        });
    }

    /// 查询渠道交易分布
    @Tool(description = "查询全平台支付渠道交易分布: 每个支付渠道(如微信/支付宝)的成交金额与笔数。统计区间可选近 N 天(默认 7)或自定义起止日期。当用户问各通道/各支付方式的交易占比时调用")
    public String providerDist(
            @ToolParam(required = false, description = "近 N 天(含今天), 默认 7, 上限 365") Integer days,
            @ToolParam(required = false, description = "自定义区间开始日期(yyyy-MM-dd, 与 dateEnd 成对传入, 优先于天数)") String dateStart,
            @ToolParam(required = false, description = "自定义区间结束日期(yyyy-MM-dd, 与 dateStart 成对传入)") String dateEnd,
            ToolContext toolContext) {
        return AiToolCallRecorder.wrap(toolContext, "providerDist", () -> {
            TradeRangeQuery query = rangeQuery(days, dateStart, dateEnd);
            List<ProviderDistItemResult> items = adminDashboardTradeService.providerDist(query);
            StringBuilder builder = new StringBuilder("支付渠道交易分布(")
                    .append(rangeLabel(query, days, dateStart, dateEnd)).append("):\n");
            if (items.isEmpty()) {
                return builder.append("区间内无成交数据。\n").toString();
            }
            for (ProviderDistItemResult item : items) {
                builder.append("- ").append(ToolFormatSupport.text(item.getProvider()))
                        .append(": 成交 ").append(ToolFormatSupport.yuan(item.getAmount()))
                        .append(" 元, ").append(ToolFormatSupport.nvl(item.getCount())).append(" 笔\n");
            }
            return builder.toString();
        });
    }

    /// 查询商户交易额排名
    @Tool(description = "查询全平台商户交易额排名(Top N): 每个商户的成交金额、笔数与占比。统计区间可选近 N 天(默认 7)或自定义起止日期, 排名条数默认 10、上限 50。当用户问哪些商户交易量最大时调用")
    public String merchantRank(
            @ToolParam(required = false, description = "排名条数, 默认 10, 上限 50") Integer limit,
            @ToolParam(required = false, description = "近 N 天(含今天), 默认 7, 上限 365") Integer days,
            @ToolParam(required = false, description = "自定义区间开始日期(yyyy-MM-dd, 与 dateEnd 成对传入, 优先于天数)") String dateStart,
            @ToolParam(required = false, description = "自定义区间结束日期(yyyy-MM-dd, 与 dateStart 成对传入)") String dateEnd,
            ToolContext toolContext) {
        return AiToolCallRecorder.wrap(toolContext, "merchantRank", () -> {
            TradeRangeQuery query = rangeQuery(days, dateStart, dateEnd);
            query.setLimit(limit);
            List<MerchantRankItemResult> items = adminDashboardTradeService.merchantRank(query);
            StringBuilder builder = new StringBuilder("商户交易额排名(")
                    .append(rangeLabel(query, days, dateStart, dateEnd)).append("):\n");
            if (items.isEmpty()) {
                return builder.append("区间内无成交商户。\n").toString();
            }
            for (MerchantRankItemResult item : items) {
                builder.append("- ").append(ToolFormatSupport.text(item.getMchNo()))
                        .append(" ").append(ToolFormatSupport.text(item.getMerchantName()))
                        .append(": 成交 ").append(ToolFormatSupport.yuan(item.getAmount()))
                        .append(" 元, ").append(ToolFormatSupport.nvl(item.getOrders()))
                        .append(" 笔, 占比 ").append(ToolFormatSupport.percent(item.getProportion())).append("%\n");
            }
            return builder.toString();
        });
    }

    /// 组装区间查询条件(区间模式优先, 否则按天数)
    private static TradeRangeQuery rangeQuery(Integer days, String dateStart, String dateEnd) {
        TradeRangeQuery query = new TradeRangeQuery();
        if (Objects.nonNull(dateStart) && Objects.nonNull(dateEnd)) {
            query.setStart(dateStart).setEnd(dateEnd);
        } else {
            query.setDays(days);
        }
        return query;
    }

    /// 区间展示标签(与查询条件同口径)
    private static String rangeLabel(TradeRangeQuery query, Integer days, String dateStart, String dateEnd) {
        if (Objects.nonNull(query.getStart()) && Objects.nonNull(query.getEnd())) {
            return query.getStart() + "~" + query.getEnd();
        }
        int effectiveDays = Objects.isNull(days) ? 7 : days;
        return "近 " + effectiveDays + " 天(含今天)";
    }
}
