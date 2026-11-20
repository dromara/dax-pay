package cn.daxpay.open.platform.system.service.config.ai;

import cn.daxpay.open.platform.common.i18n.util.I18nUtil;
import cn.daxpay.open.platform.common.json.util.JacksonUtil;
import cn.daxpay.open.platform.core.exception.BizException;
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
import tools.jackson.core.type.TypeReference;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/// # 平台AI模型配置服务
///
/// 管理大模型接入配置, 数据通过加密配置服务进行加密存储(含 API Key).
/// 模型客户端由配置动态构建(不依赖 yml 静态配置), 配置变更后调用方按签名自动重建.
///
/// ## 参数口径
/// - 连接参数: 端点/密钥/模型/超时/重试
/// - 生成参数: temperature/topP/maxTokens/频率与存在惩罚(为空一律不下发, 由模型默认)
/// - 推理参数: reasoningEffort(OpenAI 标准) + extraBody(供应商私有, 如智谱 thinking)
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

    /// 默认请求超时(毫秒)
    public static final int DEFAULT_TIMEOUT_MS = 60000;

    /// 默认失败重试次数
    public static final int DEFAULT_MAX_RETRIES = 2;

    /// 默认不接收思考过程
    public static final boolean DEFAULT_SHOW_REASONING = false;

    /// extraBody 禁止覆盖的协议核心字段(避免误配破坏请求结构)
    private static final List<String> EXTRA_BODY_RESERVED_KEYS = List.of(
            "model", "messages", "stream", "stream_options", "tools", "tool_choice",
            "functions", "function_call", "n", "stop", "temperature", "top_p",
            "max_tokens", "max_completion_tokens", "frequency_penalty", "presence_penalty",
            "response_format", "seed");

    /// 获取AI配置(不存在时创建默认配置)
    ///
    /// 新装默认关闭总开关: AI 属可选增强能力, 需运营显式启用;
    /// 存量配置缺 enabled 字段时按启用处理(见 [PlatformAiConfig#enabled] 注释).
    public PlatformAiConfig getAiConfig() {
        return encryptConfigService.getOrCreateConfig(EncryptPlatformConfigTypeEnum.AI,
                PlatformAiConfig.class,
                new PlatformAiConfig()
                        .setEnabled(false)
                        .setBaseUrl(DEFAULT_BASE_URL)
                        .setModel(DEFAULT_MODEL)
                        .setTemperature(DEFAULT_TEMPERATURE)
                        .setTimeoutMs(DEFAULT_TIMEOUT_MS)
                        .setMaxRetries(DEFAULT_MAX_RETRIES)
                        .setShowReasoning(DEFAULT_SHOW_REASONING));
    }

    /// 获取AI配置(密钥脱敏)
    public PlatformAiConfigResult findAiConfig() {
        return PlatformAiConfigConvert.CONVERT.toResult(this.getAiConfig());
    }

    /// 更新AI配置
    ///
    /// 密钥留空表示保持原值(由 [PlatformAiConfigParam#apiKey] 的反序列化器处理为空值后跳过拷贝).
    /// extraBody 在保存前校验, 非法 JSON 或保留字段直接拒绝.
    /// 其余可空参数按"表单整体提交"语义覆盖: 空值表示恢复默认(不下发), 避免清空后仍保留旧值.
    public void updateAiConfig(PlatformAiConfigParam param) {
        // 掩码串回传防护: 读取接口返回的 apiKey 为脱敏掩码(含*), 原样回传视为未修改, 保持原值
        if (StrUtil.isNotBlank(param.getApiKey()) && param.getApiKey().contains("*")) {
            param.setApiKey(null);
        }
        this.checkExtraBody(param.getExtraBody());
        PlatformAiConfig data = this.getAiConfig();
        // baseUrl/model 必填, apiKey 留空保持原值, 由 MapStruct 的 IGNORE 策略处理
        PlatformAiConfigConvert.CONVERT.copy(param, data);
        data.setEnabled(param.getEnabled());
        data.setTemperature(param.getTemperature());
        data.setTopP(param.getTopP());
        data.setMaxTokens(param.getMaxTokens());
        data.setFrequencyPenalty(param.getFrequencyPenalty());
        data.setPresencePenalty(param.getPresencePenalty());
        data.setTimeoutMs(param.getTimeoutMs());
        data.setMaxRetries(param.getMaxRetries());
        data.setReasoningEffort(param.getReasoningEffort());
        data.setExtraBody(param.getExtraBody());
        data.setShowReasoning(param.getShowReasoning());
        encryptConfigService.updateConfig(EncryptPlatformConfigTypeEnum.AI, data);
    }

    /// 判断AI助手是否启用(总开关为空视为启用, 兼容存量配置)
    public boolean isEnabled(PlatformAiConfig config) {
        return !Boolean.FALSE.equals(config.getEnabled());
    }

    /// 判断AI助手是否启用(总开关)
    public boolean isEnabled() {
        return this.isEnabled(this.getAiConfig());
    }

    /// 判断AI配置是否完整可用(端点/密钥/模型均已配置)
    public boolean isConfigured() {
        return this.isConfigured(this.getAiConfig());
    }

    /// 判断AI配置是否完整可用(端点/密钥/模型均已配置)
    public boolean isConfigured(PlatformAiConfig config) {
        return StrUtil.isNotBlank(config.getBaseUrl())
                && StrUtil.isNotBlank(config.getApiKey())
                && StrUtil.isNotBlank(config.getModel());
    }

    /// 根据配置构建对话客户端(每次新建, 调用方自行决定缓存策略)
    ///
    /// 使用 OpenAI 兼容协议, 端点/密钥/模型全部来自配置(加密库), 不要求 yml 静态配置.
    /// 生成参数为空时不下发, 交由模型默认值, 避免部分端点拒绝空字段.
    public ChatClient buildChatClient(PlatformAiConfig config) {
        var builder = OpenAiChatOptions.builder()
                .baseUrl(config.getBaseUrl())
                .apiKey(config.getApiKey())
                .model(config.getModel())
                .temperature(Objects.nonNull(config.getTemperature()) ? config.getTemperature() : DEFAULT_TEMPERATURE)
                .timeout(Duration.ofMillis(Objects.nonNull(config.getTimeoutMs())
                        ? config.getTimeoutMs() : DEFAULT_TIMEOUT_MS))
                .maxRetries(Objects.nonNull(config.getMaxRetries())
                        ? config.getMaxRetries() : DEFAULT_MAX_RETRIES);
        if (Objects.nonNull(config.getTopP())) {
            builder.topP(config.getTopP());
        }
        if (Objects.nonNull(config.getMaxTokens())) {
            builder.maxTokens(config.getMaxTokens());
        }
        if (Objects.nonNull(config.getFrequencyPenalty())) {
            builder.frequencyPenalty(config.getFrequencyPenalty());
        }
        if (Objects.nonNull(config.getPresencePenalty())) {
            builder.presencePenalty(config.getPresencePenalty());
        }
        if (StrUtil.isNotBlank(config.getReasoningEffort())) {
            builder.reasoningEffort(config.getReasoningEffort());
        }
        if (StrUtil.isNotBlank(config.getExtraBody())) {
            builder.extraBody(this.parseExtraBody(config.getExtraBody()));
        }
        OpenAiChatModel chatModel = OpenAiChatModel.builder()
                .options(builder.build())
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
                .setTemperature(saved.getTemperature())
                .setTopP(saved.getTopP())
                .setMaxTokens(saved.getMaxTokens())
                .setFrequencyPenalty(saved.getFrequencyPenalty())
                .setPresencePenalty(saved.getPresencePenalty())
                .setTimeoutMs(saved.getTimeoutMs())
                .setMaxRetries(saved.getMaxRetries())
                .setReasoningEffort(saved.getReasoningEffort())
                .setExtraBody(saved.getExtraBody())
                .setShowReasoning(saved.getShowReasoning());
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
        if (Objects.nonNull(param.getTopP())) {
            probe.setTopP(param.getTopP());
        }
        if (Objects.nonNull(param.getMaxTokens())) {
            probe.setMaxTokens(param.getMaxTokens());
        }
        if (Objects.nonNull(param.getFrequencyPenalty())) {
            probe.setFrequencyPenalty(param.getFrequencyPenalty());
        }
        if (Objects.nonNull(param.getPresencePenalty())) {
            probe.setPresencePenalty(param.getPresencePenalty());
        }
        if (Objects.nonNull(param.getTimeoutMs())) {
            probe.setTimeoutMs(param.getTimeoutMs());
        }
        if (Objects.nonNull(param.getMaxRetries())) {
            probe.setMaxRetries(param.getMaxRetries());
        }
        if (Objects.nonNull(param.getReasoningEffort())) {
            probe.setReasoningEffort(param.getReasoningEffort());
        }
        if (Objects.nonNull(param.getExtraBody())) {
            probe.setExtraBody(param.getExtraBody());
        }
        if (Objects.nonNull(param.getShowReasoning())) {
            probe.setShowReasoning(param.getShowReasoning());
        }
        return probe;
    }

    /// 保存前的 extraBody 校验(空值直接放行)
    private void checkExtraBody(String extraBody) {
        if (StrUtil.isBlank(extraBody)) {
            return;
        }
        this.parseExtraBody(extraBody);
    }

    /// 解析 extraBody: 必须是 JSON 对象, 且不得包含协议核心字段
    private Map<String, Object> parseExtraBody(String extraBody) {
        Map<String, Object> body;
        try {
            body = JacksonUtil.toBean(extraBody, new TypeReference<Map<String, Object>>() {
            });
        } catch (Exception e) {
            // 通用: AI 配置额外请求参数必须是合法的 JSON 对象
            throw new BizException("error.system.ai.extraBodyInvalid");
        }
        if (Objects.isNull(body)) {
            throw new BizException("error.system.ai.extraBodyInvalid");
        }
        for (String key : EXTRA_BODY_RESERVED_KEYS) {
            if (body.containsKey(key)) {
                // 通用: AI 配置额外请求参数不得覆盖协议字段: {0}
                throw new BizException("error.system.ai.extraBodyReserved", key);
            }
        }
        return body;
    }
}
