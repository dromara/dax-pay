package cn.daxpay.open.payment.trade.order.dao;

import cn.daxpay.open.payment.trade.order.entity.NormalPayOrder;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 普通支付业务单 Mapper
///
@Mapper
public interface NormalPayOrderMapper extends DaxJoinMapper<NormalPayOrder> {
}
