package cn.daxpay.open.payment.trade.complaint.enums;

import cn.daxpay.open.platform.core.exception.system.StatusNotExistException;
import cn.daxpay.open.platform.core.i18n.I18nSupport;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

/// # 投诉单统一状态机
///
/// 各通道(支付宝/微信及三方机构)原始投诉状态在通道策略内映射到本状态机,
/// 原始值另存 channelStatus 列, 不参与业务判断。以"能否继续操作"为准设计:
/// PENDING/PROCESSING 可回复与完结, FINISHED 为终态。
/// 字典: complaint_status
@Getter
@RequiredArgsConstructor
public enum ComplaintStatusEnum implements I18nSupport {

    /// 待处理(用户已投诉, 商家尚未回复)
    PENDING("pending"),
    /// 处理中(商家已回复, 协商未完结)
    PROCESSING("processing"),
    /// 已完结(商家反馈完结或通道侧关闭)
    FINISHED("finished"),
    ;

    /// 编码
    private final String code;

    /// 翻译 key 前缀
    @Override
    public String getI18nPrefix() {
        return "enum.complaint_status";
    }

    /// 根据编码获取枚举
    public static ComplaintStatusEnum findByCode(String code) {
        return Arrays.stream(values())
                .filter(e -> e.getCode().equals(code))
                .findFirst()
                .orElseThrow(() -> new StatusNotExistException("error.common.enumUnknown", code));
    }
}
