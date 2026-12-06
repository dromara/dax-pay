package cn.daxpay.open.payment.trade.transfer.dao;

import cn.daxpay.open.payment.trade.transfer.entity.DouyinTransferOrder;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 抖音转账单 Mapper
///
@Mapper
public interface DouyinTransferOrderMapper extends DaxJoinMapper<DouyinTransferOrder> {
}
