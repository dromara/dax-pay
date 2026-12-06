package cn.daxpay.open.platform.common.mybatisplus.join.method;

import cn.daxpay.open.platform.common.mybatisplus.base.MpBaseEntity;
import cn.daxpay.open.platform.common.mybatisplus.base.MpIdEntity;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import cn.daxpay.open.platform.common.mybatisplus.join.wrapper.DaxLambdaJoinWrapper;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.config.GlobalConfig;
import com.baomidou.mybatisplus.core.injector.AbstractMethod;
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

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// # 多表查询注入方法测试
///
/// 不连库, 把 7 个注入方法注册进 Configuration 后按语句取回, 验证语句属性与 SQL 模板的渲染结果。
class DaxJoinMethodTest {

    private static final MybatisConfiguration CONFIGURATION = new MybatisConfiguration();

    /// 7 个注入方法名(与 DaxJoinSqlInjector 的追加顺序一致)
    private static final List<String> JOIN_METHOD_NAMES = List.of(
            SelectJoinCount.METHOD_NAME, SelectJoinOne.METHOD_NAME, SelectJoinList.METHOD_NAME,
            SelectJoinPage.METHOD_NAME, SelectJoinMap.METHOD_NAME, SelectJoinMaps.METHOD_NAME,
            SelectJoinMapsPage.METHOD_NAME);

    /// 测试主表实体(带逻辑删除, 继承字段含版本与创建信息)
    @Getter
    @Setter
    @TableName("t_main")
    static class MainEntity extends MpBaseEntity {

        private String no;

        private String status;

        private Long userId;
    }

    /// 测试用 Mapper
    interface MainMapper extends DaxJoinMapper<MainEntity> {
    }

    /// 测试 join 表实体(无逻辑删除)
    @Getter
    @Setter
    @TableName("t_sub")
    static class SubEntity extends MpIdEntity {

        private String name;
    }

    /// 无逻辑删除的测试主表实体
    @Getter
    @Setter
    @TableName("t_plain")
    static class PlainEntity extends MpIdEntity {

        private String name;
    }

    /// 无逻辑删除主表对应的 Mapper
    interface PlainMapper extends DaxJoinMapper<PlainEntity> {
    }

    /// 测试结果类
    @Getter
    @Setter
    static class MainResult {

        private String subName;
    }

    /// 主表 MainMapper 的 7 个语句(方法名 -> 语句)
    private static Map<String, MappedStatement> mainStatements;

    /// 无逻辑删除主表 PlainMapper 的 7 个语句(方法名 -> 语句)
    private static Map<String, MappedStatement> plainStatements;

    @BeforeAll
    static void initStatements() {
        // 与项目 application.yml 的逻辑删除取值保持一致
        GlobalConfig globalConfig = GlobalConfigUtils.getGlobalConfig(CONFIGURATION);
        globalConfig.getDbConfig().setLogicDeleteValue("true");
        globalConfig.getDbConfig().setLogicNotDeleteValue("false");
        // 两个 Mapper 各注入一套语句: 语句 id 取自 Mapper 类名; MyBatis 的 assistant 不允许切换命名空间, 每个 Mapper 各建一个
        MapperBuilderAssistant mainAssistant = assistantFor(MainMapper.class);
        TableInfoHelper.initTableInfo(mainAssistant, SubEntity.class);
        mainStatements = injectAll(mainAssistant, MainMapper.class,
                TableInfoHelper.initTableInfo(mainAssistant, MainEntity.class));
        MapperBuilderAssistant plainAssistant = assistantFor(PlainMapper.class);
        plainStatements = injectAll(plainAssistant, PlainMapper.class,
                TableInfoHelper.initTableInfo(plainAssistant, PlainEntity.class));
    }

    /// 以 Mapper 类名为命名空间创建 assistant
    private static MapperBuilderAssistant assistantFor(Class<?> mapperClass) {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(CONFIGURATION, mapperClass.getName());
        assistant.setCurrentNamespace(mapperClass.getName());
        return assistant;
    }

    /// 把 7 个注入方法注册进 Configuration, 再按「命名空间.方法名」取回
    private static Map<String, MappedStatement> injectAll(MapperBuilderAssistant assistant, Class<?> mapperClass,
                                                          TableInfo tableInfo) {
        List<AbstractMethod> methods = List.<AbstractMethod>of(
                new SelectJoinCount(), new SelectJoinOne(), new SelectJoinList(), new SelectJoinPage(),
                new SelectJoinMap(), new SelectJoinMaps(), new SelectJoinMapsPage());
        for (AbstractMethod method : methods) {
            method.inject(assistant, mapperClass, tableInfo.getEntityType(), tableInfo);
        }
        Map<String, MappedStatement> statements = new LinkedHashMap<>();
        for (String methodName : JOIN_METHOD_NAMES) {
            statements.put(methodName, CONFIGURATION.getMappedStatement(mapperClass.getName() + "." + methodName));
        }
        return statements;
    }

    /// 按指定语句的 SQL 模板渲染最终 SQL(空白折叠)
    private static String renderSql(MappedStatement statement, DaxLambdaJoinWrapper<?> wrapper) {
        return statement.getBoundSql(Map.of("ew", wrapper)).getSql().replaceAll("\\s+", " ").trim();
    }

    /// 按 MainMapper 的指定语句渲染
    private static String renderMain(String methodName, DaxLambdaJoinWrapper<?> wrapper) {
        return renderSql(mainStatements.get(methodName), wrapper);
    }

    /// 带「指定列 + join + 等值条件 + 分组模糊条件 + 排序」的 wrapper
    private static DaxLambdaJoinWrapper<MainEntity> fullWrapper() {
        DaxLambdaJoinWrapper<MainEntity> wrapper = new DaxLambdaJoinWrapper<>();
        wrapper.selectAs(SubEntity::getName, MainResult::getSubName)
                .select(MainEntity::getNo)
                .leftJoin(SubEntity.class, SubEntity::getId, MainEntity::getUserId)
                .eq(MainEntity::getStatus, "enabled")
                .and(w -> w.like(MainEntity::getNo, "a")
                        .or()
                        .like(MainEntity::getNo, "b"))
                .orderByDesc(MainEntity::getId);
        return wrapper;
    }

    @Test
    @DisplayName("7 个注入方法均注册为独立语句")
    void shouldRegisterAllJoinMethods() {
        for (String methodName : JOIN_METHOD_NAMES) {
            assertTrue(CONFIGURATION.hasStatement(MainMapper.class.getName() + "." + methodName), methodName);
            assertTrue(CONFIGURATION.hasStatement(PlainMapper.class.getName() + "." + methodName), methodName);
        }
        assertEquals(JOIN_METHOD_NAMES, List.copyOf(mainStatements.keySet()));
        assertEquals(JOIN_METHOD_NAMES, List.copyOf(plainStatements.keySet()));
    }

    @Test
    @DisplayName("结果类型: One/List/Page 为主表实体, Count 为 Long, Map 系列为 Map")
    void shouldUseEntityResultTypeForDtoMethods() {
        assertEquals(MainEntity.class, mainStatements.get(SelectJoinOne.METHOD_NAME).getResultMaps().get(0).getType());
        assertEquals(MainEntity.class, mainStatements.get(SelectJoinList.METHOD_NAME).getResultMaps().get(0).getType());
        assertEquals(MainEntity.class, mainStatements.get(SelectJoinPage.METHOD_NAME).getResultMaps().get(0).getType());
        assertEquals(Long.class, mainStatements.get(SelectJoinCount.METHOD_NAME).getResultMaps().get(0).getType());
        assertEquals(Map.class, mainStatements.get(SelectJoinMap.METHOD_NAME).getResultMaps().get(0).getType());
        assertEquals(Map.class, mainStatements.get(SelectJoinMaps.METHOD_NAME).getResultMaps().get(0).getType());
        assertEquals(Map.class, mainStatements.get(SelectJoinMapsPage.METHOD_NAME).getResultMaps().get(0).getType());
    }

    @Test
    @DisplayName("无 select 无条件: 回落主表全部列(主键 + 自身字段 + 逐级父类字段) + 主表逻辑删除")
    void shouldRenderListSqlWithDefaultColumns() {
        // 默认列 = 主键在前, 其后为自身字段与逐级父类字段(MpBaseEntity -> MpRealDelEntity -> MpCreateEntity)
        assertEquals("SELECT t.id,t.no,t.status,t.user_id,t.deleted,t.last_modifier,t.last_modified_time,"
                        + "t.version,t.creator,t.create_time FROM t_main t WHERE t.deleted = false",
                renderMain(SelectJoinList.METHOD_NAME, new DaxLambdaJoinWrapper<>()));
    }

    @Test
    @DisplayName("指定列 + join + 等值条件 + 分组 + 排序: where 与排序分别落在 where 内外")
    void shouldRenderListSqlWithSelectJoinWhereOrderBy() {
        assertEquals("SELECT t1.name AS subName,t.no FROM t_main t LEFT JOIN t_sub t1 ON t1.id = t.user_id"
                        + " WHERE t.deleted = false AND t.status = ? AND (t.no LIKE ? OR t.no LIKE ?) ORDER BY t.id DESC",
                renderMain(SelectJoinList.METHOD_NAME, fullWrapper()));
    }

    @Test
    @DisplayName("One/Page/Map/Maps/MapsPage 与 List 渲染出完全相同的 SQL")
    void shouldRenderSameSqlForPageAndOne() {
        DaxLambdaJoinWrapper<MainEntity> wrapper = fullWrapper();
        String listSql = renderMain(SelectJoinList.METHOD_NAME, wrapper);

        assertEquals(listSql, renderMain(SelectJoinOne.METHOD_NAME, wrapper));
        assertEquals(listSql, renderMain(SelectJoinPage.METHOD_NAME, wrapper));
        assertEquals(listSql, renderMain(SelectJoinMap.METHOD_NAME, wrapper));
        assertEquals(listSql, renderMain(SelectJoinMaps.METHOD_NAME, wrapper));
        assertEquals(listSql, renderMain(SelectJoinMapsPage.METHOD_NAME, wrapper));
    }

    @Test
    @DisplayName("Count: 不带排序列与选择列, 仅保留 join 与 where")
    void shouldRenderCountSqlWithoutColumnsAndOrderBy() {
        assertEquals("SELECT COUNT(*) FROM t_main t LEFT JOIN t_sub t1 ON t1.id = t.user_id"
                        + " WHERE t.deleted = false AND t.status = ? AND (t.no LIKE ? OR t.no LIKE ?)",
                renderMain(SelectJoinCount.METHOD_NAME, fullWrapper()));
    }

    @Test
    @DisplayName("主表无逻辑删除且无条件: 不输出 where")
    void shouldOmitWhereWhenNoLogicDeleteAndNoCondition() {
        assertEquals("SELECT t.id,t.name FROM t_plain t",
                renderSql(plainStatements.get(SelectJoinList.METHOD_NAME), new DaxLambdaJoinWrapper<>()));
    }

    @Test
    @DisplayName("主表无逻辑删除: where 内直接以条件开头, 不带逻辑删除前缀")
    void shouldBuildWhereWithoutLogicDeletePrefix() {
        DaxLambdaJoinWrapper<PlainEntity> wrapper = new DaxLambdaJoinWrapper<>();
        wrapper.eq(PlainEntity::getName, "a");

        assertEquals("SELECT t.id,t.name FROM t_plain t WHERE t.name = ?",
                renderSql(plainStatements.get(SelectJoinList.METHOD_NAME), wrapper));
    }

    @Test
    @DisplayName("每个 ? 占位都有对应的参数映射")
    void shouldBindParameterMappingsForAllPlaceholders() {
        DaxLambdaJoinWrapper<MainEntity> wrapper = fullWrapper();
        // 分组外的 1 个等值条件 + 分组内的 2 个模糊条件
        assertEquals(3, wrapper.getParamNameValuePairs().size());
        for (String methodName : List.of(SelectJoinList.METHOD_NAME, SelectJoinCount.METHOD_NAME)) {
            BoundSql boundSql = mainStatements.get(methodName).getBoundSql(Map.of("ew", wrapper));
            long placeholderCount = boundSql.getSql().chars().filter(ch -> ch == '?').count();

            assertTrue(placeholderCount > 0, methodName);
            assertEquals(placeholderCount, boundSql.getParameterMappings().size(), methodName);
        }
    }
}
