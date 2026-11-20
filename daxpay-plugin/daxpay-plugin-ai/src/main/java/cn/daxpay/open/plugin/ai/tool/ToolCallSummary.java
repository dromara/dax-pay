package cn.daxpay.open.plugin.ai.tool;

/// # 单次工具调用摘要
///
/// 由 [AiToolCallRecorder] 在工具执行处记录, 随对话审计落库([cn.daxpay.open.plugin.ai.service.AiAuditService]),
/// 只记工具名/耗时/成败与错误摘要, 不记入参与返回内容(避免敏感数据落审计).
///
/// @param toolName 工具方法名(如 queryPayTrade)
/// @param costMs   执行耗时(毫秒)
/// @param success  是否成功
/// @param error    失败时的错误摘要(成功为 null)
public record ToolCallSummary(String toolName, long costMs, boolean success, String error) {

    /// 审计展示形态: 成功 `queryPayTrade(123ms)` / 失败 `queryRefundOrder(45ms,失败: xxx)`
    public String summary() {
        if (success) {
            return toolName + "(" + costMs + "ms)";
        }
        return toolName + "(" + costMs + "ms,失败: " + (error == null ? "未知错误" : error) + ")";
    }
}
