package cn.daxpay.open.payment.trade.alloc.dao;

import cn.daxpay.open.payment.trade.alloc.entity.AllocOrder;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 分账订单 Mapper
///
@Mapper
public interface AllocOrderMapper extends DaxJoinMapper<AllocOrder> {
}
