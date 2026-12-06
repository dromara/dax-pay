package cn.daxpay.open.payment.trade.transfer.dao;

import cn.daxpay.open.payment.trade.transfer.entity.TransferTrade;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 转账资金凭证 Mapper
///
@Mapper
public interface TransferTradeMapper extends DaxJoinMapper<TransferTrade> {
}
