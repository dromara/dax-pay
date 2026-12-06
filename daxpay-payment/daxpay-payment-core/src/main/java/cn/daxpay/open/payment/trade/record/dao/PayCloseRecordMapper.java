package cn.daxpay.open.payment.trade.record.dao;

import cn.daxpay.open.payment.trade.record.entity.PayCloseRecord;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 支付关闭记录 Mapper
///
@Mapper
public interface PayCloseRecordMapper extends DaxJoinMapper<PayCloseRecord> {
}
