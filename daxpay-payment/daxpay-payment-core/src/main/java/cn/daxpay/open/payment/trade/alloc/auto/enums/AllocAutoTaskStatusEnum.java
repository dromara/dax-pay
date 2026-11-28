package cn.daxpay.open.payment.trade.alloc.auto.enums;

import cn.daxpay.open.platform.core.exception.system.StatusNotExistException;
import cn.daxpay.open.platform.core.i18n.I18nSupport;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.Objects;

/// # 自动分账任务状态
///
/// pay_alloc_auto_task.status 的取值集合, 标识单笔自动分账任务的执行生命周期:
/// - pending: 支付成功后建任务, 等待延迟消息/兜底补发触发;
/// - processing: 消费侧 CAS 抢占成功, 正在校验与发起分账;
/// - done: 分账单已创建(结果成功/失败/未知由分账单状态机负责, 任务只表达"是否已发起");
/// - skipped: 无需分账(已人工处理/已全额退款/规则停用/无适用接收方/可分金额不足等);
/// - failed: 建单前异常或通道明确拒绝, 可人工重新执行。
///
/// 状态迁移:
/// - pending → processing(消费 CAS)
/// - processing → done / skipped / failed(终态)
/// - processing → pending(在途退款改期, exec_count 累加)
/// 字典: alloc_auto_task_status
@Getter
@RequiredArgsConstructor
public enum AllocAutoTaskStatusEnum implements I18nSupport {

    /// 待执行(延迟消息未到期或改期待重投)
    PENDING("pending"),
    /// 执行中(已抢占, 正在发起分账)
    PROCESSING("processing"),
    /// 完成(分账单已创建)
    DONE("done"),
    /// 跳过(不需要分账)
    SKIPPED("skipped"),
    /// 失败(建单前异常, 可重新执行)
    FAILED("failed"),
    ;

    private final String code;

    @Override
    public String getI18nPrefix() {
        return "enum.alloc_auto_task_status";
    }

    /// 根据编码获取枚举
    public static AllocAutoTaskStatusEnum findByCode(String code) {
        return Arrays.stream(values())
                .filter(e -> e.getCode().equals(code))
                .findFirst()
                // 通用: 该分账订单状态不存在: {0}
                .orElseThrow(() -> new StatusNotExistException("error.common.allocOrderStatusNotExist", code));
    }

    /// 根据编码获取枚举(未知编码返回 null, 结果装配等容错场景使用)
    public static AllocAutoTaskStatusEnum findByCodeOrNull(String code) {
        if (Objects.isNull(code)) {
            return null;
        }
        return Arrays.stream(values())
                .filter(e -> e.getCode().equals(code))
                .findFirst()
                .orElse(null);
    }
}
