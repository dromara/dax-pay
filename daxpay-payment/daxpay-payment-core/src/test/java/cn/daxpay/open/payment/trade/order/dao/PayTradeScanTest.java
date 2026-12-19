package cn.daxpay.open.payment.trade.order.dao;

import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.platform.common.mybatisplus.extension.DaxLambdaQueryChainWrapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.injector.DefaultSqlInjector;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.core.toolkit.GlobalConfigUtils;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PayTradeScanTest {

    @Test
    void timeoutQueriesExcludeDeletedContainers() {
        int queries = 0;
        for (var method : PayTradeMapper.class.getDeclaredMethods()) {
            if (method.getName().equals("findNormalTimeoutTrades") || method.getName().equals("findGatewayTimeoutTrades")) {
                var sql = method.getAnnotation(Select.class).value()[0];
                assertTrue(sql.contains("t.deleted=false"));
                assertTrue(sql.contains("o.deleted = false"));
                queries++;
            }
        }
        assertEquals(2, queries);
    }

    @Test
    void allocationScanKeepsIndexPredicateAndBindsOnlyCutoff() {
        var config = new MybatisConfiguration();
        var db = GlobalConfigUtils.getGlobalConfig(config).getDbConfig();
        db.setLogicDeleteValue("true");
        db.setLogicNotDeleteValue("false");
        var namespace = PayTradeMapper.class.getName();
        var assistant = new MapperBuilderAssistant(config, namespace);
        assistant.setCurrentNamespace(namespace);
        TableInfoHelper.initTableInfo(assistant, PayTrade.class);
        new DefaultSqlInjector().inspectInject(assistant, PayTradeMapper.class);
        var query = new DaxLambdaQueryChainWrapper<>(Mockito.mock(PayTradeMapper.class), PayTrade.class);
        var manager = new PayTradeManager() {
            @Override
            public List<PayTrade> listLimit(int size, Consumer<LambdaQueryChainWrapper<PayTrade>> customizer) {
                assertEquals(100, size);
                customizer.accept(query);
                return List.of();
            }
        };
        manager.findTimeoutAllocTrades(OffsetDateTime.parse("2026-12-01T00:00:00Z"), 100);
        var statement = config.getMappedStatement(namespace + ".selectList");
        var bound = statement.getBoundSql(Map.of("ew", query.getWrapper()));
        var sql = bound.getSql().replaceAll("\\s+", "");
        assertTrue(sql.contains("deleted=false"), sql);
        assertTrue(sql.contains("alloc_status='none'"), sql);
        assertTrue(sql.contains("status='success'"), sql);
        assertTrue(sql.contains("pay_time<?"), sql);
        assertEquals(1, bound.getParameterMappings().size());
    }
}
