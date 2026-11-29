package cn.daxpay.open.payment.trade.complaint.convert;

import cn.daxpay.open.payment.trade.complaint.entity.PayComplaintSyncTask;
import cn.daxpay.open.payment.trade.complaint.result.ComplaintSyncTaskResult;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/// # 投诉同步任务转换
///
@Mapper
public interface ComplaintSyncTaskConvert {

    ComplaintSyncTaskConvert CONVERT = Mappers.getMapper(ComplaintSyncTaskConvert.class);

    ComplaintSyncTaskResult toResult(PayComplaintSyncTask entity);
}
