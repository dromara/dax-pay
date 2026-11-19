package cn.daxpay.open.platform.system.service.config.ai;

import cn.daxpay.open.platform.common.i18n.util.I18nUtil;
import cn.daxpay.open.platform.system.convert.config.ai.PlatformAiConfigConvert;
import cn.daxpay.open.platform.system.entity.config.platform.ai.PlatformAiConfig;
import cn.daxpay.open.platform.system.enums.EncryptPlatformConfigTypeEnum;
import cn.daxpay.open.platform.system.param.config.ai.PlatformAiConfigParam;
import cn.daxpay.open.platform.system.result.config.ai.AiConfigCheckResult;
import cn.daxpay.open.platform.system.result.config.ai.PlatformAiConfigResult;
import cn.daxpay.open.platform.system.service.config.SystemPlatformEncryptConfigService;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.stereotype.Service;

import java.util.Objects;

/// # 平台AI模型配置服务
///
/// 管理大模型接入配置, 数据通过加密配置服务进行加密存储(含 API Key).
/// 模型客户端由配置动态构建(不依赖 yml 静态配置), 配置变更后调用方按签名自动重建.
@Slf4j
@Service
@RequiredArgsConstructor
public class PlatformAiConfigService {

    private final SystemPlatformEncryptConfigService encryptConfigService;

    /// 默认服务端点: 智谱开放平台 OpenAI 兼容端点
    public static final String DEFAULT_BASE_URL = "https://open.bigmodel.cn/api/paas/v4";

    /// 默认模型
    public static final String DEFAULT_MODEL = "glm-4.7";

    /// 默认采样温度
    public static final double DEFAULT_TEMPERATURE = 0.7;

    /// 获取AI配置(不存在时创建默认配置)
    public PlatformAiConfig getAiConfig() {
        return encryptConfigService.getOrCreateConfig(EncryptPlatformConfigTypeEnum.AI,
                PlatformAiConfig.class,
                new PlatformAiConfig()
                        .setBaseUrl(DEFAULT_BASE_URL)
                        .setModel(DEFAULT_MODEL)
                        .setTemperature(DEFAULT_TEMPERATURE));
    }

    /// 获取AI配置(密钥脱敏)
    public PlatformAiConfigResult findAiConfig() {
        return PlatformAiConfigConvert.CONVERT.toResult(this.getAiConfig());
    }

    /// 更新AI配置
    ///
    /// 密钥留空表示保持原值(由 [PlatformAiConfigParam#apiKey] 的反序列化器处理为空值后跳过拷贝)
    public void updateAiConfig(PlatformAiConfigParam param) {
        PlatformAiConfig data = this.getAiConfig();
        PlatformAiConfigConvert.CONVERT.copy(param, data);
        encryptConfigService.updateConfig(EncryptPlatformConfigTypeEnum.AI, data);
    }

    /// 判断AI配置是否完整可用(端点/密钥/模型均已配置)
    public boolean isConfigured() {
        PlatformAiConfig config = this.getAiConfig();
        return StrUtil.isNotBlank(config.getBaseUrl())
                && StrUtil.isNotBlank(config.getApiKey())
                && StrUtil.isNotBlank(config.getModel());
    }

    /// 根据配置构建对话客户端(每次新建, 调用方自行决定缓存策略)
    ///
    /// 使用 OpenAI 兼容协议, 端点/密钥/模型全部来自配置(加密库), 不要求 yml 静态配置.
    public ChatClient buildChatClient(PlatformAiConfig config) {
        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .baseUrl(config.getBaseUrl())
                .apiKey(config.getApiKey())
                .model(config.getModel())
                .temperature(Objects.nonNull(config.getTemperature()) ? config.getTemperature() : DEFAULT_TEMPERATURE)
                .build();
        OpenAiChatModel chatModel = OpenAiChatModel.builder()
                .options(options)
                .build();
        return ChatClient.builder(chatModel).build();
    }

    /// 检查AI模型连通性
    ///
    /// 基于表单参数合并已存配置(密钥留空时使用库中已存密钥), 发送一次最小对话请求验证端点/密钥/模型真实可用.
    /// 使用临时客户端, 不影响调用方缓存的客户端.
    public AiConfigCheckResult check(PlatformAiConfigParam param) {
        PlatformAiConfig probe = this.mergeForCheck(this.getAiConfig(), param);
        if (StrUtil.hasBlank(probe.getBaseUrl(), probe.getApiKey(), probe.getModel())) {
            return AiConfigCheckResult.fail(I18nUtil.get("error.system.ai.incomplete"));
        }
        long start = System.currentTimeMillis();
        try {
            String reply = this.buildChatClient(probe).prompt()
                    .user("请回复: OK")
                    .call()
                    .content();
            long latency = System.currentTimeMillis() - start;
            log.info("AI 模型连通性检查通过: baseUrl={}, model={}, latency={}ms",
                    probe.getBaseUrl(), probe.getModel(), latency);
            return AiConfigCheckResult.ok(
                            I18nUtil.get("error.system.ai.checkSuccess", String.valueOf(latency)), latency)
                    .setReply(StrUtil.maxLength(reply, 100));
        } catch (Exception e) {
            long latency = System.currentTimeMillis() - start;
            log.warn("AI 模型连通性检查失败: baseUrl={}, model={}, msg={}",
                    probe.getBaseUrl(), probe.getModel(), e.getMessage());
            return AiConfigCheckResult.fail(
                    I18nUtil.get("error.system.ai.checkFailed", StrUtil.maxLength(e.getMessage(), 300)), latency);
        }
    }

    /// 合并探测用配置: 表单非空字段覆盖库配置; 密钥仅在表单显式传入时覆盖
    private PlatformAiConfig mergeForCheck(PlatformAiConfig saved, PlatformAiConfigParam param) {
        PlatformAiConfig probe = new PlatformAiConfig()
                .setBaseUrl(saved.getBaseUrl())
                .setApiKey(saved.getApiKey())
                .setModel(saved.getModel())
                .setTemperature(saved.getTemperature());
        if (Objects.isNull(param)) {
            return probe;
        }
        if (StrUtil.isNotBlank(param.getBaseUrl())) {
            probe.setBaseUrl(param.getBaseUrl());
        }
        if (StrUtil.isNotBlank(param.getApiKey())) {
            probe.setApiKey(param.getApiKey());
        }
        if (StrUtil.isNotBlank(param.getModel())) {
            probe.setModel(param.getModel());
        }
        if (Objects.nonNull(param.getTemperature())) {
            probe.setTemperature(param.getTemperature());
        }
        return probe;
    }
}
