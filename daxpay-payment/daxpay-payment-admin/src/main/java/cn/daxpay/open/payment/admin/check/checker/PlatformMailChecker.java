package cn.daxpay.open.payment.admin.check.checker;

import cn.daxpay.open.payment.common.check.checker.AdminConfigChecker;
import cn.daxpay.open.payment.common.check.enums.ConfigCheckCategoryEnum;
import cn.daxpay.open.payment.common.check.model.ConfigCheckItem;
import cn.daxpay.open.platform.system.entity.config.platform.infra.PlatformMailConfig;
import cn.daxpay.open.platform.system.enums.EncryptPlatformConfigTypeEnum;
import cn.daxpay.open.platform.system.service.config.SystemPlatformEncryptConfigService;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

/// # 平台邮件服务配置检查器
///
/// 检测邮件发件箱关键配置是否完整。配置不存在或 SMTP 服务器地址/账号/授权码任一为空时,
/// 业务邮件与通知邮件均无法外发, 属基础能力未就绪, 与 OSS/MQTT 同口径按关键字段级判空告警。
/// 不区分通道开关: 关闭仅表示暂停发送, 发件箱仍需先配置完整才能随时启用。
@Component
@Order(7)
@RequiredArgsConstructor
public class PlatformMailChecker implements AdminConfigChecker {

    private final SystemPlatformEncryptConfigService systemPlatformEncryptConfigService;

    @Override
    public ConfigCheckCategoryEnum getCategory() {
        return ConfigCheckCategoryEnum.PLATFORM_MAIL;
    }

    @Override
    public ConfigCheckItem check() {
        // 只读获取(无记录返回 null), 不触发懒创建写库
        PlatformMailConfig config = systemPlatformEncryptConfigService.getConfig(
                EncryptPlatformConfigTypeEnum.MAIL, PlatformMailConfig.class);
        // 配置不存在, 或发件服务器地址/账号/授权码任一为空 => 告警
        boolean unconfigured = Objects.isNull(config)
                || StrUtil.isBlank(config.getHost())
                || StrUtil.isBlank(config.getUsername())
                || StrUtil.isBlank(config.getPassword());
        if (unconfigured) {
            return ConfigCheckItem.of(
                    ConfigCheckCategoryEnum.PLATFORM_MAIL,
                    ConfigCheckCategoryEnum.PLATFORM_MAIL.getCode(),
                    "configCheck.platformMail.title",
                    "configCheck.platformMail.description",
                    "/system/config/platform",
                    Map.of("tab", "mail")
            );
        }
        return null;
    }
}
