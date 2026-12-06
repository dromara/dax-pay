package cn.daxpay.open.platform.common.mybatisplus.join.wrapper;

import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinWrapper;
import cn.daxpay.open.platform.common.mybatisplus.join.constant.DaxJoinConstant;
import com.baomidou.mybatisplus.core.metadata.TableFieldInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.core.toolkit.LambdaUtils;
import com.baomidou.mybatisplus.core.toolkit.support.ColumnCache;
import com.baomidou.mybatisplus.core.toolkit.support.LambdaMeta;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import org.apache.ibatis.reflection.property.PropertyNamer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/// # 多表查询 Lambda Wrapper
///
/// 条件构造方法与 MyBatis-Plus 的 Lambda Wrapper 保持一致(eq/like/in/isNull/and/or/orderBy 等),
/// 但列引用支持任意实体: 主表字段使用 `t.` 别名, join 子表字段使用 `tN.` 别名, 消除多表公共列歧义。
///
/// 条件片段由本类自行拼接(参数统一走 `#{ew.paramNameValuePairs.MPGENVALn}` 占位),
/// 不依赖 MyBatis-Plus 的段列表实现, 避免其首段/括号处理规则带来的拼接偏差。
/// 相邻两个条件之间隐式以 AND 连接, 与 MyBatis-Plus 一致。
///
/// @param <T> 主表实体类型
public class DaxLambdaJoinWrapper<T> implements DaxJoinWrapper {

    /// 连接词: 与
    private static final String AND = "AND";

    /// 连接词: 或
    private static final String OR = "OR";

    /// 条件片段(按添加顺序, 含 AND/OR 连接词)
    private final List<String> conditionSegments = new ArrayList<>();

    /// 排序片段
    private final List<String> orderBySegments = new ArrayList<>();

    /// 参数占位序号
    private AtomicInteger paramNameSeq = new AtomicInteger(0);

    /// 参数占位值
    private Map<String, Object> paramNameValuePairs = new HashMap<>();

    /// join 表列表(按调用顺序)
    private final List<JoinTable> joinTables = new ArrayList<>();

    /// 选择列列表
    private final List<JoinSelect> selectList = new ArrayList<>();

    /// 实体类型 -> 表别名(主表不在该 map 中, 使用主表别名 t)
    private Map<Class<?>, String> tableAliasMap = new HashMap<>();

    /// 主表实体类型
    private Class<T> entityClass;

    /// join 子表别名序号
    private int joinIndex = 0;

    public DaxLambdaJoinWrapper() {
    }

    public DaxLambdaJoinWrapper(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    /// 嵌套条件子 wrapper: 共享参数序号/参数值与表别名映射
    private DaxLambdaJoinWrapper(Class<T> entityClass, Map<Class<?>, String> tableAliasMap,
                                 AtomicInteger paramNameSeq, Map<String, Object> paramNameValuePairs) {
        this.entityClass = entityClass;
        this.tableAliasMap = tableAliasMap;
        this.paramNameSeq = paramNameSeq;
        this.paramNameValuePairs = paramNameValuePairs;
    }

    /// 内连接
    ///
    /// @param joinClass  join 的表实体
    /// @param joinColumn join 表的关联字段
    /// @param mainColumn 关联的右侧字段(主表或前一个 join 表)
    public <J, R> DaxLambdaJoinWrapper<T> innerJoin(Class<J> joinClass, SFunction<J, ?> joinColumn, SFunction<R, ?> mainColumn) {
        return join("INNER JOIN", joinClass, joinColumn, mainColumn);
    }

    /// 左连接
    ///
    /// @param joinClass  join 的表实体
    /// @param joinColumn join 表的关联字段
    /// @param mainColumn 关联的右侧字段(主表或前一个 join 表)
    public <J, R> DaxLambdaJoinWrapper<T> leftJoin(Class<J> joinClass, SFunction<J, ?> joinColumn, SFunction<R, ?> mainColumn) {
        return join("LEFT JOIN", joinClass, joinColumn, mainColumn);
    }

    /// 选择指定表的全部列
    public DaxLambdaJoinWrapper<T> selectAll(Class<?> clazz) {
        if (TableInfoHelper.getTableInfo(clazz) == null) {
            throw new IllegalArgumentException("未找到实体表信息: " + clazz.getName());
        }
        selectList.add(new JoinSelect(clazz, null, null));
        return this;
    }

    /// 选择指定列
    @SafeVarargs
    public final <X> DaxLambdaJoinWrapper<T> select(SFunction<X, ?>... columns) {
        for (SFunction<X, ?> column : columns) {
            selectList.add(new JoinSelect(null, column, null));
        }
        return this;
    }

    /// 选择列并指定结果别名(用于将子表字段映射到 DTO 的同名字段)
    public <X, Y> DaxLambdaJoinWrapper<T> selectAs(SFunction<X, ?> source, SFunction<Y, ?> target) {
        selectList.add(new JoinSelect(null, source, resolveProperty(target)));
        return this;
    }

    // ==================== 条件构造 ====================

    /// 等于
    public <X> DaxLambdaJoinWrapper<T> eq(SFunction<X, ?> column, Object value) {
        return eq(true, column, value);
    }

    public <X> DaxLambdaJoinWrapper<T> eq(boolean condition, SFunction<X, ?> column, Object value) {
        return addCondition(condition, column, "=", value);
    }

    /// 等于(列 = 列, 用于 join 后补充同值过滤条件)
    public <X, Y> DaxLambdaJoinWrapper<T> eq(SFunction<X, ?> column, SFunction<Y, ?> valueColumn) {
        addSegment(resolveColumn(column) + " = " + resolveColumn(valueColumn));
        return this;
    }

    /// 不等于
    public <X> DaxLambdaJoinWrapper<T> ne(SFunction<X, ?> column, Object value) {
        return ne(true, column, value);
    }

    public <X> DaxLambdaJoinWrapper<T> ne(boolean condition, SFunction<X, ?> column, Object value) {
        return addCondition(condition, column, "<>", value);
    }

    /// 大于
    public <X> DaxLambdaJoinWrapper<T> gt(SFunction<X, ?> column, Object value) {
        return gt(true, column, value);
    }

    public <X> DaxLambdaJoinWrapper<T> gt(boolean condition, SFunction<X, ?> column, Object value) {
        return addCondition(condition, column, ">", value);
    }

    /// 大于等于
    public <X> DaxLambdaJoinWrapper<T> ge(SFunction<X, ?> column, Object value) {
        return ge(true, column, value);
    }

    public <X> DaxLambdaJoinWrapper<T> ge(boolean condition, SFunction<X, ?> column, Object value) {
        return addCondition(condition, column, ">=", value);
    }

    /// 小于
    public <X> DaxLambdaJoinWrapper<T> lt(SFunction<X, ?> column, Object value) {
        return lt(true, column, value);
    }

    public <X> DaxLambdaJoinWrapper<T> lt(boolean condition, SFunction<X, ?> column, Object value) {
        return addCondition(condition, column, "<", value);
    }

    /// 小于等于
    public <X> DaxLambdaJoinWrapper<T> le(SFunction<X, ?> column, Object value) {
        return le(true, column, value);
    }

    public <X> DaxLambdaJoinWrapper<T> le(boolean condition, SFunction<X, ?> column, Object value) {
        return addCondition(condition, column, "<=", value);
    }

    /// 模糊匹配(两侧 %)
    public <X> DaxLambdaJoinWrapper<T> like(SFunction<X, ?> column, Object value) {
        return like(true, column, value);
    }

    public <X> DaxLambdaJoinWrapper<T> like(boolean condition, SFunction<X, ?> column, Object value) {
        return addCondition(condition, column, "LIKE", "%" + value + "%");
    }

    /// 模糊匹配(左侧 %)
    public <X> DaxLambdaJoinWrapper<T> likeLeft(SFunction<X, ?> column, Object value) {
        return likeLeft(true, column, value);
    }

    public <X> DaxLambdaJoinWrapper<T> likeLeft(boolean condition, SFunction<X, ?> column, Object value) {
        return addCondition(condition, column, "LIKE", "%" + value);
    }

    /// 模糊匹配(右侧 %)
    public <X> DaxLambdaJoinWrapper<T> likeRight(SFunction<X, ?> column, Object value) {
        return likeRight(true, column, value);
    }

    public <X> DaxLambdaJoinWrapper<T> likeRight(boolean condition, SFunction<X, ?> column, Object value) {
        return addCondition(condition, column, "LIKE", value + "%");
    }

    /// 为空
    public <X> DaxLambdaJoinWrapper<T> isNull(SFunction<X, ?> column) {
        return isNull(true, column);
    }

    public <X> DaxLambdaJoinWrapper<T> isNull(boolean condition, SFunction<X, ?> column) {
        if (condition) {
            addSegment(resolveColumn(column) + " IS NULL");
        }
        return this;
    }

    /// 不为空
    public <X> DaxLambdaJoinWrapper<T> isNotNull(SFunction<X, ?> column) {
        return isNotNull(true, column);
    }

    public <X> DaxLambdaJoinWrapper<T> isNotNull(boolean condition, SFunction<X, ?> column) {
        if (condition) {
            addSegment(resolveColumn(column) + " IS NOT NULL");
        }
        return this;
    }

    /// in
    public <X> DaxLambdaJoinWrapper<T> in(boolean condition, SFunction<X, ?> column, Collection<?> values) {
        if (condition && values != null && !values.isEmpty()) {
            String params = values.stream().map(this::formatParam).collect(Collectors.joining(",", "(", ")"));
            addSegment(resolveColumn(column) + " IN " + params);
        }
        return this;
    }

    /// between
    public <X> DaxLambdaJoinWrapper<T> between(boolean condition, SFunction<X, ?> column, Object start, Object end) {
        if (condition) {
            addSegment(resolveColumn(column) + " BETWEEN " + formatParam(start) + " AND " + formatParam(end));
        }
        return this;
    }

    /// 嵌套 AND: `AND (条件...)`
    public DaxLambdaJoinWrapper<T> and(Consumer<DaxLambdaJoinWrapper<T>> consumer) {
        return and(true, consumer);
    }

    public DaxLambdaJoinWrapper<T> and(boolean condition, Consumer<DaxLambdaJoinWrapper<T>> consumer) {
        if (condition) {
            DaxLambdaJoinWrapper<T> nested = new DaxLambdaJoinWrapper<>(entityClass, tableAliasMap,
                    paramNameSeq, paramNameValuePairs);
            consumer.accept(nested);
            String nestedSql = nested.getConditionSql();
            if (!nestedSql.isEmpty()) {
                appendConnector(AND);
                conditionSegments.add("(" + nestedSql + ")");
            }
        }
        return this;
    }

    /// 或: 下一个条件以 OR 与前面的条件连接(行首、末尾悬空、连续重复的 OR 均不生效)
    public DaxLambdaJoinWrapper<T> or() {
        appendConnector(OR);
        return this;
    }

    /// 升序
    public <X> DaxLambdaJoinWrapper<T> orderByAsc(SFunction<X, ?> column) {
        orderBySegments.add(resolveColumn(column) + " ASC");
        return this;
    }

    /// 降序
    public <X> DaxLambdaJoinWrapper<T> orderByDesc(SFunction<X, ?> column) {
        orderBySegments.add(resolveColumn(column) + " DESC");
        return this;
    }

    // ==================== SQL 段 ====================

    /// select 段(未指定时返回 null, 由注入方法使用主表默认列)
    ///
    /// 此处才解析列表达式, 确保写在 join 之前的 selectAs 也能取到子表别名。
    public String getSqlSelect() {
        if (selectList.isEmpty()) {
            return null;
        }
        List<String> columns = new ArrayList<>();
        for (JoinSelect select : selectList) {
            if (select.getTableClass() != null) {
                TableInfo tableInfo = TableInfoHelper.getTableInfo(select.getTableClass());
                String alias = tableAliasMap.get(select.getTableClass());
                String prefix = alias == null ? DaxJoinConstant.MAIN_ALIAS : alias;
                for (String column : tableInfo.getAllSqlSelect().split(",")) {
                    String col = column.trim();
                    if (!col.isEmpty()) {
                        columns.add(prefix + "." + col);
                    }
                }
            } else {
                String column = resolveColumn(select.getSource());
                if (select.getAlias() != null) {
                    column = column + " AS " + select.getAlias();
                }
                columns.add(column);
            }
        }
        return String.join(",", columns);
    }

    /// join 段
    @Override
    public String getSqlJoin() {
        if (joinTables.isEmpty()) {
            return "";
        }
        StringBuilder sql = new StringBuilder();
        for (JoinTable table : joinTables) {
            sql.append(' ')
                    .append(table.getJoinType())
                    .append(' ')
                    .append(tableName(table.getJoinClass()))
                    .append(' ')
                    .append(table.getAlias())
                    .append(" ON ")
                    .append(table.getOnSql());
            if (table.getLogicDeleteSql() != null) {
                sql.append(" AND ").append(table.getLogicDeleteSql());
            }
        }
        return sql.toString();
    }

    /// where 段(不含排序)
    public String getSqlWhere() {
        return getConditionSql();
    }

    /// 排序段(为空时返回空串, 由注入方法放在 `<where>` 之外)
    public String getSqlOrderBy() {
        if (orderBySegments.isEmpty()) {
            return "";
        }
        return " ORDER BY " + String.join(", ", orderBySegments);
    }

    /// where + orderBy 段
    public String getSqlSegment() {
        return getSqlWhere() + getSqlOrderBy();
    }

    /// MyBatis 参数占位值
    public Map<String, Object> getParamNameValuePairs() {
        return paramNameValuePairs;
    }

    public Class<T> getEntityClass() {
        return entityClass;
    }

    public DaxLambdaJoinWrapper<T> setEntityClass(Class<T> entityClass) {
        this.entityClass = entityClass;
        return this;
    }

    /// 清空条件
    public void clear() {
        conditionSegments.clear();
        orderBySegments.clear();
        paramNameSeq.set(0);
        paramNameValuePairs.clear();
        joinTables.clear();
        selectList.clear();
        tableAliasMap.clear();
        joinIndex = 0;
    }

    // ==================== 内部实现 ====================

    /// 条件片段拼接(不含排序), 末尾悬空的 AND/OR 不参与拼接
    ///
    /// 如 `or()` 之后的条件被 condition=false 跳过时, 片段列表以 OR 结尾。
    private String getConditionSql() {
        int end = conditionSegments.size();
        while (end > 0 && isConnector(conditionSegments.get(end - 1))) {
            end--;
        }
        return String.join(" ", conditionSegments.subList(0, end)).trim();
    }

    /// 追加单个条件片段
    ///
    /// 前面是普通条件或分组时隐式以 AND 连接; 前面已有连接词(如 `or()` 预置的 OR)则原样沿用。
    private void addSegment(String segment) {
        if (!conditionSegments.isEmpty() && !isConnector(conditionSegments.getLast())) {
            conditionSegments.add(AND);
        }
        conditionSegments.add(segment);
    }

    /// 追加显式连接词(and 分组 / or)
    ///
    /// 行首不加; 末尾已有连接词时以本次为准(连续 or 折叠, or 后接 and 分组取 and)。
    private void appendConnector(String connector) {
        if (conditionSegments.isEmpty()) {
            return;
        }
        int lastIndex = conditionSegments.size() - 1;
        if (isConnector(conditionSegments.get(lastIndex))) {
            conditionSegments.set(lastIndex, connector);
            return;
        }
        conditionSegments.add(connector);
    }

    /// 是否为 AND / OR 连接词
    private boolean isConnector(String segment) {
        return AND.equals(segment) || OR.equals(segment);
    }

    /// 追加二元条件
    private <X> DaxLambdaJoinWrapper<T> addCondition(boolean condition, SFunction<X, ?> column,
                                                     String operator, Object value) {
        if (condition) {
            addSegment(resolveColumn(column) + " " + operator + " " + formatParam(value));
        }
        return this;
    }

    /// 生成参数占位
    private String formatParam(Object value) {
        String key = "MPGENVAL" + paramNameSeq.incrementAndGet();
        paramNameValuePairs.put(key, value);
        return "#{ew.paramNameValuePairs." + key + "}";
    }

    /// 构建 join 元数据
    private <J, R> DaxLambdaJoinWrapper<T> join(String joinType, Class<J> joinClass,
                                                SFunction<J, ?> joinColumn, SFunction<R, ?> mainColumn) {
        TableInfo joinTableInfo = TableInfoHelper.getTableInfo(joinClass);
        if (joinTableInfo == null) {
            throw new IllegalArgumentException("未找到实体表信息: " + joinClass.getName());
        }
        String alias = DaxJoinConstant.JOIN_ALIAS_PREFIX + (++joinIndex);
        tableAliasMap.putIfAbsent(joinClass, alias);

        JoinTable table = new JoinTable();
        table.setJoinClass(joinClass);
        table.setJoinType(joinType);
        table.setAlias(alias);
        table.setOnSql(resolveColumn(joinColumn) + " = " + resolveColumn(mainColumn));

        TableFieldInfo logicDelete = joinTableInfo.getLogicDeleteFieldInfo();
        if (joinTableInfo.isWithLogicDelete() && logicDelete != null) {
            table.setLogicDeleteSql(alias + "." + logicDelete.getColumn() + " = " + logicDelete.getLogicNotDeleteValue());
        }
        joinTables.add(table);
        return this;
    }

    /// 解析字段为列表达式: 主表使用 `t.` 别名, 子表使用 `tN.` 别名
    private String resolveColumn(SFunction<?, ?> column) {
        LambdaMeta meta = LambdaUtils.extract(column);
        Class<?> clazz = meta.getInstantiatedClass();
        String property = PropertyNamer.methodToProperty(meta.getImplMethodName());
        Map<String, ColumnCache> columnMap = LambdaUtils.getColumnMap(clazz);
        ColumnCache cache = columnMap == null ? null : columnMap.get(LambdaUtils.formatKey(property));
        if (cache == null) {
            throw new IllegalArgumentException("无法解析字段: " + clazz.getName() + "." + property);
        }
        String alias = tableAliasMap.get(clazz);
        return (alias == null ? DaxJoinConstant.MAIN_ALIAS : alias) + "." + cache.getColumn();
    }

    /// 解析目标 DTO 字段名
    private String resolveProperty(SFunction<?, ?> target) {
        LambdaMeta meta = LambdaUtils.extract(target);
        return PropertyNamer.methodToProperty(meta.getImplMethodName());
    }

    /// 取实体对应表名
    private String tableName(Class<?> clazz) {
        TableInfo tableInfo = TableInfoHelper.getTableInfo(clazz);
        return tableInfo == null ? clazz.getSimpleName() : tableInfo.getTableName();
    }
}
