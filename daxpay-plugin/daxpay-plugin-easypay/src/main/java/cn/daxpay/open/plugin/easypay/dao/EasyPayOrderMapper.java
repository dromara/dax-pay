package cn.daxpay.open.plugin.easypay.dao;

import cn.daxpay.open.plugin.easypay.entity.EasyPayOrder;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 易支付协议订单 Mapper
///
@Mapper
public interface EasyPayOrderMapper extends DaxJoinMapper<EasyPayOrder> {
}
