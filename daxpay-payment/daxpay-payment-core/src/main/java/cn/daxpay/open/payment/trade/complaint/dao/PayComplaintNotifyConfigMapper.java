package cn.daxpay.open.payment.trade.complaint.dao;

import cn.daxpay.open.payment.trade.complaint.entity.PayComplaintNotifyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 投诉回调配置 Mapper
///
@Mapper
public interface PayComplaintNotifyConfigMapper extends DaxJoinMapper<PayComplaintNotifyConfig> {
}
