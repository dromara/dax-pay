package cn.daxpay.open.payment.trade.abnormal.dao;

import cn.daxpay.open.payment.trade.abnormal.entity.AbnormalOrder;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 异常订单 Mapper
///
@Mapper
public interface AbnormalOrderMapper extends DaxJoinMapper<AbnormalOrder> {
}
