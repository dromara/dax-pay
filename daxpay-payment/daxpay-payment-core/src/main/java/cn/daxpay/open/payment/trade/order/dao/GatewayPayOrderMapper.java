package cn.daxpay.open.payment.trade.order.dao;

import cn.daxpay.open.payment.trade.order.entity.GatewayPayOrder;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 网关支付业务单 Mapper
@Mapper
public interface GatewayPayOrderMapper extends DaxJoinMapper<GatewayPayOrder> {
}
