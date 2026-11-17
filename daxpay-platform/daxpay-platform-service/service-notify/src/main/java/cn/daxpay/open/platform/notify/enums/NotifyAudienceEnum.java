package cn.daxpay.open.platform.notify.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Locale;

/// 公告发布范围(端级受众)
///
/// 粗粒度语义: 面向"某一类端"的全部用户, 不对单个商户定向.
/// 细粒度定向(单商户/指定用户)走个人消息 [cn.daxpay.open.platform.notify.entity.message.NotifyMessage],
/// 两者职责不重叠: 公告由查询时动态判定受众(新用户能看到历史公告), 个人消息是写入时的收件人快照.
@Getter
@RequiredArgsConstructor
public enum NotifyAudienceEnum {

    /// 全员(运营 + 商户)
    all("ALL", "全员"),
    /// 仅运营端
    admin("ADMIN", "仅运营"),
    /// 仅商户端
    merchant("MERCHANT", "仅商户");
    private final String code;

    /// 中文名称(展示用)
    private final String name;

    /// 判断指定端是否可见该范围的公告
    ///
    /// 空白范围视为全员: 兼容存量数据与调用方未显式传值的场景, 保持原有"全部可见"行为不变.
    /// @param audience 公告发布范围编码
    /// @param clientCode 当前登录用户的端编码(admin/merchant)
    /// @return true=可见
    public static boolean visible(String audience, String clientCode) {
        if (audience == null || audience.isBlank() || all.getCode().equals(audience)) {
            return true;
        }
        return audience.equalsIgnoreCase(clientCode);
    }

    /// 端编码归一化为受众编码
    ///
    /// [cn.daxpay.open.platform.core.enums.client.ClientEnum] 的端编码为小写(admin/merchant),
    /// 本枚举的受众编码为大写; 数据库等值比较大小写敏感, 不归一会导致 audience='MERCHANT' 永远匹配不到 'merchant'.
    /// 所有走 SQL 等值比较的调用点必须先经此归一.
    ///
    /// @param clientCode 端编码(大小写不敏感)
    /// @return 受众编码(大写); 入参为空返回 null(调用方据此退化为仅全员公告可见)
    public static String normalize(String clientCode) {
        if (clientCode == null || clientCode.isBlank()) {
            return null;
        }
        for (NotifyAudienceEnum item : values()) {
            if (item.code.equalsIgnoreCase(clientCode)) {
                return item.code;
            }
        }
        return clientCode.toUpperCase(Locale.ROOT);
    }
}
