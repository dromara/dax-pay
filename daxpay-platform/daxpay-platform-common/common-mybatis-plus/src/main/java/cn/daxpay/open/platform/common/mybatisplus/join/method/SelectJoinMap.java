package cn.daxpay.open.platform.common.mybatisplus.join.method;

import com.baomidou.mybatisplus.core.metadata.TableInfo;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlSource;

import java.util.Map;

/// # 连表查询返回 Map
///
public class SelectJoinMap extends DaxJoinAbstractMethod {

    public static final String METHOD_NAME = "selectJoinMap";

    public SelectJoinMap() {
        super(METHOD_NAME);
    }

    @Override
    public MappedStatement injectMappedStatement(Class<?> mapperClass, Class<?> modelClass, TableInfo tableInfo) {
        SqlSource sqlSource = languageDriver.createSqlSource(configuration, buildSelectSql(tableInfo), modelClass);
        return addSelectMappedStatementForOther(mapperClass, METHOD_NAME, sqlSource, Map.class);
    }
}
