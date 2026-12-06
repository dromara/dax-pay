package cn.daxpay.open.platform.common.mybatisplus.join.method;

import com.baomidou.mybatisplus.core.metadata.TableInfo;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlSource;

/// # 连表查询并分页
///
/// 分页由 MyBatis-Plus 的 PaginationInnerInterceptor 处理(根据方法参数中的 IPage 实例改写 SQL)。
///
public class SelectJoinPage extends DaxJoinAbstractMethod {

    public static final String METHOD_NAME = "selectJoinPage";

    public SelectJoinPage() {
        super(METHOD_NAME);
    }

    @Override
    public MappedStatement injectMappedStatement(Class<?> mapperClass, Class<?> modelClass, TableInfo tableInfo) {
        SqlSource sqlSource = languageDriver.createSqlSource(configuration, buildSelectSql(tableInfo), modelClass);
        return addSelectMappedStatementForOther(mapperClass, METHOD_NAME, sqlSource, tableInfo.getEntityType());
    }
}
