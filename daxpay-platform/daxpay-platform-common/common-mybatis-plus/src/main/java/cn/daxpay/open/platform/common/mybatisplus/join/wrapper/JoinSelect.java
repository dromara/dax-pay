package cn.daxpay.open.platform.common.mybatisplus.join.wrapper;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import lombok.Data;

/// # 选择列元数据
///
/// 列表达式在 [DaxLambdaJoinWrapper#getSqlSelect] 时才解析, 确保 join 已注册后
/// 才能正确取到子表别名(selectAs 可能写在 join 之前)。
///
@Data
public class JoinSelect {

    /// selectAll 目标的实体类型
    private Class<?> tableClass;

    /// select/selectAs 的源字段
    private SFunction<?, ?> source;

    /// selectAs 的结果别名(普通 select 为空)
    private String alias;

    public JoinSelect(Class<?> tableClass, SFunction<?, ?> source, String alias) {
        this.tableClass = tableClass;
        this.source = source;
        this.alias = alias;
    }
}
