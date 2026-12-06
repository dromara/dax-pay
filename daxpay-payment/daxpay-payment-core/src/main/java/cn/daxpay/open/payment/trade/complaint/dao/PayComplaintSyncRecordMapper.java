package cn.daxpay.open.payment.trade.complaint.dao;

import cn.daxpay.open.payment.trade.complaint.entity.PayComplaintSyncRecord;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 投诉同步明细 Mapper
///
@Mapper
public interface PayComplaintSyncRecordMapper extends DaxJoinMapper<PayComplaintSyncRecord> {
}
