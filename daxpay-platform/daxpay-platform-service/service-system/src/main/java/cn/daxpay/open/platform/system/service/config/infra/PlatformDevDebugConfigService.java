package cn.daxpay.open.platform.system.service.config.infra;

import cn.daxpay.open.platform.common.config.DeploymentModeResolver;
import cn.daxpay.open.platform.common.config.properties.DeploymentProperties;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.system.convert.config.infra.PlatformDevDebugConfigConvert;
import cn.daxpay.open.platform.system.entity.config.platform.infra.PlatformDevDebugConfig;
import cn.daxpay.open.platform.system.enums.PlatformConfigTypeEnum;
import cn.daxpay.open.platform.system.param.config.infra.PlatformDevDebugConfigParam;
import cn.daxpay.open.platform.system.result.config.infra.PlatformDevDebugConfigResult;
import cn.daxpay.open.platform.system.service.config.SystemPlatformConfigService;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicBoolean;

/// # 开发调试配置服务
///
/// 管理仅非生产环境可用的调试开关与模拟服务地址, 配置完全由界面维护(不读 yml):
/// - 未保存过配置: 使用 [PlatformDevDebugConfig] 的字段默认值, 读取不落库
/// - 界面保存后: 以数据库为准
/// - 恢复默认值: 删除配置行, 回到字段默认值
///
/// 生产模式(推断口径见 [DeploymentModeResolver])三道口子:
/// 写操作直接拒绝(update/reset); 模拟授权运行时强制关闭(即使数据库残留开启状态);
/// mock 授权码兑换在 [cn.daxpay.open.payment.auth.core.MockAuthSimClient] 侧同步校验, 未启用时拒绝处理。
@Slf4j
@Service
@RequiredArgsConstructor
public class PlatformDevDebugConfigService {

    private final SystemPlatformConfigService systemConfigService;

    private final Environment environment;

    /// 生产模式检测到数据库显式保存过开启时只告警一次(避免支付链路每次授权都刷日志)
    private final AtomicBoolean prodMockAuthWarned = new AtomicBoolean(false);

    /// 获取已保存的配置(未保存过返回 null)
    public PlatformDevDebugConfig getSavedConfig() {
        return systemConfigService.getConfig(PlatformConfigTypeEnum.DEV_DEBUG, PlatformDevDebugConfig.class);
    }

    /// 获取当前配置(未保存过时返回带默认值的配置对象, 不做落库初始化)
    public PlatformDevDebugConfig getConfig() {
        PlatformDevDebugConfig saved = this.getSavedConfig();
        return saved == null ? new PlatformDevDebugConfig() : saved;
    }

    /// 模拟授权开关(配置值, 未保存过取默认值; 生产模式的实际生效值见 [#isMockAuthSimActive])
    public boolean isMockAuthSimEnabled() {
        return Boolean.TRUE.equals(this.getConfig().getMockAuthSimEnabled());
    }

    /// mock 子应用基础地址(去尾斜杠, 空值回落内置默认地址)
    public String getMockChannelBaseUrl() {
        return this.normalizeBaseUrl(this.getConfig().getMockChannelBaseUrl());
    }

    /// 模拟授权是否实际生效
    ///
    /// 生产模式强制关闭: 即使配置(默认值或数据库值)为开启也返回 false;
    /// 仅在数据库显式保存过开启时告警一次(内置默认开启不算误配)。
    public boolean isMockAuthSimActive() {
        PlatformDevDebugConfig saved = this.getSavedConfig();
        PlatformDevDebugConfig config = saved == null ? new PlatformDevDebugConfig() : saved;
        if (!Boolean.TRUE.equals(config.getMockAuthSimEnabled())) {
            return false;
        }
        if (!DeploymentModeResolver.isProdMode(environment)) {
            return true;
        }
        if (saved != null && Boolean.TRUE.equals(saved.getMockAuthSimEnabled())
                && this.prodMockAuthWarned.compareAndSet(false, true)) {
            log.warn("开发调试配置中模拟授权开关为开启状态, 但当前为生产模式(PROD), 运行时已强制关闭");
        }
        return false;
    }

    /// 获取开发调试配置(开关回显实际生效值, 生产模式恒为 false)
    public PlatformDevDebugConfigResult findConfig() {
        PlatformDevDebugConfig config = this.getConfig();
        DeploymentProperties.Mode mode = DeploymentModeResolver.resolve(environment);
        PlatformDevDebugConfigResult result = PlatformDevDebugConfigConvert.CONVERT.toResult(config);
        result.setMockAuthSimEnabled(mode != DeploymentProperties.Mode.PROD
                && Boolean.TRUE.equals(config.getMockAuthSimEnabled()));
        result.setMockChannelBaseUrl(this.normalizeBaseUrl(config.getMockChannelBaseUrl()));
        result.setDeploymentMode(mode.name());
        return result;
    }

    /// 更新开发调试配置(生产模式拒绝)
    public void update(PlatformDevDebugConfigParam param) {
        this.checkEditable();
        PlatformDevDebugConfig data = new PlatformDevDebugConfig()
                .setMockAuthSimEnabled(param.getMockAuthSimEnabled())
                .setMockChannelBaseUrl(StrUtil.trimToNull(param.getMockChannelBaseUrl()));
        systemConfigService.updateConfig(PlatformConfigTypeEnum.DEV_DEBUG, data);
        log.info("更新开发调试配置: mockAuthSimEnabled={}, mockChannelBaseUrl={}",
                data.getMockAuthSimEnabled(), data.getMockChannelBaseUrl());
    }

    /// 恢复默认值(删除数据库配置, 生产模式拒绝)
    public void reset() {
        this.checkEditable();
        systemConfigService.deleteConfig(PlatformConfigTypeEnum.DEV_DEBUG);
        log.info("已删除开发调试配置, 恢复为默认值");
    }

    /// mock 子应用地址归一: 去空白/尾斜杠, 空值回落内置默认地址
    private String normalizeBaseUrl(String url) {
        return StrUtil.removeSuffix(
                StrUtil.blankToDefault(StrUtil.trimToNull(url),
                        PlatformDevDebugConfig.DEFAULT_MOCK_CHANNEL_BASE_URL), "/");
    }

    /// 非生产模式才可写
    private void checkEditable() {
        if (DeploymentModeResolver.isProdMode(environment)) {
            // 系统: 开发调试配置仅允许非生产环境修改
            throw new BizInfoException("error.system.dev_debug.prodReadOnly");
        }
    }
}
