package cn.daxpay.open.payment.trade.complaint.dao;

import cn.daxpay.open.payment.trade.complaint.entity.PayComplaintSyncTask;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 投诉同步任务 Mapper
///
@Mapper
public interface PayComplaintSyncTaskMapper extends DaxJoinMapper<PayComplaintSyncTask> {
}
