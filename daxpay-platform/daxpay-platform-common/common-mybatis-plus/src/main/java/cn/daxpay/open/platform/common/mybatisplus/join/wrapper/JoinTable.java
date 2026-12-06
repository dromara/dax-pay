package cn.daxpay.open.platform.common.mybatisplus.join.wrapper;

import lombok.Data;

/// # join 表元数据
///
@Data
public class JoinTable {

    /// join 的表实体类型
    private Class<?> joinClass;

    /// join 类型: INNER JOIN / LEFT JOIN
    private String joinType;

    /// 子表别名
    private String alias;

    /// on 条件(已解析为带表别名的列)
    private String onSql;

    /// 子表逻辑删除条件(为空表示子表无逻辑删除)
    private String logicDeleteSql;
}
