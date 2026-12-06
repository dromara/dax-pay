package cn.daxpay.open.payment.trade.alloc.group.dao;

import cn.daxpay.open.payment.trade.alloc.group.entity.AllocGroup;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 分账组 Mapper
///
@Mapper
public interface AllocGroupMapper extends DaxJoinMapper<AllocGroup> {
}
