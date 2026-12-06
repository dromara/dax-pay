package cn.daxpay.open.payment.route.dao.basic;

import cn.daxpay.open.payment.route.entity.basic.PayRouteBasicConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 支付通道路由基础模式配置 Mapper
///
@Mapper
public interface PayRouteBasicConfigMapper extends DaxJoinMapper<PayRouteBasicConfig> {
}
