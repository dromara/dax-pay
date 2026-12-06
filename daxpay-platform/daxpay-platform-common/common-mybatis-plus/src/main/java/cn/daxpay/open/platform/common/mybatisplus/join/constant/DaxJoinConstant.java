package cn.daxpay.open.platform.common.mybatisplus.join.constant;

/// # 多表查询常量
///
public interface DaxJoinConstant {

    /// Mapper 方法中目标结果类的参数名, 动态结果映射拦截器按此名称读取
    String RESULT_TYPE_CLASS = "daxJoinResultTypeClass";

    /// 主表别名, 所有表统一带别名以消除公共列(id/deleted/create_time 等)歧义
    String MAIN_ALIAS = "t";

    /// join 子表别名前缀, 子表依次使用 t1/t2/t3
    String JOIN_ALIAS_PREFIX = "t";
}
