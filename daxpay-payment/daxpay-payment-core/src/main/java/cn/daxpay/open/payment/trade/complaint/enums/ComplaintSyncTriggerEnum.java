package cn.daxpay.open.payment.trade.complaint.enums;

import cn.daxpay.open.platform.core.exception.system.StatusNotExistException;
import cn.daxpay.open.platform.core.i18n.I18nSupport;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

/// # 投诉同步触发方式
///
/// pay_complaint_sync_task.trigger_type 的取值集合, 区分任务来源:
/// AUTO 由定时任务发起(每 30 分钟近 7 天轮询), AUTO_DEEP 由定时任务发起(每日一次近 30 天深度补拉),
/// MANUAL 由运营端手动触发或按失败明细重试发起,
/// CALLBACK 由通道投诉通知回调触发(按商户维度定向同步)。
@Getter
@RequiredArgsConstructor
public enum ComplaintSyncTriggerEnum implements I18nSupport {

    /// 定时任务(每 30 分钟全量轮询)
    AUTO("auto"),
    /// 定时深度补拉(每日一次, 覆盖近 30 个自然日)
    AUTO_DEEP("auto_deep"),
    /// 运营端手动触发(可带参数, 也可按失败明细重试)
    MANUAL("manual"),
    /// 通道投诉回调触发(定向同步单个渠道商户)
    CALLBACK("callback"),
    ;

    /// 编码
    private final String code;

    /// 翻译 key 前缀
    @Override
    public String getI18nPrefix() {
        return "enum.complaint_sync_trigger";
    }

    /// 根据编码获取枚举
    public static ComplaintSyncTriggerEnum findByCode(String code) {
        return Arrays.stream(values())
                .filter(e -> e.getCode().equals(code))
                .findFirst()
                // 通用: 未知类型: {0}
                .orElseThrow(() -> new StatusNotExistException("error.common.enumUnknown", code));
    }
}
