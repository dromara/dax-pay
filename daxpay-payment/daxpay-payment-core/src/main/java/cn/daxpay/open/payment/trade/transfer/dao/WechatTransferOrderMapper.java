package cn.daxpay.open.payment.trade.transfer.dao;

import cn.daxpay.open.payment.trade.transfer.entity.WechatTransferOrder;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 微信转账单 Mapper
///
@Mapper
public interface WechatTransferOrderMapper extends DaxJoinMapper<WechatTransferOrder> {
}
