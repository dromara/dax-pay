package cn.daxpay.open.payment.trade.transfer.dao;

import cn.daxpay.open.payment.trade.transfer.entity.AlipayTransferOrder;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 支付宝转账单 Mapper
///
@Mapper
public interface AlipayTransferOrderMapper extends DaxJoinMapper<AlipayTransferOrder> {
}
