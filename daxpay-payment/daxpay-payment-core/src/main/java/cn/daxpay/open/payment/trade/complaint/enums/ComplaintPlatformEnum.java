package cn.daxpay.open.payment.trade.complaint.enums;

import cn.daxpay.open.platform.core.exception.system.StatusNotExistException;
import cn.daxpay.open.platform.core.i18n.I18nSupport;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

/// # 投诉平台类型
///
/// 投诉单的第二个维度: 通道(直连/聚合) × 投诉平台(支付宝/微信/抖音) 两个维度正交。
/// 同一投诉平台可由多个通道接入(如支付宝投诉可经直连通道或聚合通道转发), 平台用于
/// 收敛"投诉来自哪个官方平台", 通道用于"经哪个支付通道执行同步/回复"。
/// 字典: complaint_platform
@Getter
@RequiredArgsConstructor
public enum ComplaintPlatformEnum implements I18nSupport {

    /// 支付宝投诉平台
    ALIPAY("alipay"),
    /// 微信投诉平台
    WECHAT("wechat"),
    /// 抖音投诉平台(框架占位, 真实 API 未实现)
    DOUYIN("douyin"),
    ;

    /// 编码
    private final String code;

    /// 翻译 key 前缀
    @Override
    public String getI18nPrefix() {
        return "enum.complaint_platform";
    }

    /// 根据编码获取枚举
    public static ComplaintPlatformEnum findByCode(String code) {
        return Arrays.stream(values())
                .filter(e -> e.getCode().equals(code))
                .findFirst()
                .orElseThrow(() -> new StatusNotExistException("error.common.enumUnknown", code));
    }

    /// 根据编码获取枚举(空值/未知编码返回 null, 供历史数据与空值兜底)
    public static ComplaintPlatformEnum findByCodeOrNull(String code) {
        return Arrays.stream(values())
                .filter(e -> e.getCode().equals(code))
                .findFirst()
                .orElse(null);
    }
}
