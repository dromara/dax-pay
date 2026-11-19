package cn.daxpay.open.plugin.ai.service;

import cn.daxpay.open.platform.core.exception.BizException;
import cn.daxpay.open.platform.system.entity.config.platform.ai.PlatformAiConfig;
import cn.daxpay.open.platform.system.service.config.ai.PlatformAiConfigService;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

import java.util.Objects;

/// # AI 模型客户端工厂
///
/// 按平台加密配置动态构建 [ChatClient] 并按配置签名缓存:
/// 端点/密钥/模型/温度任一变化, 下一次调用自动重建, 无需重启服务.
///
/// 模型参数全部来自数据库配置(不是 yml 静态配置), 因此不使用 Spring AI 的自动配置 starter.
@Slf4j
@Component
@RequiredArgsConstructor
public class AiModelFactory {

    private final PlatformAiConfigService platformAiConfigService;

    /// 当前缓存的客户端(配置签名一致才复用, volatile 保证可见性)
    private volatile CachedClient cached;

    /// 获取对话客户端(配置变化时自动重建)
    public ChatClient getChatClient() {
        PlatformAiConfig config = platformAiConfigService.getAiConfig();
        if (!platformAiConfigService.isEnabled(config)) {
            // AI 助手已关闭: 请前往 系统配置 - AI 配置 启用
            throw new BizException("error.system.ai.disabled");
        }
        if (StrUtil.isBlank(config.getApiKey())) {
            // 通用: AI 模型未配置, 请前往 系统配置 - AI 配置 填写
            throw new BizException("error.system.ai.notConfigured");
        }
        String signature = signature(config);
        CachedClient local = cached;
        if (Objects.nonNull(local) && Objects.equals(local.signature(), signature)) {
            return local.chatClient();
        }
        synchronized (this) {
            local = cached;
            if (Objects.nonNull(local) && Objects.equals(local.signature(), signature)) {
                return local.chatClient();
            }
            ChatClient chatClient = platformAiConfigService.buildChatClient(config);
            cached = new CachedClient(signature, chatClient);
            log.info("AI 模型客户端已构建: baseUrl={}, model={}", config.getBaseUrl(), config.getModel());
            return chatClient;
        }
    }

    /// 配置签名(连接/生成/推理参数任一变化都需重建客户端)
    private String signature(PlatformAiConfig config) {
        return String.join("|",
                StrUtil.nullToEmpty(config.getBaseUrl()),
                StrUtil.nullToEmpty(config.getApiKey()),
                StrUtil.nullToEmpty(config.getModel()),
                String.valueOf(config.getTemperature()),
                String.valueOf(config.getTopP()),
                String.valueOf(config.getMaxTokens()),
                String.valueOf(config.getFrequencyPenalty()),
                String.valueOf(config.getPresencePenalty()),
                String.valueOf(config.getTimeoutMs()),
                String.valueOf(config.getMaxRetries()),
                StrUtil.nullToEmpty(config.getReasoningEffort()),
                StrUtil.nullToEmpty(config.getExtraBody()));
    }

    /// 带签名的客户端缓存
    private record CachedClient(String signature, ChatClient chatClient) {
    }
}
