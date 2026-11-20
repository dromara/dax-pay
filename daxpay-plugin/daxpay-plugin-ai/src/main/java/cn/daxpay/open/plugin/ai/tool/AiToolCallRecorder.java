package cn.daxpay.open.plugin.ai.tool;

import org.springframework.ai.chat.model.ToolContext;

import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/// # AI 工具调用记录器
///
/// 轻量静态包装器(不用 AOP): 每个 `@Tool` 方法体用 [#wrap] 包一层,
/// 从 [ToolContext] 取出 service 放入的 `toolCollector`(List&lt;[ToolCallSummary]&gt;)记录执行摘要;
/// 找不到 collector 时(如单测直调)直接执行不影响主流程。
///
/// ## 线程纪律
/// collector 使用 [java.util.concurrent.CopyOnWriteArrayList], 工具在 Reactive IO 线程执行亦可安全追加。
public final class AiToolCallRecorder {

    /// toolContext 中收集器的键
    public static final String COLLECTOR_KEY = "toolCollector";

    /// 错误摘要最大长度(防止异常消息过长污染审计)
    private static final int ERROR_MAX_LENGTH = 200;

    private AiToolCallRecorder() {
    }

    /// 包装工具方法体: 计时 + 成败记录, 异常原样上抛(Spring AI 会把异常转述给模型)
    public static <T> T wrap(ToolContext ctx, String toolName, Supplier<T> body) {
        long start = System.currentTimeMillis();
        try {
            T result = body.get();
            record(ctx, toolName, System.currentTimeMillis() - start, true, null);
            return result;
        } catch (Exception e) {
            record(ctx, toolName, System.currentTimeMillis() - start, false, e.getMessage());
            throw e;
        }
    }

    /// 追加一条摘要(collector 缺失或追加失败均忽略, 不影响工具主流程)
    @SuppressWarnings("unchecked")
    private static void record(ToolContext ctx, String toolName, long costMs, boolean success, String error) {
        try {
            Object collector = Objects.isNull(ctx) ? null : ctx.getContext().get(COLLECTOR_KEY);
            if (collector instanceof List<?> list) {
                String brief = Objects.isNull(error) ? null
                        : error.substring(0, Math.min(error.length(), ERROR_MAX_LENGTH));
                ((List<ToolCallSummary>) list).add(new ToolCallSummary(toolName, costMs, success, brief));
            }
        } catch (Exception ignore) {
            // 记录失败不影响工具结果
        }
    }
}
