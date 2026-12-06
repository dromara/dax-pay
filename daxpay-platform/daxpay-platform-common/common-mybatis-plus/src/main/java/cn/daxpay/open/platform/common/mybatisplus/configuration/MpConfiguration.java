package cn.daxpay.open.platform.common.mybatisplus.configuration;

import cn.daxpay.open.platform.common.mybatisplus.handler.SnowflakeIdentifierGenerator;
import cn.daxpay.open.platform.common.mybatisplus.interceptor.MpInterceptor;
import cn.daxpay.open.platform.common.mybatisplus.join.injector.DaxJoinSqlInjector;
import cn.daxpay.open.platform.common.mybatisplus.join.interceptor.DaxJoinResultInterceptor;
import com.baomidou.mybatisplus.core.incrementer.IdentifierGenerator;
import com.baomidou.mybatisplus.core.injector.ISqlInjector;
import com.baomidou.mybatisplus.extension.parser.JsqlParserGlobal;
import com.baomidou.mybatisplus.extension.parser.cache.JdkSerialCaffeineJsqlParseCache;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import lombok.RequiredArgsConstructor;
import org.apache.ibatis.plugin.Interceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;

/// # mybatis自动配置
///
@Configuration
@RequiredArgsConstructor
public class MpConfiguration {

    /*
     * MyBatis-Plus 本地缓存 SQL 解析，这对于分页、租户等插件特别有效。
     */
    static {
        JsqlParserGlobal.setJsqlParseCache(new JdkSerialCaffeineJsqlParseCache(
                (cache) -> cache.maximumSize(1024)
                        .expireAfterWrite(5, TimeUnit.SECONDS))
        );
    }

    /// 使用多个功能需要注意顺序关系,建议使用如下顺序 多租户,动态表名 分页,乐观锁 sql性能规范,防止全表更新与删除
    /// 总结: 对sql进行单次改造的优先放入,不对sql进行改造的最后放入
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor(List<MpInterceptor> interceptors) {
        var interceptor = new MybatisPlusInterceptor();
        interceptors.stream()
            .sorted(Comparator.comparing(MpInterceptor::getSortNo))
            .map(MpInterceptor::getInnerInterceptor)
            .forEach(interceptor::addInnerInterceptor);

        return interceptor;
    }

    /// 数据库主键生成
    @Bean
    public IdentifierGenerator idGenerator() {
        return new SnowflakeIdentifierGenerator();
    }

    /// 多表查询 SQL 注入器
    ///
    /// 仅对 [cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper] 子接口追加连表查询方法,
    /// 不替换 MyBatis-Plus 默认方法。
    @Bean
    @Primary
    public ISqlInjector sqlInjector() {
        return new DaxJoinSqlInjector();
    }

    /// 多表查询动态结果映射拦截器
    ///
    /// 按 Mapper 方法传入的 DTO 类型重建 ResultMap, 同时承担子表逻辑删除后的列别名映射。
    @Bean
    public Interceptor daxJoinResultInterceptor() {
        return new DaxJoinResultInterceptor();
    }

}

