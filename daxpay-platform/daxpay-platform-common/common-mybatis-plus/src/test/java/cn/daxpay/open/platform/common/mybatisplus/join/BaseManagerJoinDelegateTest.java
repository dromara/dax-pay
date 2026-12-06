package cn.daxpay.open.platform.common.mybatisplus.join;

import cn.daxpay.open.platform.common.mybatisplus.base.MpIdEntity;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinWrapper;
import cn.daxpay.open.platform.common.mybatisplus.join.wrapper.DaxLambdaJoinWrapper;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Getter;
import lombok.Setter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/// # BaseManager 连表查询委托测试
///
/// 业务侧的连表查询统一经 [BaseManager] 转调 Mapper, 本类验证 7 个委托方法的方法名与参数原样传递。
/// 不连库, Mapper 用记录调用的动态代理替代。
class BaseManagerJoinDelegateTest {

    /// 测试主表实体
    @Getter
    @Setter
    @TableName("t_order")
    static class OrderEntity extends MpIdEntity {

        private String orderNo;
    }

    /// 测试结果类
    @Getter
    @Setter
    static class OrderDto {

        private Long id;
    }

    /// 测试用 Mapper
    interface OrderMapper extends DaxJoinMapper<OrderEntity> {
    }

    /// 测试用 Manager
    static class OrderManager extends BaseManager<OrderMapper, OrderEntity> {
    }

    /// 记录被调方法名的 Mapper: 只记录连表查询方法, 其余方法不处理
    private static OrderMapper recordingMapper(List<String> calls, List<Object[]> args) {
        InvocationHandler handler = (proxy, method, methodArgs) -> {
            if (method.getName().startsWith("selectJoin")) {
                calls.add(method.getName());
                args.add(methodArgs);
            }
            return null;
        };
        return (OrderMapper) Proxy.newProxyInstance(OrderMapper.class.getClassLoader(), new Class<?>[]{OrderMapper.class}, handler);
    }

    /// 持有指定 Mapper 的 Manager(基类字段由依赖注入, 此处直接反射赋值)
    private static OrderManager managerWith(OrderMapper mapper) throws ReflectiveOperationException {
        OrderManager manager = new OrderManager();
        Field baseMapper = BaseManager.class.getDeclaredField("baseMapper");
        baseMapper.setAccessible(true);
        baseMapper.set(manager, mapper);
        return manager;
    }

    @Test
    @DisplayName("7 个连表查询方法按原名原参转调 Mapper")
    void shouldDelegateAllJoinMethods() throws ReflectiveOperationException {
        List<String> calls = new ArrayList<>();
        List<Object[]> args = new ArrayList<>();
        OrderManager manager = managerWith(recordingMapper(calls, args));
        DaxJoinWrapper wrapper = new DaxLambdaJoinWrapper<>();
        Page<OrderDto> page = new Page<>(1, 10);
        Page<Map<String, Object>> mapPage = new Page<>(1, 10);

        manager.selectJoinCount(wrapper);
        manager.selectJoinOne(OrderDto.class, wrapper);
        manager.selectJoinList(OrderDto.class, wrapper);
        manager.selectJoinListPage(page, OrderDto.class, wrapper);
        manager.selectJoinMap(wrapper);
        manager.selectJoinMaps(wrapper);
        manager.selectJoinMapsPage(mapPage, wrapper);

        assertEquals(List.of("selectJoinCount", "selectJoinOne", "selectJoinList", "selectJoinPage",
                "selectJoinMap", "selectJoinMaps", "selectJoinMapsPage"), calls);
        // 参数原样传递(分页实例、结果类、wrapper 均为同一引用)
        assertSame(wrapper, args.get(0)[0]);
        assertSame(OrderDto.class, args.get(1)[0]);
        assertSame(wrapper, args.get(1)[1]);
        assertSame(OrderDto.class, args.get(2)[0]);
        assertSame(wrapper, args.get(2)[1]);
        assertSame(page, args.get(3)[0]);
        assertSame(OrderDto.class, args.get(3)[1]);
        assertSame(wrapper, args.get(3)[2]);
        assertSame(wrapper, args.get(4)[0]);
        assertSame(wrapper, args.get(5)[0]);
        assertSame(mapPage, args.get(6)[0]);
        assertSame(wrapper, args.get(6)[1]);
    }
}
