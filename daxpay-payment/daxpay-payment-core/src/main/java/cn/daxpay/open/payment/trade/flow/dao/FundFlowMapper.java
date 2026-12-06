package cn.daxpay.open.payment.trade.flow.dao;

import cn.daxpay.open.payment.trade.flow.entity.FundFlow;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 资金流水 Mapper
///
@Mapper
public interface FundFlowMapper extends DaxJoinMapper<FundFlow> {
}
