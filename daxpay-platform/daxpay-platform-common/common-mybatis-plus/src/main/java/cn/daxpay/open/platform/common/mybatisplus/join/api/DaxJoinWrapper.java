package cn.daxpay.open.platform.common.mybatisplus.join.api;

/// # 多表查询 Wrapper 标记接口
///
/// 动态结果映射拦截器据此识别连表查询参数; join 段由 [getSqlJoin] 提供。
///
public interface DaxJoinWrapper {

    /// join 段 SQL(如 `LEFT JOIN sys_user t1 ON t1.id = t.user_id AND t1.deleted = false`)
    ///
    /// 无 join 时返回空串。
    String getSqlJoin();
}
