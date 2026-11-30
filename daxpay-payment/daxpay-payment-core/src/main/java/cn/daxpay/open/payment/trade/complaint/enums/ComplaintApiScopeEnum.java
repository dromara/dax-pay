package cn.daxpay.open.payment.trade.complaint.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/// # 投诉接口限流范围
///
/// 区分投诉同步/处理链路上被限流的接口类型, 用于按范围独立做 Redis 冷却与分钟限流:
/// - LIST: 查询投诉单列表(定时轮询/手动同步)
/// - DETAIL: 查询投诉单详情与协商历史(回调/未完结刷新)
/// - FEEDBACK: 回复用户留言/反馈处理完成(运营端动作)
@Getter
@RequiredArgsConstructor
public enum ComplaintApiScopeEnum {

    /// 投诉单列表查询
    LIST("list"),
    /// 投诉单详情/协商历史查询
    DETAIL("detail"),
    /// 回复/反馈处理完成
    FEEDBACK("feedback"),
    ;

    /// 编码(用于 Redis key)
    private final String code;
}
