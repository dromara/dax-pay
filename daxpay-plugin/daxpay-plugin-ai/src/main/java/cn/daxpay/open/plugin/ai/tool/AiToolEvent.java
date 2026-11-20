package cn.daxpay.open.plugin.ai.tool;

/// # 工具执行事件
///
/// 流式对话时经 SSE `event:tool` 下发, 前端用于展示工具执行过程(ThoughtChain 步骤条);
/// start 事件在工具开始执行时发出, end 事件在执行结束时发出(含耗时与成败).
///
/// @param toolName 工具方法名(如 queryPayTrade)
/// @param phase    执行阶段: start-开始执行 / end-执行结束
/// @param costMs   执行耗时毫秒(start 阶段为 null)
/// @param success  是否成功(start 阶段为 null)
public record AiToolEvent(String toolName, String phase, Long costMs, Boolean success) {

    /// 执行阶段: 开始
    public static final String PHASE_START = "start";

    /// 执行阶段: 结束
    public static final String PHASE_END = "end";
}
