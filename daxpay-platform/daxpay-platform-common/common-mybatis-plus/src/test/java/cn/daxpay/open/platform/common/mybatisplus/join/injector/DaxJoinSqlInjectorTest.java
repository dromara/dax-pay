package cn.daxpay.open.platform.common.mybatisplus.join.injector;

import cn.daxpay.open.platform.common.mybatisplus.base.MpIdEntity;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import cn.daxpay.open.platform.common.mybatisplus.join.method.SelectJoinCount;
import cn.daxpay.open.platform.common.mybatisplus.join.method.SelectJoinList;
import cn.daxpay.open.platform.common.mybatisplus.join.method.SelectJoinMap;
import cn.daxpay.open.platform.common.mybatisplus.join.method.SelectJoinMaps;
import cn.daxpay.open.platform.common.mybatisplus.join.method.SelectJoinMapsPage;
import cn.daxpay.open.platform.common.mybatisplus.join.method.SelectJoinOne;
import cn.daxpay.open.platform.common.mybatisplus.join.method.SelectJoinPage;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.injector.AbstractMethod;
import com.baomidou.mybatisplus.core.injector.DefaultSqlInjector;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import lombok.Getter;
import lombok.Setter;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// # 多表查询 SQL 注入器测试
///
/// 不连库, 验证注入器只对 [DaxJoinMapper] 子接口追加连表方法, 且不替换 MyBatis-Plus 默认方法。
class DaxJoinSqlInjectorTest {

    /// 7 个连表方法名(与注入器的追加顺序一致)
    private static final List<String> JOIN_METHOD_NAMES = List.of(
            SelectJoinCount.METHOD_NAME, SelectJoinOne.METHOD_NAME, SelectJoinList.METHOD_NAME,
            SelectJoinPage.METHOD_NAME, SelectJoinMap.METHOD_NAME, SelectJoinMaps.METHOD_NAME,
            SelectJoinMapsPage.METHOD_NAME);

    /// MP 默认注入的语句(验证未被替换)
    private static final List<String> DEFAULT_METHOD_NAMES = List.of("insert", "selectList", "selectById", "updateById", "deleteById");

    /// 测试实体
    @Getter
    @Setter
    @TableName("t_join")
    static class JoinEntity extends MpIdEntity {

        private String name;
    }

    /// 连表 Mapper
    interface JoinMapper extends DaxJoinMapper<JoinEntity> {
    }

    /// 普通 MP Mapper
    interface PlainBaseMapper extends BaseMapper<JoinEntity> {
    }

    /// 每个用例独立的 Configuration(inspectInject 按 Configuration 记录已注入的 Mapper, 不重复注入)
    private MybatisConfiguration configuration;

    /// 测试实体的表信息
    private TableInfo tableInfo;

    /// 连表 Mapper 的 assistant
    private MapperBuilderAssistant assistant;

    @BeforeEach
    void initTableInfo() {
        configuration = new MybatisConfiguration();
        // inspectInject 要求注入前已初始化表信息
        assistant = assistantFor(JoinMapper.class);
        tableInfo = TableInfoHelper.initTableInfo(assistant, JoinEntity.class);
    }

    /// 以 Mapper 类名为命名空间创建 assistant
    private MapperBuilderAssistant assistantFor(Class<?> mapperClass) {
        MapperBuilderAssistant builderAssistant = new MapperBuilderAssistant(configuration, mapperClass.getName());
        builderAssistant.setCurrentNamespace(mapperClass.getName());
        return builderAssistant;
    }

    /// 取一批注入方法的方法名(保持顺序)
    private static Set<String> methodNames(List<AbstractMethod> methods) {
        Set<String> names = new LinkedHashSet<>();
        for (AbstractMethod method : methods) {
            names.add(methodName(method));
        }
        return names;
    }

    /// 取注入方法的方法名(父类 AbstractMethod 的 methodName 为 protected 字段, 无公开访问器)
    private static String methodName(AbstractMethod method) {
        try {
            Field field = AbstractMethod.class.getDeclaredField("methodName");
            field.setAccessible(true);
            return (String) field.get(method);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    @Test
    @DisplayName("DaxJoinMapper 子接口: 在 MP 默认方法之外追加 7 个连表方法")
    void shouldAppendJoinMethodsForDaxJoinMapper() {
        List<AbstractMethod> joinMethods = new DaxJoinSqlInjector().getMethodList(configuration, JoinMapper.class, tableInfo);
        List<AbstractMethod> defaultMethods = new DefaultSqlInjector().getMethodList(configuration, JoinMapper.class, tableInfo);
        Set<String> names = methodNames(joinMethods);
        Set<String> defaultNames = methodNames(defaultMethods);

        for (String methodName : JOIN_METHOD_NAMES) {
            assertTrue(names.contains(methodName), methodName);
        }
        // 默认方法原样保留, 只追加不替换
        assertTrue(names.containsAll(defaultNames));
        assertEquals(defaultNames.size() + 7, names.size());
        assertEquals(defaultMethods.size() + 7, joinMethods.size());
    }

    @Test
    @DisplayName("普通 BaseMapper 子接口: 不追加任何连表方法")
    void shouldNotAppendJoinMethodsForPlainBaseMapper() {
        List<AbstractMethod> plainMethods = new DaxJoinSqlInjector().getMethodList(configuration, PlainBaseMapper.class, tableInfo);
        List<AbstractMethod> defaultMethods = new DefaultSqlInjector().getMethodList(configuration, PlainBaseMapper.class, tableInfo);
        Set<String> names = methodNames(plainMethods);

        assertTrue(names.stream().noneMatch(name -> name.startsWith("selectJoin")));
        assertEquals(methodNames(defaultMethods), names);
        assertEquals(defaultMethods.size(), plainMethods.size());
    }

    @Test
    @DisplayName("inspectInject: 连表语句与 MP 默认语句一并注册进 Configuration")
    void shouldInjectJoinStatementsIntoConfiguration() {
        new DaxJoinSqlInjector().inspectInject(assistant, JoinMapper.class);

        String namespace = JoinMapper.class.getName();
        for (String methodName : JOIN_METHOD_NAMES) {
            assertTrue(configuration.hasStatement(namespace + "." + methodName), methodName);
        }
        // MP 默认方法未被替换
        for (String methodName : DEFAULT_METHOD_NAMES) {
            assertTrue(configuration.hasStatement(namespace + "." + methodName), methodName);
        }
    }

    @Test
    @DisplayName("inspectInject: 普通 BaseMapper 不注册连表语句, 默认语句照常注册")
    void shouldKeepPlainMapperWithoutJoinStatements() {
        MapperBuilderAssistant plainAssistant = assistantFor(PlainBaseMapper.class);
        new DaxJoinSqlInjector().inspectInject(plainAssistant, PlainBaseMapper.class);

        String namespace = PlainBaseMapper.class.getName();
        for (String methodName : JOIN_METHOD_NAMES) {
            assertFalse(configuration.hasStatement(namespace + "." + methodName), methodName);
        }
        for (String methodName : DEFAULT_METHOD_NAMES) {
            assertTrue(configuration.hasStatement(namespace + "." + methodName), methodName);
        }
    }
}
