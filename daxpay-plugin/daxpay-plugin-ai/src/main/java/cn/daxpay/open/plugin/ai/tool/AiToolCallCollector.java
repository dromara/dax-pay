package cn.daxpay.open.plugin.ai.tool;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/// # 工具执行收集器
///
/// 一轮对话一个实例, 由调用方(controller)创建并经 toolContext 传入工具线程:
/// - 执行摘要落 [summaries], 对话结束时随审计落库(见 [cn.daxpay.open.plugin.ai.service.AiAuditService])
/// - 执行事件(start/end)经可选 [eventListener] 回调下发, 流式路径转 SSE `event:tool`, 同步路径不设监听器
///
/// 事件回调与摘要追加均吞异常: 收集器任何失败不影响工具主流程.
///
/// ## 线程纪律
/// 摘要使用 [java.util.concurrent.CopyOnWriteArrayList], 工具在 Reactive IO 线程执行亦可安全追加;
/// 监听器声明为 volatile, 流式路径在订阅时注入、工具线程读取, 无锁可见.
public class AiToolCallCollector {

    /// 工具执行摘要(审计读取)
    private final List<ToolCallSummary> summaries = new CopyOnWriteArrayList<>();

    /// 执行事件监听器(流式路径注入, 同步路径为空)
    private volatile Consumer<AiToolEvent> eventListener;

    public AiToolCallCollector() {
    }

    public AiToolCallCollector(Consumer<AiToolEvent> eventListener) {
        this.eventListener = eventListener;
    }

    /// 注入执行事件监听器(流式路径在订阅时注入, 替换此前无监听器的降级形态)
    public void setEventListener(Consumer<AiToolEvent> eventListener) {
        this.eventListener = eventListener;
    }

    /// 工具开始执行: 有监听器时回调 start 事件(无摘要可记)
    public void onStart(String toolName) {
        emit(new AiToolEvent(toolName, AiToolEvent.PHASE_START, null, null));
    }

    /// 工具执行结束: 追加摘要并回调 end 事件(含耗时与成败)
    public void onEnd(ToolCallSummary summary) {
        try {
            summaries.add(summary);
        } catch (Exception ignore) {
            // 摘要追加失败不影响工具主流程
        }
        emit(new AiToolEvent(summary.toolName(), AiToolEvent.PHASE_END, summary.costMs(), summary.success()));
    }

    /// 已收集的执行摘要快照(审计读取)
    public List<ToolCallSummary> getSummaries() {
        return List.copyOf(summaries);
    }

    /// 回调执行事件(无监听器或回调失败均忽略)
    private void emit(AiToolEvent event) {
        Consumer<AiToolEvent> listener = this.eventListener;
        if (Objects.isNull(listener)) {
            return;
        }
        try {
            listener.accept(event);
        } catch (Exception ignore) {
            // 事件回调失败不影响工具主流程
        }
    }
}
