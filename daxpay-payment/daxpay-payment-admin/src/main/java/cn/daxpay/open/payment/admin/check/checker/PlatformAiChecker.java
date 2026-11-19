package cn.daxpay.open.payment.admin.check.checker;

import cn.daxpay.open.payment.common.check.checker.AdminConfigChecker;
import cn.daxpay.open.payment.common.check.enums.ConfigCheckCategoryEnum;
import cn.daxpay.open.payment.common.check.model.ConfigCheckItem;
import cn.daxpay.open.platform.system.entity.config.platform.ai.PlatformAiConfig;
import cn.daxpay.open.platform.system.enums.EncryptPlatformConfigTypeEnum;
import cn.daxpay.open.platform.system.service.config.SystemPlatformEncryptConfigService;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

/// # 平台 AI 助手配置检查器
///
/// 只在**显式启用**且配置不完整时告警:
/// - `enabled=false` 或为空(存量配置): 视为未规划使用, 不产生待办
/// - 未配置过(无配置记录): 视为未接入, 不产生待办
/// - 显式启用但端点/密钥/模型有缺失: 对话入口不会显示、调用必失败, 属缺陷态需提示
///
/// 与邮件等基础能力不同: 邮件关闭仅表示暂停发送, 发件箱仍需配置完整(验证码/通知依赖);
/// AI 属可选增强能力, 关闭是正常运营决策, 不应占用待办.
@Component
@Order(11)
@RequiredArgsConstructor
public class PlatformAiChecker implements AdminConfigChecker {

    private final SystemPlatformEncryptConfigService systemPlatformEncryptConfigService;

    @Override
    public ConfigCheckCategoryEnum getCategory() {
        return ConfigCheckCategoryEnum.PLATFORM_AI;
    }

    @Override
    public ConfigCheckItem check() {
        // 只读获取(无记录返回 null), 不触发懒创建写库
        PlatformAiConfig config = systemPlatformEncryptConfigService.getConfig(
                EncryptPlatformConfigTypeEnum.AI, PlatformAiConfig.class);
        // 无配置记录或未显式启用(含存量无 enabled 字段) => 视为未规划使用, 不产生待办
        if (Objects.isNull(config) || !Boolean.TRUE.equals(config.getEnabled())) {
            return null;
        }
        boolean configured = StrUtil.isNotBlank(config.getBaseUrl())
                && StrUtil.isNotBlank(config.getApiKey())
                && StrUtil.isNotBlank(config.getModel());
        if (configured) {
            return null;
        }
        return ConfigCheckItem.of(
                ConfigCheckCategoryEnum.PLATFORM_AI,
                ConfigCheckCategoryEnum.PLATFORM_AI.getCode(),
                "configCheck.platformAi.title",
                "configCheck.platformAi.description",
                "/system/config/platform",
                Map.of("tab", "ai")
        );
    }
}
