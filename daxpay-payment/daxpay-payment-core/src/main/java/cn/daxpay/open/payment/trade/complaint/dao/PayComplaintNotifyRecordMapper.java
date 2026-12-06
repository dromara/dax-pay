package cn.daxpay.open.payment.trade.complaint.dao;

import cn.daxpay.open.payment.trade.complaint.entity.PayComplaintNotifyRecord;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 投诉回调记录 Mapper
///
@Mapper
public interface PayComplaintNotifyRecordMapper extends DaxJoinMapper<PayComplaintNotifyRecord> {
}
