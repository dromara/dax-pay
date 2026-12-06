package cn.daxpay.open.platform.common.mybatisplus.join.injector;

import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import cn.daxpay.open.platform.common.mybatisplus.join.method.SelectJoinCount;
import cn.daxpay.open.platform.common.mybatisplus.join.method.SelectJoinList;
import cn.daxpay.open.platform.common.mybatisplus.join.method.SelectJoinMap;
import cn.daxpay.open.platform.common.mybatisplus.join.method.SelectJoinMaps;
import cn.daxpay.open.platform.common.mybatisplus.join.method.SelectJoinMapsPage;
import cn.daxpay.open.platform.common.mybatisplus.join.method.SelectJoinOne;
import cn.daxpay.open.platform.common.mybatisplus.join.method.SelectJoinPage;
import com.baomidou.mybatisplus.core.injector.AbstractMethod;
import com.baomidou.mybatisplus.core.injector.DefaultSqlInjector;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import org.apache.ibatis.session.Configuration;

import java.util.List;

/// # 多表查询 SQL 注入器
///
/// 在 MyBatis-Plus 默认注入方法基础上, 仅对 [DaxJoinMapper] 的子接口追加连表查询方法;
/// 不替换 MP 默认方法(3.5.19 起 selectOne/selectPage/selectMapsPage 已由 BaseMapper default 方法承接)。
///
public class DaxJoinSqlInjector extends DefaultSqlInjector {

    @Override
    public List<AbstractMethod> getMethodList(Configuration configuration, Class<?> mapperClass, TableInfo tableInfo) {
        List<AbstractMethod> methodList = super.getMethodList(configuration, mapperClass, tableInfo);
        if (DaxJoinMapper.class.isAssignableFrom(mapperClass)) {
            methodList.add(new SelectJoinCount());
            methodList.add(new SelectJoinOne());
            methodList.add(new SelectJoinList());
            methodList.add(new SelectJoinPage());
            methodList.add(new SelectJoinMap());
            methodList.add(new SelectJoinMaps());
            methodList.add(new SelectJoinMapsPage());
        }
        return methodList;
    }
}
