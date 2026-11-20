package cn.daxpay.open.plugin.ai.tool;

/// # AI 工具组标记接口
///
/// 空标记接口: 实现类自动聚合注册到 ChatClient(见 [cn.daxpay.open.plugin.ai.service.AiChatService]),
/// 新增工具组只需实现本接口并声明为 `@Component`, 无需改动注册代码。
///
/// ## 线程无关纪律(重要)
/// 流式对话下工具在 Reactive IO 线程执行, ThreadLocal 上下文(PaymentContext/请求属性)不可用,
/// 实现类必须:
/// - 只依赖入参与 [org.springframework.ai.chat.model.ToolContext] 注入的身份, 不读任何线程本地状态
/// - 查询只用 NotTenant 变体或旁路表(运营端工具天然跨商户)
/// - 返回给模型的紧凑文本摘要, 不返回大对象
public interface AiToolGroup {
}
