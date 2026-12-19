package cn.daxpay.open.payment.merchant.dao.appinfo;

import cn.daxpay.open.payment.merchant.entity.appinfo.MchAppInfo;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.injector.DefaultSqlInjector;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MchAppInfoUpdateTest {

    @Test
    void onlyDedicatedUpdateWritesAllocation() {
        var config = new MybatisConfiguration();
        var namespace = MchAppInfoMapper.class.getName();
        var assistant = new MapperBuilderAssistant(config, namespace);
        assistant.setCurrentNamespace(namespace);
        TableInfoHelper.initTableInfo(assistant, MchAppInfo.class);
        new DefaultSqlInjector().inspectInject(assistant, MchAppInfoMapper.class);

        var stale = new MchAppInfo().setAppName("更名").setAllocation(false);
        var edit = config.getMappedStatement(namespace + ".updateById")
                .getBoundSql(Map.of("et", stale)).getSql();
        assertTrue(edit.contains("app_name"), edit);
        assertFalse(edit.contains("allocation"), edit);

        var wrapper = new LambdaUpdateWrapper<>(MchAppInfo.class)
                .eq(MchAppInfo::getId, 1L)
                .set(MchAppInfo::isAllocation, true);
        var params = new HashMap<String, Object>();
        params.put("ew", wrapper);
        params.put("et", null);
        var toggle = config.getMappedStatement(namespace + ".update").getBoundSql(params).getSql();
        assertTrue(toggle.contains("allocation"), toggle);
        assertFalse(toggle.contains("app_name"), toggle);
    }
}
