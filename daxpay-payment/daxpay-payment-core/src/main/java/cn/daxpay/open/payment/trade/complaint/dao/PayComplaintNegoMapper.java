package cn.daxpay.open.payment.trade.complaint.dao;

import cn.daxpay.open.payment.trade.complaint.entity.PayComplaintNego;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 投诉协商记录 Mapper
///
@Mapper
public interface PayComplaintNegoMapper extends DaxJoinMapper<PayComplaintNego> {
}
