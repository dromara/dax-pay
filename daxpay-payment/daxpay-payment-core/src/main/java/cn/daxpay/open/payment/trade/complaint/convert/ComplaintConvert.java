package cn.daxpay.open.payment.trade.complaint.convert;

import cn.daxpay.open.payment.trade.complaint.entity.PayComplaint;
import cn.daxpay.open.payment.trade.complaint.entity.PayComplaintNego;
import cn.daxpay.open.payment.trade.complaint.result.ComplaintNegoResult;
import cn.daxpay.open.payment.trade.complaint.result.ComplaintResult;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/// # 投诉单转换
///
@Mapper
public interface ComplaintConvert {

    ComplaintConvert CONVERT = Mappers.getMapper(ComplaintConvert.class);

    ComplaintResult toResult(PayComplaint entity);

    ComplaintNegoResult toNegoResult(PayComplaintNego entity);
}
