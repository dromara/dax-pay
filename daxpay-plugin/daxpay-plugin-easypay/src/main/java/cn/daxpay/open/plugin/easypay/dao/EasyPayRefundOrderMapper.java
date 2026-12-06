package cn.daxpay.open.plugin.easypay.dao;

import cn.daxpay.open.plugin.easypay.entity.EasyPayRefundOrder;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 易支付协议退款订单 Mapper
///
@Mapper
public interface EasyPayRefundOrderMapper extends DaxJoinMapper<EasyPayRefundOrder> {
}
