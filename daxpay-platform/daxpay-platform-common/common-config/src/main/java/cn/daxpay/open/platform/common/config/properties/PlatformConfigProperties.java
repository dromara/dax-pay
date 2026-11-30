package cn.daxpay.open.platform.common.config.properties;

import cn.daxpay.open.platform.core.util.RsaSignUtil;
import cn.hutool.core.util.StrUtil;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/// # 系统平台配置
///
@Data
@Accessors(chain = true)
@Validated
@ConfigurationProperties(prefix = "daxpay.platform.config")
public class PlatformConfigProperties {
    /// 平台公私钥配置
    @Valid
    private KeyConfig keyConfig = new KeyConfig();

    /// 数据加密配置
    @Valid
    private Encrypt encrypt = new Encrypt();

    /// 沙箱环境全局开关(关闭后不可切换到沙箱, 已在沙箱的产品启动时自动重置为生产)
    private boolean sandboxEnabled = false;

    /// 交易订单定时同步任务全局开关(关闭后交易状态纠正定时任务不生效, 默认开启)
    private boolean tradeSyncEnabled = true;

    /// 投诉通知回调全局开关(关闭后不注册回调地址、不处理回调事件, 默认关闭)
    private boolean complaintCallbackEnabled = false;

    /// 投诉列表轮询间隔(未开启回调的渠道商户, 默认 30 分钟)
    private Duration complaintPollInterval = Duration.ofMinutes(30);

    /// 投诉列表兜底间隔(已开启回调的渠道商户, 默认 6 小时)
    private Duration complaintCallbackFallbackInterval = Duration.ofHours(6);

    /// 投诉列表接口每商户每分钟本地上限(官方 200 次/分钟, 默认取保守值)
    private int complaintListRateLimitPerMinute = 20;

    /// 投诉详情接口每商户每分钟本地上限(官方 6000 次/30 分钟, 默认按官方折算)
    private int complaintDetailRateLimitPerMinute = 200;

    /// 投诉反馈接口(回复/完结)每商户每分钟本地上限(官方 60 次/分钟)
    private int complaintFeedbackRateLimitPerMinute = 60;

    /// 限流冷却基数(连续 429 时按 2 的幂次递增, 默认 15 分钟)
    private Duration complaintRateLimitCooldownBase = Duration.ofMinutes(15);

    /// 限流冷却上限(默认 6 小时)
    private Duration complaintRateLimitCooldownMax = Duration.ofHours(6);

    /// 限流冷却抖动比例(避免多商户同时恢复, 默认 10%)
    private double complaintRateLimitCooldownJitter = 0.1;

    /// 投诉回调去重窗口(覆盖微信 2 小时重试, 默认 3 小时)
    private Duration complaintCallbackDedupeTtl = Duration.ofHours(3);

    /// # 平台公私钥配置
    ///
    @Slf4j
    @Data
    @Accessors(chain = true)
    public static class KeyConfig {
        @NotBlank(message = "{validation.field.publicKey.notBlank}")
        private String publicKey;
        
        @NotBlank(message = "{validation.field.privateKey.notBlank}")
        private String privateKey;

        public KeyConfig setPublicKey(String publicKey) {
            if (StrUtil.isNotBlank(publicKey)) {
                RsaSignUtil.loadPublicKeyFromPem(publicKey);
                log.info("加载平台公钥成功");
            }
            this.publicKey = publicKey;
            return this;
        }

        public KeyConfig setPrivateKey(String privateKey) {
            if (StrUtil.isNotBlank(privateKey)) {
                RsaSignUtil.loadPrivateKeyFromPem(privateKey);
                log.info("加载平台私钥成功");
            }
            this.privateKey = privateKey;
            return this;
        }
    }

    /// # 数据加密配置
    ///
    @Data
    @Accessors(chain = true)
    public static class Encrypt {
        /// 是否开启加密
        private boolean enable = true;
        /// 密钥列表，第一个为当前使用的密钥（用于加密），后续为历史密钥（用于解密）
        private List<EncryptKeyInfo> keys = new ArrayList<>();
    }
}

