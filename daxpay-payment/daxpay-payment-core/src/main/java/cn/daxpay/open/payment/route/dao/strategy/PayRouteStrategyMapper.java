package cn.daxpay.open.payment.route.dao.strategy;

import cn.daxpay.open.payment.route.entity.strategy.PayRouteStrategy;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 支付通道路由策略 Mapper
///
@Mapper
public interface PayRouteStrategyMapper extends DaxJoinMapper<PayRouteStrategy> {
}
