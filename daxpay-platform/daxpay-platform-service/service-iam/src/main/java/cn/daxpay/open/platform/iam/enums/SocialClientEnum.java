package cn.daxpay.open.platform.iam.enums;

import java.util.Arrays;
import java.util.Optional;

import cn.daxpay.open.platform.system.entity.config.platform.infra.PlatformUrlConfig;
import lombok.AllArgsConstructor;
import lombok.Getter;
import java.util.Objects;

/// # 社交登录身份域编码
///
/// 用于按 client(admin/merchant) 解析端点配置中对应的前端 baseUrl.
/// 仅支持 admin / merchant, 不识别时由业务层拒绝(不再静默回退 admin).
///
@Getter
@AllArgsConstructor
public enum SocialClientEnum {

    /// 运营管理端
    ADMIN("admin") {
        @Override
        public String resolveBaseUrl(PlatformUrlConfig config) {
            return config.getAdminBaseUrl();
        }
    },

    /// 商户管理端
    MERCHANT("merchant") {
        @Override
        public String resolveBaseUrl(PlatformUrlConfig config) {
            return config.getMerchantBaseUrl();
        }
    };

    /// 身份域编码
    private final String code;

    /// 从端点配置中解析当前终端对应的 baseUrl
    public abstract String resolveBaseUrl(PlatformUrlConfig config);

    /// 根据编码查找, 无法识别返回 empty
    public static Optional<SocialClientEnum> findByCode(String code) {
        if (Objects.isNull(code) || code.isBlank()) {
            return Optional.empty();
        }
        return Arrays.stream(values())
            .filter(e -> e.code.equalsIgnoreCase(code))
            .findFirst();
    }
}
