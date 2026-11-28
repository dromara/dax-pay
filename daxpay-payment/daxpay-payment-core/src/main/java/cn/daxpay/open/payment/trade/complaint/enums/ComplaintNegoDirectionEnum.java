package cn.daxpay.open.payment.trade.complaint.enums;

import cn.daxpay.open.platform.core.exception.system.StatusNotExistException;
import cn.daxpay.open.platform.core.i18n.I18nSupport;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

/// # 投诉协商方向
///
/// 协商时间线上的消息归属: 用户留言、商户自行回复、平台运营代商户回复。
/// 字典: complaint_nego_direction
@Getter
@RequiredArgsConstructor
public enum ComplaintNegoDirectionEnum implements I18nSupport {

    /// 用户留言
    USER("user"),
    /// 商户回复
    MERCHANT("merchant"),
    /// 平台代为回复
    PLATFORM("platform"),
    ;

    /// 编码
    private final String code;

    /// 翻译 key 前缀
    @Override
    public String getI18nPrefix() {
        return "enum.complaint_nego_direction";
    }

    /// 根据编码获取枚举
    public static ComplaintNegoDirectionEnum findByCode(String code) {
        return Arrays.stream(values())
                .filter(e -> e.getCode().equals(code))
                .findFirst()
                .orElseThrow(() -> new StatusNotExistException("error.common.enumUnknown", code));
    }
}
