package cn.daxpay.open.payment.trade.record.dao;

import cn.daxpay.open.payment.trade.record.entity.PaySyncRecord;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 支付同步记录 Mapper
///
@Mapper
public interface PaySyncRecordMapper extends DaxJoinMapper<PaySyncRecord> {
}
