package cn.daxpay.open.platform.common.mybatisplus.join.interceptor;

import cn.daxpay.open.platform.common.mybatisplus.join.constant.DaxJoinConstant;
import cn.daxpay.open.platform.common.mybatisplus.join.wrapper.DaxLambdaJoinWrapper;
import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Getter;
import lombok.Setter;
import org.apache.ibatis.binding.MapperMethod;
import org.apache.ibatis.cache.CacheKey;
import org.apache.ibatis.cache.impl.PerpetualCache;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.ResultMap;
import org.apache.ibatis.mapping.ResultSetType;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.mapping.SqlSource;
import org.apache.ibatis.mapping.StatementType;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.InterceptorChain;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// # 多表查询动态结果映射拦截器测试
///
/// 不连库, 用假 Executor 记录拦截器链末端收到的 MappedStatement。
class DaxJoinResultInterceptorTest {

    /// 测试主表实体
    @Getter
    @Setter
    @TableName("t_user")
    static class UserEntity {

        private Long id;
    }

    /// 测试结果类
    @Getter
    @Setter
    static class Dto {

        private Long id;
    }

    /// 另一个结果类(验证按结果类分别缓存)
    @Getter
    @Setter
    static class AnotherDto {

        private Long id;
    }

    private final MybatisConfiguration configuration = new MybatisConfiguration();

    /// 原始语句(结果类型 = 主表实体, 模拟注入方法注册时固定的 resultType)
    private MappedStatement original;

    /// 拦截器链末端的假 Executor 最终收到的 MappedStatement
    private MappedStatement received;

    @BeforeEach
    void initStatement() {
        SqlSource sqlSource = parameter -> new BoundSql(configuration, "SELECT t.id FROM t_user t", List.of(), parameter);
        ResultMap resultMap = new ResultMap.Builder(configuration, "test:rm", UserEntity.class, List.of()).build();
        original = new MappedStatement.Builder(configuration, "test.selectJoinList", sqlSource, SqlCommandType.SELECT)
                .resultMaps(List.of(resultMap))
                .build();
        received = null;
    }

    /// 按注册顺序把插件套到假 Executor 上(后注册者在外侧)
    private Executor executor(Interceptor... interceptors) {
        Executor target = (Executor) Proxy.newProxyInstance(Executor.class.getClassLoader(), new Class<?>[]{Executor.class},
                (proxy, method, args) -> {
                    if ("query".equals(method.getName()) && args[0] instanceof MappedStatement statement) {
                        received = statement;
                        return List.of();
                    }
                    if ("createCacheKey".equals(method.getName())) {
                        return new CacheKey();
                    }
                    return null;
                });
        InterceptorChain chain = new InterceptorChain();
        for (Interceptor interceptor : interceptors) {
            chain.addInterceptor(interceptor);
        }
        return (Executor) chain.pluginAll(target);
    }

    /// 连表查询的 Mapper 方法参数(结果类为 null 表示 Map 结果, 不带结果类参数)
    private Map<String, Object> joinParams(Class<?> resultType) {
        MapperMethod.ParamMap<Object> param = new MapperMethod.ParamMap<>();
        param.put(Constants.WRAPPER, new DaxLambdaJoinWrapper<>());
        if (resultType != null) {
            param.put(DaxJoinConstant.RESULT_TYPE_CLASS, resultType);
        }
        return param;
    }

    /// 按指定语句 id 构建一条原始语句(结果类型 = 主表实体)
    private MappedStatement statement(String id) {
        ResultMap resultMap = new ResultMap.Builder(configuration, id + ":rm", UserEntity.class, List.of()).build();
        return new MappedStatement.Builder(configuration, id, original.getSqlSource(), SqlCommandType.SELECT)
                .resultMaps(List.of(resultMap))
                .build();
    }

    @Test
    @DisplayName("4 参 query: 按传入的结果类重建结果映射")
    void shouldReplaceResultMapOnFourArgQuery() throws SQLException {
        Executor executor = executor(new DaxJoinResultInterceptor());

        executor.query(original, joinParams(Dto.class), RowBounds.DEFAULT, null);

        assertEquals(Dto.class, received.getResultMaps().get(0).getType());
        assertTrue(received.getResultMaps().get(0).getAutoMapping());
    }

    @Test
    @DisplayName("6 参 query: 同样重建结果映射")
    void shouldReplaceResultMapOnSixArgQuery() throws SQLException {
        Executor executor = executor(new DaxJoinResultInterceptor());
        Map<String, Object> param = joinParams(Dto.class);

        executor.query(original, param, RowBounds.DEFAULT, null, new CacheKey(), original.getBoundSql(param));

        assertEquals(Dto.class, received.getResultMaps().get(0).getType());
    }

    @Test
    @DisplayName("注册在 MybatisPlusInterceptor 内侧(它走 6 参重载下调)时仍生效")
    void shouldReplaceResultMapWhenInsideMybatisPlusInterceptor() throws SQLException {
        MybatisPlusInterceptor mybatisPlusInterceptor = new MybatisPlusInterceptor();
        PaginationInnerInterceptor pagination = new PaginationInnerInterceptor(DbType.POSTGRE_SQL);
        pagination.setOptimizeJoin(false);
        mybatisPlusInterceptor.addInnerInterceptor(pagination);
        // 先注册本拦截器、后注册分页插件: 分页插件在外侧, 它内部以 6 参重载调到本拦截器
        Executor executor = executor(new DaxJoinResultInterceptor(), mybatisPlusInterceptor);
        Map<String, Object> param = joinParams(Dto.class);
        Page<Dto> page = new Page<>(1, 2);
        // 只验证主查询, 不触发 count
        page.setSearchCount(false);
        param.put("page", page);

        executor.query(original, param, RowBounds.DEFAULT, null);

        assertEquals(Dto.class, received.getResultMaps().get(0).getType());
    }

    @Test
    @DisplayName("同一语句 + 同一结果类复用缓存的 MappedStatement")
    void shouldCacheRebuiltStatement() throws SQLException {
        Executor executor = executor(new DaxJoinResultInterceptor());

        executor.query(original, joinParams(Dto.class), RowBounds.DEFAULT, null);
        MappedStatement first = received;
        executor.query(original, joinParams(Dto.class), RowBounds.DEFAULT, null);

        assertSame(first, received);
    }

    @Test
    @DisplayName("Map 结果(未传结果类 / 结果类为 Map)不替换")
    void shouldKeepStatementForMapResult() throws SQLException {
        Executor executor = executor(new DaxJoinResultInterceptor());

        executor.query(original, joinParams(null), RowBounds.DEFAULT, null);
        assertSame(original, received);

        executor.query(original, joinParams(Map.class), RowBounds.DEFAULT, null);
        assertSame(original, received);
    }

    // ==================== 不替换的场景 ====================

    @Test
    @DisplayName("参数缺少 ew 时放行, 末端收到原语句")
    void shouldKeepStatementWhenWrapperParamMissing() throws SQLException {
        Executor executor = executor(new DaxJoinResultInterceptor());
        Map<String, Object> param = new MapperMethod.ParamMap<>();
        param.put(DaxJoinConstant.RESULT_TYPE_CLASS, Dto.class);

        executor.query(original, param, RowBounds.DEFAULT, null);

        assertSame(original, received);
    }

    @Test
    @DisplayName("ew 不是连表 wrapper(普通 LambdaQueryWrapper)时放行, 末端收到原语句")
    void shouldKeepStatementWhenWrapperIsNotJoinWrapper() throws SQLException {
        Executor executor = executor(new DaxJoinResultInterceptor());
        Map<String, Object> param = new MapperMethod.ParamMap<>();
        param.put(Constants.WRAPPER, new LambdaQueryWrapper<UserEntity>());
        param.put(DaxJoinConstant.RESULT_TYPE_CLASS, Dto.class);

        executor.query(original, param, RowBounds.DEFAULT, null);

        assertSame(original, received);
    }

    // ==================== 重建语句的内容 ====================

    @Test
    @DisplayName("重建的语句沿用原语句的属性, 仅替换结果映射")
    void shouldCopyStatementAttributesIntoRebuiltOne() throws SQLException {
        // 语句 id 独一无二: 拦截器按「语句 id + 结果类」静态缓存, 复用其它用例的 id 会命中它们的缓存实例
        MappedStatement source = new MappedStatement.Builder(configuration, "test.attributes.selectJoinList",
                        original.getSqlSource(), SqlCommandType.SELECT)
                .resource("test-attributes.xml")
                .statementType(StatementType.PREPARED)
                .timeout(7)
                .fetchSize(99)
                .resultSetType(ResultSetType.SCROLL_INSENSITIVE)
                .cache(new PerpetualCache("test-attributes"))
                .useCache(true)
                .flushCacheRequired(true)
                .build();
        Executor executor = executor(new DaxJoinResultInterceptor());

        executor.query(source, joinParams(Dto.class), RowBounds.DEFAULT, null);

        MappedStatement rebuilt = received;
        assertNotSame(source, rebuilt);
        assertEquals(source.getId(), rebuilt.getId());
        assertEquals(source.getSqlCommandType(), rebuilt.getSqlCommandType());
        assertSame(source.getSqlSource(), rebuilt.getSqlSource());
        assertSame(source.getParameterMap(), rebuilt.getParameterMap());
        assertEquals(source.getResource(), rebuilt.getResource());
        assertEquals(source.getStatementType(), rebuilt.getStatementType());
        assertEquals(source.getResultSetType(), rebuilt.getResultSetType());
        assertSame(source.getCache(), rebuilt.getCache());
        // 以下四项区别于 MappedStatement.Builder 的默认值, 与原语句相等才有区分度
        assertEquals(source.getTimeout(), rebuilt.getTimeout());
        assertEquals(source.getFetchSize(), rebuilt.getFetchSize());
        assertEquals(source.isUseCache(), rebuilt.isUseCache());
        assertEquals(source.isFlushCacheRequired(), rebuilt.isFlushCacheRequired());
        assertEquals(Integer.valueOf(7), rebuilt.getTimeout());
        assertEquals(Integer.valueOf(99), rebuilt.getFetchSize());
        assertTrue(rebuilt.isUseCache());
        assertTrue(rebuilt.isFlushCacheRequired());

        assertEquals(1, rebuilt.getResultMaps().size());
        assertEquals(Dto.class, rebuilt.getResultMaps().get(0).getType());
        assertEquals(Boolean.TRUE, rebuilt.getResultMaps().get(0).getAutoMapping());
        assertTrue(rebuilt.getResultMaps().get(0).getResultMappings().isEmpty());
    }

    @Test
    @DisplayName("注册在 MybatisPlusInterceptor 外侧时: 4 参 query 先重建结果映射, 再转交分页插件")
    void shouldReplaceResultMapWhenOutsideMybatisPlusInterceptor() throws SQLException {
        MybatisPlusInterceptor mybatisPlusInterceptor = new MybatisPlusInterceptor();
        PaginationInnerInterceptor pagination = new PaginationInnerInterceptor(DbType.POSTGRE_SQL);
        pagination.setOptimizeJoin(false);
        mybatisPlusInterceptor.addInnerInterceptor(pagination);
        // 先注册分页插件、后注册本拦截器: 本拦截器在外侧, 4 参 query 先经过它, 再调到分页插件
        Executor executor = executor(mybatisPlusInterceptor, new DaxJoinResultInterceptor());
        Map<String, Object> param = joinParams(Dto.class);
        Page<Dto> page = new Page<>(1, 2);
        // 只验证主查询, 不触发 count
        page.setSearchCount(false);
        param.put("page", page);

        executor.query(original, param, RowBounds.DEFAULT, null);

        assertEquals(Dto.class, received.getResultMaps().get(0).getType());
    }

    @Test
    @DisplayName("按结果类分别缓存: 不同结果类各得一个重建语句, 同一结果类复用同一实例")
    void shouldCachePerResultType() throws SQLException {
        MappedStatement source = statement("test.cache.selectJoinList");
        Executor executor = executor(new DaxJoinResultInterceptor());

        executor.query(source, joinParams(Dto.class), RowBounds.DEFAULT, null);
        MappedStatement dtoStatement = received;
        executor.query(source, joinParams(AnotherDto.class), RowBounds.DEFAULT, null);
        MappedStatement anotherDtoStatement = received;
        executor.query(source, joinParams(Dto.class), RowBounds.DEFAULT, null);

        assertNotSame(dtoStatement, anotherDtoStatement);
        assertEquals(Dto.class, dtoStatement.getResultMaps().get(0).getType());
        assertEquals(AnotherDto.class, anotherDtoStatement.getResultMaps().get(0).getType());
        assertSame(dtoStatement, received);
    }
}
