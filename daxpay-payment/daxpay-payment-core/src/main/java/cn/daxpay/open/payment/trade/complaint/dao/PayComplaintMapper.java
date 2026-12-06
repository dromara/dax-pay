package cn.daxpay.open.payment.trade.complaint.dao;

import cn.daxpay.open.payment.trade.complaint.entity.PayComplaint;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 投诉单 Mapper
///
@Mapper
public interface PayComplaintMapper extends DaxJoinMapper<PayComplaint> {
}
