package cn.daxpay.open.platform.common.mybatisplus.join.method;

import com.baomidou.mybatisplus.core.metadata.TableInfo;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlSource;

/// # 连表查询总记录数
///
public class SelectJoinCount extends DaxJoinAbstractMethod {

    public static final String METHOD_NAME = "selectJoinCount";

    public SelectJoinCount() {
        super(METHOD_NAME);
    }

    @Override
    public MappedStatement injectMappedStatement(Class<?> mapperClass, Class<?> modelClass, TableInfo tableInfo) {
        SqlSource sqlSource = languageDriver.createSqlSource(configuration, buildCountSql(tableInfo), modelClass);
        return addSelectMappedStatementForOther(mapperClass, METHOD_NAME, sqlSource, Long.class);
    }
}
