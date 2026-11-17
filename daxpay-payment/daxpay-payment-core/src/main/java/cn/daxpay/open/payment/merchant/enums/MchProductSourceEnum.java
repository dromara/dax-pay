package cn.daxpay.open.payment.merchant.enums;

import cn.daxpay.open.platform.core.i18n.I18nSupport;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/// # 商户支付产品授权来源
///
/// 用于运营端商户产品授权页展示"这个产品的可用结论是从哪来的",
/// 便于判断是平台默认放行、平台显式开通还是被平台封禁。
@Getter
@RequiredArgsConstructor
public enum MchProductSourceEnum implements I18nSupport {

    /// 平台默认(无显式配置时默认放行, 仅受平台产品总闸约束)
    PLATFORM_DEFAULT("platform_default"),

    /// 平台开通(显式配置 enable=true)
    PLATFORM_OPEN("platform_open"),

    /// 平台封禁(显式配置 enable=false)
    PLATFORM_BLOCK("platform_block");

    /// 编码
    private final String code;

    /// 翻译 key 前缀
    @Override
    public String getI18nPrefix() {
        return "enum.mchProductSource";
    }

    /// 按编码查找(未命中返回 null)
    public static MchProductSourceEnum findByCode(String code) {
        for (MchProductSourceEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
