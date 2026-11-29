package cn.daxpay.open.payment.trade.complaint.enums;

import cn.daxpay.open.platform.core.exception.system.StatusNotExistException;
import cn.daxpay.open.platform.core.i18n.I18nSupport;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

/// # 投诉同步任务状态
///
/// pay_complaint_sync_task.status 的取值集合, 表达一轮同步的整体结果:
/// - RUNNING: 任务已创建, 正在/等待执行;
/// - SUCCESS: 全部匹配的渠道商户同步成功;
/// - PARTIAL: 部分渠道商户失败(其余成功);
/// - FAILED: 全部匹配的渠道商户失败, 或执行过程未预期异常;
/// - SKIPPED: 未获得执行锁(其他任务执行中)或无可同步的渠道商户。
@Getter
@RequiredArgsConstructor
public enum ComplaintSyncStatusEnum implements I18nSupport {

    /// 执行中(任务已创建, 等待/正在执行)
    RUNNING("running"),
    /// 成功(全部渠道商户同步成功)
    SUCCESS("success"),
    /// 部分成功(存在失败渠道商户)
    PARTIAL("partial"),
    /// 失败(全部失败或未预期异常)
    FAILED("failed"),
    /// 跳过(锁冲突或无可同步商户)
    SKIPPED("skipped"),
    ;

    /// 编码
    private final String code;

    /// 翻译 key 前缀
    @Override
    public String getI18nPrefix() {
        return "enum.complaint_sync_status";
    }

    /// 根据编码获取枚举
    public static ComplaintSyncStatusEnum findByCode(String code) {
        return Arrays.stream(values())
                .filter(e -> e.getCode().equals(code))
                .findFirst()
                // 通用: 未知类型: {0}
                .orElseThrow(() -> new StatusNotExistException("error.common.enumUnknown", code));
    }
}
