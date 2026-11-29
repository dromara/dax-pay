package cn.daxpay.open.payment.trade.complaint.convert;

import cn.daxpay.open.payment.trade.complaint.entity.PayComplaintSyncRecord;
import cn.daxpay.open.payment.trade.complaint.result.ComplaintSyncRecordResult;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/// # 投诉同步明细转换
///
@Mapper
public interface ComplaintSyncRecordConvert {

    ComplaintSyncRecordConvert CONVERT = Mappers.getMapper(ComplaintSyncRecordConvert.class);

    ComplaintSyncRecordResult toResult(PayComplaintSyncRecord entity);
}
