package cn.daxpay.open.payment.trade.order.dao;

import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 退款订单 Mapper
///
@Mapper
public interface RefundOrderMapper extends DaxJoinMapper<RefundOrder> {
}
