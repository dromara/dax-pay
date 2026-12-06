package cn.daxpay.open.payment.trade.alloc.dao;

import cn.daxpay.open.payment.trade.alloc.entity.AllocDetail;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 分账明细 Mapper
///
@Mapper
public interface AllocDetailMapper extends DaxJoinMapper<AllocDetail> {
}
