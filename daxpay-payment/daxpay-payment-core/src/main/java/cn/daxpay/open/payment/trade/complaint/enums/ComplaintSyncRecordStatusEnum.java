package cn.daxpay.open.payment.trade.complaint.enums;

import cn.daxpay.open.platform.core.exception.system.StatusNotExistException;
import cn.daxpay.open.platform.core.i18n.I18nSupport;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

/// # 投诉同步明细状态
///
/// pay_complaint_sync_record.status 的取值集合, 表达单个渠道商户在一轮同步中的结果:
/// SUCCESS 拉取落库成功, FAILED 通道调用或落库异常,
/// SKIPPED 跳过(通道未接入投诉能力/通道限流冷却中/本地分钟限流/未到同步时间)。
@Getter
@RequiredArgsConstructor
public enum ComplaintSyncRecordStatusEnum implements I18nSupport {

    /// 成功(已拉取并落库)
    SUCCESS("success"),
    /// 失败(通道调用/落库异常)
    FAILED("failed"),
    /// 跳过(通道未接入投诉能力/限流冷却等)
    SKIPPED("skipped"),
    ;

    /// 编码
    private final String code;

    /// 翻译 key 前缀
    @Override
    public String getI18nPrefix() {
        return "enum.complaint_sync_record_status";
    }

    /// 根据编码获取枚举
    public static ComplaintSyncRecordStatusEnum findByCode(String code) {
        return Arrays.stream(values())
                .filter(e -> e.getCode().equals(code))
                .findFirst()
                // 通用: 未知类型: {0}
                .orElseThrow(() -> new StatusNotExistException("error.common.enumUnknown", code));
    }
}
