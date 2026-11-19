package cn.daxpay.open.plugin.ai.service;

import cn.daxpay.open.platform.core.exception.BizException;
import cn.daxpay.open.platform.system.entity.config.platform.ai.PlatformAiConfig;
import cn.daxpay.open.platform.system.service.config.ai.PlatformAiConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/// # AI 助手可用性守卫
///
/// 总开关关闭后 AI 助手整域不可用(对话、重新生成、会话查询与重命名/删除),
/// 各端点入口统一调用 [#check] 拦截; AI 配置页(系统配置 - AI 配置)不属于本域,
/// 关闭状态下仍可读取与修改配置, 避免"关了开关就再也打不开"的死锁.
@Component
@RequiredArgsConstructor
public class AiAvailabilityGuard {

    private final PlatformAiConfigService platformAiConfigService;

    /// 校验 AI 助手已启用且配置完整
    ///
    /// 先判总开关(明确告知已关闭), 再判配置完整性(引导补齐配置);
    /// 只读一次配置, 避免单请求内多次解密反序列化.
    public void check() {
        PlatformAiConfig config = platformAiConfigService.getAiConfig();
        if (!platformAiConfigService.isEnabled(config)) {
            // AI 助手已关闭: 请前往 系统配置 - AI 配置 启用
            throw new BizException("error.system.ai.disabled");
        }
        if (!platformAiConfigService.isConfigured(config)) {
            // 通用: AI 模型未配置, 请前往 系统配置 - AI 配置 填写
            throw new BizException("error.system.ai.notConfigured");
        }
    }

    /// 当前开关与配置状态(前端据此决定入口显隐)
    public AiStatus status() {
        PlatformAiConfig config = platformAiConfigService.getAiConfig();
        return new AiStatus(platformAiConfigService.isEnabled(config),
                platformAiConfigService.isConfigured(config));
    }

    /// AI 助手状态
    ///
    /// @param enabled    是否启用(总开关)
    /// @param configured 配置是否完整(端点/密钥/模型)
    public record AiStatus(boolean enabled, boolean configured) {
    }
}
