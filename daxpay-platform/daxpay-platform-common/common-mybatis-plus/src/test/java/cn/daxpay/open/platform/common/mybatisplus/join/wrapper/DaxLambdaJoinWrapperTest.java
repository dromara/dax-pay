package cn.daxpay.open.platform.common.mybatisplus.join.wrapper;

import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import cn.daxpay.open.platform.common.mybatisplus.join.method.SelectJoinList;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.config.GlobalConfig;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.core.toolkit.GlobalConfigUtils;
import lombok.Getter;
import lombok.Setter;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// # 多表查询 Lambda Wrapper 测试
///
/// 不连库, 只断言 wrapper 产出的 SQL 片段, 以及注入方法模板渲染出的最终 SQL。
class DaxLambdaJoinWrapperTest {

    /// 参数占位前缀
    private static final String P = "#{ew.paramNameValuePairs.MPGENVAL";

    private static final MybatisConfiguration CONFIGURATION = new MybatisConfiguration();

    private static MappedStatement selectJoinListStatement;

    /// 测试主表实体
    @Getter
    @Setter
    @TableName("t_user")
    static class UserEntity {

        @TableId
        private Long id;

        private String name;

        private String account;

        private Long deptId;

        @TableLogic
        private boolean deleted;

        /// 非表字段(用于验证无法解析为列时报错)
        @TableField(exist = false)
        private String tempName;
    }

    /// 测试 join 表实体
    @Getter
    @Setter
    @TableName("t_dept")
    static class DeptEntity {

        @TableId
        private Long id;

        private String name;

        @TableLogic
        private boolean deleted;
    }

    /// 无逻辑删除的测试 join 表实体
    @Getter
    @Setter
    @TableName("t_tag")
    static class TagEntity {

        @TableId
        private Long id;

        private String name;
    }

    /// 不初始化表信息的实体(用于验证缺表信息时的报错)
    @Getter
    @Setter
    @TableName("t_unregistered")
    static class UnregisteredEntity {

        @TableId
        private Long id;
    }

    /// 测试结果类
    @Getter
    @Setter
    static class UserResult {

        private Long id;

        private String deptName;
    }

    /// 测试用 Mapper
    interface UserMapper extends DaxJoinMapper<UserEntity> {
    }

    @BeforeAll
    static void initTableInfo() {
        // 与项目 application.yml 的逻辑删除取值保持一致
        GlobalConfig globalConfig = GlobalConfigUtils.getGlobalConfig(CONFIGURATION);
        globalConfig.getDbConfig().setLogicDeleteValue("true");
        globalConfig.getDbConfig().setLogicNotDeleteValue("false");
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(CONFIGURATION, "DaxLambdaJoinWrapperTest");
        assistant.setCurrentNamespace(UserMapper.class.getName());
        TableInfo tableInfo = TableInfoHelper.initTableInfo(assistant, UserEntity.class);
        TableInfoHelper.initTableInfo(assistant, DeptEntity.class);
        TableInfoHelper.initTableInfo(assistant, TagEntity.class);
        // 注入方法只负责把语句注册进 Configuration, 这里再按语句 id 取回
        new SelectJoinList().inject(assistant, UserMapper.class, UserEntity.class, tableInfo);
        selectJoinListStatement = CONFIGURATION.getMappedStatement(UserMapper.class.getName() + ".selectJoinList");
    }

    /// 按注入方法的 SQL 模板渲染最终 SQL(空白折叠)
    private static String renderSql(DaxLambdaJoinWrapper<UserEntity> wrapper) {
        Map<String, Object> param = new HashMap<>();
        param.put("ew", wrapper);
        BoundSql boundSql = selectJoinListStatement.getBoundSql(param);
        return boundSql.getSql().replaceAll("\\s+", " ").trim();
    }

    @Test
    @DisplayName("连续条件之间隐式以 AND 连接")
    void shouldJoinConditionsByAnd() {
        DaxLambdaJoinWrapper<UserEntity> wrapper = new DaxLambdaJoinWrapper<>();
        wrapper.eq(UserEntity::getName, "a")
                .eq(UserEntity::getDeptId, 1L);

        assertEquals("t.name = " + P + "1} AND t.dept_id = " + P + "2}", wrapper.getSqlWhere());
    }

    @Test
    @DisplayName("and 分组在前、普通条件在后")
    void shouldAppendConditionAfterGroup() {
        DaxLambdaJoinWrapper<UserEntity> wrapper = new DaxLambdaJoinWrapper<>();
        wrapper.and(w -> w.isNotNull(UserEntity::getName)
                        .or()
                        .gt(UserEntity::getDeptId, 0L))
                .like(UserEntity::getName, "a");

        assertEquals("(t.name IS NOT NULL OR t.dept_id > " + P + "1}) AND t.name LIKE " + P + "2}",
                wrapper.getSqlWhere());
    }

    @Test
    @DisplayName("普通条件在前、and 分组在后, 分组内用 or")
    void shouldAppendGroupAfterCondition() {
        DaxLambdaJoinWrapper<UserEntity> wrapper = new DaxLambdaJoinWrapper<>();
        wrapper.eq(UserEntity::getDeptId, 1L)
                .and(w -> w.like(UserEntity::getName, "a")
                        .or()
                        .like(UserEntity::getAccount, "b"));

        assertEquals("t.dept_id = " + P + "1} AND (t.name LIKE " + P + "2} OR t.account LIKE " + P + "3})",
                wrapper.getSqlWhere());
    }

    @Test
    @DisplayName("分组可多层嵌套")
    void shouldNestGroup() {
        DaxLambdaJoinWrapper<UserEntity> wrapper = new DaxLambdaJoinWrapper<>();
        wrapper.eq(UserEntity::getDeptId, 1L)
                .and(w -> w.eq(UserEntity::getName, "a")
                        .and(x -> x.eq(UserEntity::getAccount, "b")
                                .or()
                                .eq(UserEntity::getAccount, "c")));

        assertEquals("t.dept_id = " + P + "1} AND (t.name = " + P + "2} AND (t.account = " + P + "3} OR t.account = " + P + "4}))",
                wrapper.getSqlWhere());
    }

    @Test
    @DisplayName("or 之后的条件被 condition=false 跳过时, 悬空的 OR 不输出")
    void shouldDropDanglingOr() {
        DaxLambdaJoinWrapper<UserEntity> wrapper = new DaxLambdaJoinWrapper<>();
        wrapper.eq(UserEntity::getDeptId, 1L)
                .or()
                .eq(false, UserEntity::getName, "a");

        assertEquals("t.dept_id = " + P + "1}", wrapper.getSqlWhere());
    }

    @Test
    @DisplayName("or 之后紧跟条件以 OR 连接")
    void shouldJoinByOr() {
        DaxLambdaJoinWrapper<UserEntity> wrapper = new DaxLambdaJoinWrapper<>();
        wrapper.eq(UserEntity::getDeptId, 1L)
                .or()
                .eq(UserEntity::getName, "a");

        assertEquals("t.dept_id = " + P + "1} OR t.name = " + P + "2}", wrapper.getSqlWhere());
    }

    @Test
    @DisplayName("行首 or、连续重复的 or 不生效")
    void shouldIgnoreLeadingAndDuplicateOr() {
        DaxLambdaJoinWrapper<UserEntity> wrapper = new DaxLambdaJoinWrapper<>();
        wrapper.or()
                .eq(UserEntity::getDeptId, 1L)
                .or()
                .or()
                .eq(UserEntity::getName, "a");

        assertEquals("t.dept_id = " + P + "1} OR t.name = " + P + "2}", wrapper.getSqlWhere());
    }

    @Test
    @DisplayName("or 后接 and 分组, 以最后的连接词为准")
    void shouldUseLastConnector() {
        DaxLambdaJoinWrapper<UserEntity> wrapper = new DaxLambdaJoinWrapper<>();
        wrapper.eq(UserEntity::getDeptId, 1L)
                .or()
                .and(w -> w.eq(UserEntity::getName, "a"));

        assertEquals("t.dept_id = " + P + "1} AND (t.name = " + P + "2})", wrapper.getSqlWhere());
    }

    @Test
    @DisplayName("or 之后的 and 分组被跳过时, 预置的 OR 留给下一个条件")
    void shouldKeepPendingOrWhenGroupSkipped() {
        DaxLambdaJoinWrapper<UserEntity> wrapper = new DaxLambdaJoinWrapper<>();
        wrapper.eq(UserEntity::getDeptId, 1L)
                .or()
                .and(false, w -> w.eq(UserEntity::getName, "a"))
                .eq(UserEntity::getAccount, "b");

        assertEquals("t.dept_id = " + P + "1} OR t.account = " + P + "2}", wrapper.getSqlWhere());
        assertEquals(2, wrapper.getParamNameValuePairs().size());
    }

    @Test
    @DisplayName("空分组不输出")
    void shouldIgnoreEmptyGroup() {
        DaxLambdaJoinWrapper<UserEntity> wrapper = new DaxLambdaJoinWrapper<>();
        wrapper.eq(UserEntity::getDeptId, 1L)
                .and(w -> w.eq(false, UserEntity::getName, "a"));

        assertEquals("t.dept_id = " + P + "1}", wrapper.getSqlWhere());
    }

    @Test
    @DisplayName("in / between / isNull / 列等于列")
    void shouldBuildOtherConditions() {
        DaxLambdaJoinWrapper<UserEntity> wrapper = new DaxLambdaJoinWrapper<>();
        wrapper.in(true, UserEntity::getId, List.of(1L, 2L))
                .between(true, UserEntity::getDeptId, 1L, 9L)
                .isNull(UserEntity::getName);

        assertEquals("t.id IN (" + P + "1}," + P + "2}) AND t.dept_id BETWEEN " + P + "3} AND " + P + "4} AND t.name IS NULL",
                wrapper.getSqlWhere());
    }

    @Test
    @DisplayName("in 传空集合时不输出条件")
    void shouldIgnoreEmptyIn() {
        DaxLambdaJoinWrapper<UserEntity> wrapper = new DaxLambdaJoinWrapper<>();
        wrapper.eq(UserEntity::getDeptId, 1L)
                .in(true, UserEntity::getId, List.of());

        assertEquals("t.dept_id = " + P + "1}", wrapper.getSqlWhere());
        assertEquals(1, wrapper.getParamNameValuePairs().size());
    }

    @Test
    @DisplayName("子表字段带 tN 别名, join 段含子表逻辑删除条件")
    void shouldResolveJoinTableColumn() {
        DaxLambdaJoinWrapper<UserEntity> wrapper = new DaxLambdaJoinWrapper<>();
        wrapper.leftJoin(DeptEntity.class, DeptEntity::getId, UserEntity::getDeptId)
                .eq(DeptEntity::getName, "d")
                .eq(UserEntity::getName, DeptEntity::getName);

        assertEquals(" LEFT JOIN t_dept t1 ON t1.id = t.dept_id AND t1.deleted = false", wrapper.getSqlJoin());
        assertEquals("t1.name = " + P + "1} AND t.name = t1.name", wrapper.getSqlWhere());
    }

    @Test
    @DisplayName("selectAs 写在 join 之前也能解析到子表别名")
    void shouldResolveSelectAsBeforeJoin() {
        DaxLambdaJoinWrapper<UserEntity> wrapper = new DaxLambdaJoinWrapper<>();
        wrapper.selectAs(DeptEntity::getName, UserResult::getDeptName)
                .select(UserEntity::getId, UserEntity::getName)
                .selectAll(UserEntity.class)
                .leftJoin(DeptEntity.class, DeptEntity::getId, UserEntity::getDeptId);

        assertEquals("t1.name AS deptName,t.id,t.name,t.id,t.name,t.account,t.dept_id,t.deleted", wrapper.getSqlSelect());
    }

    @Test
    @DisplayName("未指定选择列时 select 段为空, 由注入方法回落主表默认列")
    void shouldReturnNullSelectByDefault() {
        DaxLambdaJoinWrapper<UserEntity> wrapper = new DaxLambdaJoinWrapper<>();

        assertNull(wrapper.getSqlSelect());
    }

    @Test
    @DisplayName("参数占位按添加顺序编号")
    void shouldNumberParams() {
        DaxLambdaJoinWrapper<UserEntity> wrapper = new DaxLambdaJoinWrapper<>();
        wrapper.eq(UserEntity::getName, "a")
                .like(UserEntity::getAccount, "b");

        assertEquals(Map.of("MPGENVAL1", "a", "MPGENVAL2", "%b%"), wrapper.getParamNameValuePairs());
    }

    // ==================== 最终 SQL 渲染 ====================

    @Test
    @DisplayName("无条件: 主表逻辑删除 + 默认列")
    void shouldRenderSqlWithoutCondition() {
        String sql = renderSql(new DaxLambdaJoinWrapper<>());

        assertEquals("SELECT t.id,t.name,t.account,t.dept_id,t.deleted FROM t_user t WHERE t.deleted = false", sql);
    }

    @Test
    @DisplayName("多条件 + 排序: 条件在 where 内, 排序在 where 外")
    void shouldRenderSqlWithConditions() {
        DaxLambdaJoinWrapper<UserEntity> wrapper = new DaxLambdaJoinWrapper<>();
        wrapper.eq(UserEntity::getName, "a")
                .eq(UserEntity::getDeptId, 1L)
                .orderByDesc(UserEntity::getId);
        String sql = renderSql(wrapper);

        assertEquals("SELECT t.id,t.name,t.account,t.dept_id,t.deleted FROM t_user t"
                + " WHERE t.deleted = false AND t.name = ? AND t.dept_id = ? ORDER BY t.id DESC", sql);
        assertEquals(2, selectJoinListStatement.getBoundSql(Map.of("ew", wrapper)).getParameterMappings().size());
    }

    @Test
    @DisplayName("连表: join 段 + 分组条件 + 指定列")
    void shouldRenderJoinSql() {
        DaxLambdaJoinWrapper<UserEntity> wrapper = new DaxLambdaJoinWrapper<>();
        wrapper.selectAs(DeptEntity::getName, UserResult::getDeptName)
                .leftJoin(DeptEntity.class, DeptEntity::getId, UserEntity::getDeptId)
                .and(w -> w.isNotNull(UserEntity::getName)
                        .or()
                        .gt(UserEntity::getDeptId, 0L))
                .like(UserEntity::getName, "a");

        assertEquals("SELECT t1.name AS deptName FROM t_user t LEFT JOIN t_dept t1 ON t1.id = t.dept_id AND t1.deleted = false"
                + " WHERE t.deleted = false AND (t.name IS NOT NULL OR t.dept_id > ?) AND t.name LIKE ?", renderSql(wrapper));
    }

    @Test
    @DisplayName("or 被跳过后不会渲染出悬空的 OR")
    void shouldRenderSqlWithoutDanglingOr() {
        DaxLambdaJoinWrapper<UserEntity> wrapper = new DaxLambdaJoinWrapper<>();
        wrapper.eq(UserEntity::getDeptId, 1L)
                .or()
                .eq(false, UserEntity::getName, "a");

        assertEquals("SELECT t.id,t.name,t.account,t.dept_id,t.deleted FROM t_user t WHERE t.deleted = false AND t.dept_id = ?",
                renderSql(wrapper));
    }

    @Test
    @DisplayName("清空后所有片段复位")
    void shouldClearSegments() {
        DaxLambdaJoinWrapper<UserEntity> wrapper = new DaxLambdaJoinWrapper<>();
        wrapper.eq(UserEntity::getName, "a")
                .leftJoin(DeptEntity.class, DeptEntity::getId, UserEntity::getDeptId)
                .orderByDesc(UserEntity::getId);
        wrapper.clear();

        assertEquals("", wrapper.getSqlWhere());
        assertEquals("", wrapper.getSqlJoin());
        assertEquals("", wrapper.getSqlOrderBy());
        assertTrue(wrapper.getParamNameValuePairs().isEmpty());
    }

    // ==================== 连接与列解析 ====================

    @Test
    @DisplayName("内连接: 以 INNER JOIN 拼接, 子表有逻辑删除时追加删除条件")
    void shouldBuildInnerJoin() {
        DaxLambdaJoinWrapper<UserEntity> wrapper = new DaxLambdaJoinWrapper<>();
        wrapper.innerJoin(DeptEntity.class, DeptEntity::getId, UserEntity::getDeptId);

        assertEquals(" INNER JOIN t_dept t1 ON t1.id = t.dept_id AND t1.deleted = false", wrapper.getSqlJoin());
    }

    @Test
    @DisplayName("join 表无逻辑删除字段时不拼接子表删除条件")
    void shouldOmitLogicDeleteWhenJoinTableHasNone() {
        DaxLambdaJoinWrapper<UserEntity> wrapper = new DaxLambdaJoinWrapper<>();
        wrapper.leftJoin(TagEntity.class, TagEntity::getId, UserEntity::getDeptId);

        assertEquals(" LEFT JOIN t_tag t1 ON t1.id = t.dept_id", wrapper.getSqlJoin());
    }

    @Test
    @DisplayName("join 的实体未初始化表信息时报错")
    void shouldFailWhenJoinClassHasNoTableInfo() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new DaxLambdaJoinWrapper<UserEntity>()
                        .leftJoin(UnregisteredEntity.class, UnregisteredEntity::getId, UserEntity::getDeptId));

        assertEquals("未找到实体表信息: " + UnregisteredEntity.class.getName(), exception.getMessage());
    }

    @Test
    @DisplayName("selectAll 的实体未初始化表信息时报错")
    void shouldFailWhenSelectAllClassHasNoTableInfo() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new DaxLambdaJoinWrapper<UserEntity>().selectAll(UnregisteredEntity.class));

        assertEquals("未找到实体表信息: " + UnregisteredEntity.class.getName(), exception.getMessage());
    }

    @Test
    @DisplayName("条件字段不是表列(exist = false)时报错")
    void shouldFailWhenColumnIsNotATableColumn() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new DaxLambdaJoinWrapper<UserEntity>().eq(UserEntity::getTempName, "x"));

        assertEquals("无法解析字段: " + UserEntity.class.getName() + ".tempName", exception.getMessage());
    }

    @Test
    @DisplayName("selectAll 指定 join 表时输出该表全部列, 带子表别名")
    void shouldSelectAllColumnsOfJoinedTable() {
        DaxLambdaJoinWrapper<UserEntity> wrapper = new DaxLambdaJoinWrapper<>();
        wrapper.selectAll(DeptEntity.class)
                .leftJoin(DeptEntity.class, DeptEntity::getId, UserEntity::getDeptId);

        assertEquals("t1.id,t1.name,t1.deleted", wrapper.getSqlSelect());
    }

    // ==================== 条件构造 ====================

    @Test
    @DisplayName("ne / ge / lt / le 条件")
    void shouldBuildNeGeLtLe() {
        DaxLambdaJoinWrapper<UserEntity> wrapper = new DaxLambdaJoinWrapper<>();
        wrapper.ne(UserEntity::getName, "a")
                .ge(UserEntity::getDeptId, 1L)
                .lt(UserEntity::getDeptId, 9L)
                .le(UserEntity::getDeptId, 5L);

        assertEquals("t.name <> " + P + "1} AND t.dept_id >= " + P + "2}"
                + " AND t.dept_id < " + P + "3} AND t.dept_id <= " + P + "4}", wrapper.getSqlWhere());
    }

    @Test
    @DisplayName("布尔重载的 condition 为 false 时, 各比较与模糊条件均不输出")
    void shouldSkipConditionWhenFlagIsFalse() {
        DaxLambdaJoinWrapper<UserEntity> wrapper = new DaxLambdaJoinWrapper<>();
        wrapper.eq(false, UserEntity::getName, "a")
                .ne(false, UserEntity::getName, "a")
                .gt(false, UserEntity::getDeptId, 1L)
                .ge(false, UserEntity::getDeptId, 1L)
                .lt(false, UserEntity::getDeptId, 1L)
                .le(false, UserEntity::getDeptId, 1L)
                .like(false, UserEntity::getName, "a")
                .likeLeft(false, UserEntity::getName, "a")
                .likeRight(false, UserEntity::getName, "a");

        assertEquals("", wrapper.getSqlWhere());
        assertTrue(wrapper.getParamNameValuePairs().isEmpty());
    }

    @Test
    @DisplayName("likeLeft / likeRight: 通配符分别在左侧与右侧")
    void shouldBuildLikeLeftAndLikeRight() {
        DaxLambdaJoinWrapper<UserEntity> wrapper = new DaxLambdaJoinWrapper<>();
        wrapper.likeLeft(UserEntity::getName, "a")
                .likeRight(UserEntity::getName, "a");

        assertEquals("t.name LIKE " + P + "1} AND t.name LIKE " + P + "2}", wrapper.getSqlWhere());
        assertEquals(Map.of("MPGENVAL1", "%a", "MPGENVAL2", "a%"), wrapper.getParamNameValuePairs());
    }

    @Test
    @DisplayName("in 的 condition 为 false 或集合为 null 时不输出条件")
    void shouldSkipInWhenConditionFalseOrNull() {
        DaxLambdaJoinWrapper<UserEntity> wrapper = new DaxLambdaJoinWrapper<>();
        wrapper.in(false, UserEntity::getId, List.of(1L, 2L))
                .in(true, UserEntity::getId, null);

        assertEquals("", wrapper.getSqlWhere());
        assertTrue(wrapper.getParamNameValuePairs().isEmpty());
    }

    @Test
    @DisplayName("between 的 condition 为 false 时不输出条件, 也不登记参数")
    void shouldSkipBetweenWhenConditionFalse() {
        DaxLambdaJoinWrapper<UserEntity> wrapper = new DaxLambdaJoinWrapper<>();
        wrapper.between(false, UserEntity::getDeptId, 1L, 9L);

        assertEquals("", wrapper.getSqlWhere());
        assertTrue(wrapper.getParamNameValuePairs().isEmpty());
    }

    @Test
    @DisplayName("isNull / isNotNull 的 condition 为 false 时不输出条件")
    void shouldSkipIsNullWhenConditionFalse() {
        DaxLambdaJoinWrapper<UserEntity> wrapper = new DaxLambdaJoinWrapper<>();
        wrapper.isNull(false, UserEntity::getName)
                .isNotNull(false, UserEntity::getName);

        assertEquals("", wrapper.getSqlWhere());
    }

    // ==================== 排序、实体类型与别名解析 ====================

    @Test
    @DisplayName("排序: 多个排序项以逗号连接, 拼在 where + orderBy 段末尾")
    void shouldBuildOrderBy() {
        DaxLambdaJoinWrapper<UserEntity> wrapper = new DaxLambdaJoinWrapper<>();
        wrapper.orderByAsc(UserEntity::getId)
                .orderByDesc(UserEntity::getName);

        assertEquals(" ORDER BY t.id ASC, t.name DESC", wrapper.getSqlOrderBy());

        wrapper.eq(UserEntity::getDeptId, 1L);
        assertEquals("t.dept_id = " + P + "1} ORDER BY t.id ASC, t.name DESC", wrapper.getSqlSegment());
    }

    @Test
    @DisplayName("未指定排序时排序段为空串")
    void shouldReturnEmptyOrderByByDefault() {
        assertEquals("", new DaxLambdaJoinWrapper<UserEntity>().getSqlOrderBy());
    }

    @Test
    @DisplayName("持有主表实体类型: 有参构造注入, setEntityClass 链式返回自身且生效")
    void shouldHoldEntityClass() {
        assertEquals(UserEntity.class, new DaxLambdaJoinWrapper<>(UserEntity.class).getEntityClass());

        DaxLambdaJoinWrapper<UserEntity> wrapper = new DaxLambdaJoinWrapper<>();
        assertNull(wrapper.getEntityClass());
        assertSame(wrapper, wrapper.setEntityClass(UserEntity.class));
        assertEquals(UserEntity.class, wrapper.getEntityClass());
    }

    @Test
    @DisplayName("未 join 的实体字段按主表别名解析(记录当前行为)")
    void shouldResolveUnjoinedEntityAsMainTable() {
        DaxLambdaJoinWrapper<UserEntity> wrapper = new DaxLambdaJoinWrapper<>();
        wrapper.eq(TagEntity::getName, "x");

        assertEquals("t.name = " + P + "1}", wrapper.getSqlWhere());
    }

    @Test
    @DisplayName("嵌套分组与外层共享参数编号与参数表")
    void shouldShareParamsBetweenNestedAndOuter() {
        DaxLambdaJoinWrapper<UserEntity> wrapper = new DaxLambdaJoinWrapper<>();
        wrapper.eq(UserEntity::getName, "a")
                .and(w -> w.eq(UserEntity::getAccount, "b"))
                .like(UserEntity::getName, "c");

        assertEquals("t.name = " + P + "1} AND (t.account = " + P + "2}) AND t.name LIKE " + P + "3}",
                wrapper.getSqlWhere());
        assertEquals(Map.of("MPGENVAL1", "a", "MPGENVAL2", "b", "MPGENVAL3", "%c%"),
                wrapper.getParamNameValuePairs());
    }
}
