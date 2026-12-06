package cn.daxpay.open.platform.common.mybatisplus.join.interceptor;

import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinWrapper;
import cn.daxpay.open.platform.common.mybatisplus.join.constant.DaxJoinConstant;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.cache.CacheKey;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.ResultMap;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Signature;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/// # 多表查询动态结果映射拦截器
///
/// 连表查询的目标结果类由 Mapper 方法参数在运行时传入, 而 MappedStatement 的 resultType 在启动时固定,
/// 故在查询前按目标 DTO 重建 ResultMap(type=DTO, autoMapping=true):
/// - [cn.daxpay.open.platform.common.mybatisplus.join.wrapper.DaxLambdaJoinWrapper#selectAs] 生成的列别名直接匹配 DTO 属性
/// - `selectAll` 的列按下划线转驼峰自动映射(依赖全局 map-underscore-to-camel-case)
///
/// 结果按 `MappedStatement.id + DTO` 缓存, 不重复构建。
///
/// 同时拦截 4 参与 6 参两个 `Executor.query`: MyBatis-Plus 的 [com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor]
/// 内部以 6 参重载调用下游 Executor, 只拦 4 参时本拦截器必须排在它外侧才生效, 注册顺序不受控时会静默失效。
///
@Intercepts({
        @Signature(type = Executor.class, method = "query",
                args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class}),
        @Signature(type = Executor.class, method = "query",
                args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class,
                        CacheKey.class, BoundSql.class})})
public class DaxJoinResultInterceptor implements Interceptor {

    private static final Map<String, MappedStatement> MAPPED_STATEMENT_CACHE = new ConcurrentHashMap<>();

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        Object[] args = invocation.getArgs();
        if (args[0] instanceof MappedStatement mappedStatement && args[1] instanceof Map<?, ?> parameterMap) {
            // MyBatis 的 ParamMap#get 对不存在的 key 会抛 BindingException, 必须先 containsKey
            if (!parameterMap.containsKey(Constants.WRAPPER)
                    || !parameterMap.containsKey(DaxJoinConstant.RESULT_TYPE_CLASS)) {
                return invocation.proceed();
            }
            Object wrapper = parameterMap.get(Constants.WRAPPER);
            Object resultType = parameterMap.get(DaxJoinConstant.RESULT_TYPE_CLASS);
            if (wrapper instanceof DaxJoinWrapper && resultType instanceof Class<?> clazz && clazz != Map.class) {
                args[0] = getMappedStatement(mappedStatement, clazz);
            }
        }
        return invocation.proceed();
    }

    /// 获取按目标 DTO 重建的 MappedStatement
    private MappedStatement getMappedStatement(MappedStatement mappedStatement, Class<?> resultType) {
        String cacheKey = mappedStatement.getId() + ":" + resultType.getName();
        return MAPPED_STATEMENT_CACHE.computeIfAbsent(cacheKey,
                key -> buildMappedStatement(mappedStatement, resultType, key));
    }

    /// 构建 ResultMap 替换后的 MappedStatement
    private MappedStatement buildMappedStatement(MappedStatement mappedStatement, Class<?> resultType, String resultMapId) {
        ResultMap resultMap = new ResultMap.Builder(mappedStatement.getConfiguration(), resultMapId, resultType,
                Collections.emptyList(), true).build();
        return new MappedStatement.Builder(mappedStatement.getConfiguration(), mappedStatement.getId(),
                mappedStatement.getSqlSource(), mappedStatement.getSqlCommandType())
                .resource(mappedStatement.getResource())
                .fetchSize(mappedStatement.getFetchSize())
                .statementType(mappedStatement.getStatementType())
                .timeout(mappedStatement.getTimeout())
                .parameterMap(mappedStatement.getParameterMap())
                .resultSetType(mappedStatement.getResultSetType())
                .cache(mappedStatement.getCache())
                .flushCacheRequired(mappedStatement.isFlushCacheRequired())
                .useCache(mappedStatement.isUseCache())
                .resultMaps(Collections.singletonList(resultMap))
                .build();
    }
}
