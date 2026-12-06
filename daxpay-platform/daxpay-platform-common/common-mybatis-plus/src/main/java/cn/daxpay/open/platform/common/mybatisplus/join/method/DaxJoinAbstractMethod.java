package cn.daxpay.open.platform.common.mybatisplus.join.method;

import cn.daxpay.open.platform.common.mybatisplus.join.constant.DaxJoinConstant;
import com.baomidou.mybatisplus.core.injector.AbstractMethod;
import com.baomidou.mybatisplus.core.metadata.TableFieldInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.core.toolkit.sql.SqlScriptUtils;

/// # 多表查询注入方法基类
///
/// SQL 骨架: `SELECT <列> FROM <主表> t <join 段> <where 段> <orderBy 段>`
/// - 主表使用 `t` 别名, join 子表依次使用 `tN` 别名, 消除多表公共列(id/deleted/create_time 等)歧义
/// - 主表逻辑删除在此处拼接
/// - 子表逻辑删除已由 [cn.daxpay.open.platform.common.mybatisplus.join.wrapper.DaxLambdaJoinWrapper] 拼在 join 段
///
public abstract class DaxJoinAbstractMethod extends AbstractMethod {

    protected DaxJoinAbstractMethod(String methodName) {
        super(methodName);
    }

    /// join 段(为空时不输出)
    protected String sqlJoin() {
        return SqlScriptUtils.convertIf("${ew.sqlJoin}",
                String.format("%s != null and %s.sqlJoin != null and %s.sqlJoin != ''",
                        Constants.WRAPPER, Constants.WRAPPER, Constants.WRAPPER), false);
    }

    /// 构建查询 SQL
    protected String buildSelectSql(TableInfo tableInfo) {
        String columns = String.format(
                "<choose><when test=\"%s != null and %s.sqlSelect != null and %s.sqlSelect != ''\">${%s.sqlSelect}</when><otherwise>%s</otherwise></choose>",
                Constants.WRAPPER, Constants.WRAPPER, Constants.WRAPPER, Constants.WRAPPER, mainAliasColumns(tableInfo));
        return String.format("<script>\nSELECT %s FROM %s %s %s %s %s\n</script>",
                columns,
                tableInfo.getTableName(),
                DaxJoinConstant.MAIN_ALIAS,
                sqlJoin(),
                buildWhere(tableInfo),
                sqlOrderBy());
    }

    /// 构建计数 SQL
    ///
    /// 不带排序段: 聚合查询按非聚合列排序在 PostgreSQL 会直接报错, 计数结果也与排序无关。
    protected String buildCountSql(TableInfo tableInfo) {
        return String.format("<script>\nSELECT COUNT(*) FROM %s %s %s %s\n</script>",
                tableInfo.getTableName(),
                DaxJoinConstant.MAIN_ALIAS,
                sqlJoin(),
                buildWhere(tableInfo));
    }

    /// 主表默认列(带主表别名)
    private String mainAliasColumns(TableInfo tableInfo) {
        StringBuilder columns = new StringBuilder();
        for (String column : tableInfo.getAllSqlSelect().split(",")) {
            String col = column.trim();
            if (col.isEmpty()) {
                continue;
            }
            if (!columns.isEmpty()) {
                columns.append(',');
            }
            columns.append(DaxJoinConstant.MAIN_ALIAS).append('.').append(col);
        }
        return columns.toString();
    }

    /// 构建 where 段: 主表逻辑删除 + wrapper 条件
    private String buildWhere(TableInfo tableInfo) {
        String logicDelete = "";
        TableFieldInfo logicDeleteField = tableInfo.getLogicDeleteFieldInfo();
        if (tableInfo.isWithLogicDelete() && logicDeleteField != null) {
            logicDelete = DaxJoinConstant.MAIN_ALIAS + "." + logicDeleteField.getColumn()
                    + " = " + logicDeleteField.getLogicNotDeleteValue();
        }
        String condition = String.format(
                "<if test=\"%s != null and %s.sqlWhere != null and %s.sqlWhere != ''\">%s${%s.sqlWhere}</if>",
                Constants.WRAPPER, Constants.WRAPPER, Constants.WRAPPER,
                logicDelete.isEmpty() ? "" : " AND ", Constants.WRAPPER);
        return "<where>" + logicDelete + condition + "</where>";
    }

    /// 排序段(放在 `<where>` 之外)
    private String sqlOrderBy() {
        return String.format(
                "<if test=\"%s != null and %s.sqlOrderBy != null and %s.sqlOrderBy != ''\">${%s.sqlOrderBy}</if>",
                Constants.WRAPPER, Constants.WRAPPER, Constants.WRAPPER, Constants.WRAPPER);
    }
}
