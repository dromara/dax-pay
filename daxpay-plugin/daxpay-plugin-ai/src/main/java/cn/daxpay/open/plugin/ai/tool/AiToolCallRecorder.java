package cn.daxpay.open.plugin.ai.tool;

import org.springframework.ai.chat.model.ToolContext;

import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/// # AI 工具调用记录器
///
/// 轻量静态包装器(不用 AOP): 每个 `@Tool` 方法体用 [#wrap] 包一层,
/// 从 [ToolContext] 取出 service 放入的 `toolCollector`([AiToolCallCollector])记录执行摘要并回调执行事件;
/// 找不到 collector 时(如单测直调)直接执行不影响主流程, 兼容旧 `List&lt;[ToolCallSummary]&gt;` 形态(仅记摘要不发事件).
///
/// ## 线程纪律
/// 收集器内部使用 [java.util.concurrent.CopyOnWriteArrayList], 工具在 Reactive IO 线程执行亦可安全追加。
public final class AiToolCallRecorder {

    /// toolContext 中收集器的键
    public static final String COLLECTOR_KEY = "toolCollector";

    /// 错误摘要最大长度(防止异常消息过长污染审计)
    private static final int ERROR_MAX_LENGTH = 200;

    private AiToolCallRecorder() {
    }

    /// 包装工具方法体: 计时 + 成败记录 + 执行事件回调(start/end), 异常原样上抛(Spring AI 会把异常转述给模型)
    public static <T> T wrap(ToolContext ctx, String toolName, Supplier<T> body) {
        long start = System.currentTimeMillis();
        // collector 缺失时开始事件也不发, 与结束事件保持成对
        AiToolCallCollector collector = findCollector(ctx);
        if (Objects.nonNull(collector)) {
            collector.onStart(toolName);
        }
        try {
            T result = body.get();
            record(ctx, collector, toolName, System.currentTimeMillis() - start, true, null);
            return result;
        } catch (Exception e) {
            record(ctx, collector, toolName, System.currentTimeMillis() - start, false, e.getMessage());
            throw e;
        }
    }

    /// 解析 toolContext 中的收集器(仅认 [AiToolCallCollector] 形态; 解析失败返回 null)
    private static AiToolCallCollector findCollector(ToolContext ctx) {
        try {
            Object value = Objects.isNull(ctx) ? null : ctx.getContext().get(COLLECTOR_KEY);
            if (value instanceof AiToolCallCollector collector) {
                return collector;
            }
        } catch (Exception ignore) {
            // 解析失败不影响工具主流程
        }
        return null;
    }

    /// 追加一条摘要并回调结束事件(collector 缺失或记录失败均忽略, 不影响工具主流程);
    /// 兼容旧 `List<ToolCallSummary>` 收集形态: 仅追加摘要, 不发执行事件
    @SuppressWarnings("unchecked")
    private static void record(ToolContext ctx, AiToolCallCollector collector, String toolName,
                               long costMs, boolean success, String error) {
        try {
            String brief = Objects.isNull(error) ? null
                    : error.substring(0, Math.min(error.length(), ERROR_MAX_LENGTH));
            ToolCallSummary summary = new ToolCallSummary(toolName, costMs, success, brief);
            if (Objects.nonNull(collector)) {
                collector.onEnd(summary);
                return;
            }
            Object value = Objects.isNull(ctx) ? null : ctx.getContext().get(COLLECTOR_KEY);
            if (value instanceof List<?> list) {
                ((List<ToolCallSummary>) list).add(summary);
            }
        } catch (Exception ignore) {
            // 记录失败不影响工具结果
        }
    }
}
