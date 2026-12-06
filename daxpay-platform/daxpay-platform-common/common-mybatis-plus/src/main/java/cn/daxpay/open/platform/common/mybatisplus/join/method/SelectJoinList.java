package cn.daxpay.open.platform.common.mybatisplus.join.method;

import com.baomidou.mybatisplus.core.metadata.TableInfo;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlSource;

/// # 连表查询返回集合
///
public class SelectJoinList extends DaxJoinAbstractMethod {

    public static final String METHOD_NAME = "selectJoinList";

    public SelectJoinList() {
        super(METHOD_NAME);
    }

    @Override
    public MappedStatement injectMappedStatement(Class<?> mapperClass, Class<?> modelClass, TableInfo tableInfo) {
        SqlSource sqlSource = languageDriver.createSqlSource(configuration, buildSelectSql(tableInfo), modelClass);
        return addSelectMappedStatementForOther(mapperClass, METHOD_NAME, sqlSource, tableInfo.getEntityType());
    }
}
