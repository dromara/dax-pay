package cn.daxpay.open.plugin.ai.service;

import cn.daxpay.open.plugin.ai.tool.PayQueryTools;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/// # AI 对话服务
///
/// 编排模型调用与工具调用, 工具由 [PayQueryTools] 提供(只读).
/// 一期只做同步与流式两种对话形态, 不做会话持久化.
@Slf4j
@Service
@RequiredArgsConstructor
public class AiChatService {

    private final AiModelFactory aiModelFactory;
    private final PayQueryTools payQueryTools;

    /// 伪流式切片长度(按 Unicode 码点计数)
    private static final int STREAM_CHUNK_SIZE = 4;

    /// 伪流式切片间隔(毫秒)
    private static final long STREAM_CHUNK_DELAY_MILLIS = 15;

    /// 系统提示词
    private static final String SYSTEM_PROMPT = """
            你是 DaxPay 支付平台的运营助理, 服务对象是平台运营人员。
            ## 能力
            你可以调用工具查询: 1) 按资金交易号查支付交易; 2) 按平台订单号查支付订单; 3) 全平台今日交易概览。
            ## 规则
            1. 涉及具体数据时必须先调用工具, 禁止编造; 工具返回"未找到"时如实告知用户
            2. 回答简洁, 使用 Markdown 格式, 金额单位转换为元并保留两位小数
            3. 用户问题与支付业务无关时, 礼貌说明你只能协助支付平台相关问题
            4. 工具调用失败时说明原因, 不要假装成功
            """;

    /// 同步对话(含工具调用)
    ///
    /// @param message 用户消息
    /// @param userId  当前用户 id, 通过 [Map] 形式的 ToolContext 传给工具(不经过模型)
    public String chat(String message, Long userId) {
        ChatClient chatClient = aiModelFactory.getChatClient();
        return chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user(message)
                // 工具方法声明了 ToolContext 参数, 必须显式传入, 否则工具执行时报 "ToolContext is required"
                .toolContext(Map.of("userId", userId))
                .tools(payQueryTools)
                .call()
                .content();
    }

    /// 流式对话(返回文本增量)
    ///
    /// 2026-11-19: Spring AI 2.0.2 的 [OpenAiChatModel$ChunkMerger] 要求每个流式 tool_call 分片
    /// 都自带非空 id 与 function.name, 而 OpenAI 兼容端点(如智谱 GLM)按 OpenAI 协议只在首片下发
    /// id/name、后续分片仅带 arguments 增量, 合并时抛 "Tool call id is missing"(GitHub issue #4794),
    /// 导致"流式 + 工具调用"组合不可用.
    /// 因此此处降级为"同步执行 + 切片下行": 对前端仍是同一套 SSE 事件流, 工具调用稳定;
    /// 待 Spring AI 修复该问题后, 将本方法恢复为 `.stream().content()` 即可(其余代码不变).
    public Flux<String> chatStream(String message, Long userId) {
        return Flux.defer(() -> {
            String content = StrUtil.nullToEmpty(chat(message, userId));
            return Flux.fromIterable(splitForStream(content))
                    .delayElements(Duration.ofMillis(STREAM_CHUNK_DELAY_MILLIS));
        });
    }

    /// 按 Unicode 码点切片, 避免把代理对(emoji 等)截断成半个字符
    private List<String> splitForStream(String content) {
        List<String> chunks = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        int count = 0;
        for (int i = 0; i < content.length(); ) {
            int codePoint = content.codePointAt(i);
            current.appendCodePoint(codePoint);
            i += Character.charCount(codePoint);
            if (++count >= STREAM_CHUNK_SIZE) {
                chunks.add(current.toString());
                current.setLength(0);
                count = 0;
            }
        }
        if (!current.isEmpty()) {
            chunks.add(current.toString());
        }
        return chunks;
    }
}
