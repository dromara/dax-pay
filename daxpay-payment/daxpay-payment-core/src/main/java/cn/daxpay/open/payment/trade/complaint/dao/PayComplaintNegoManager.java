package cn.daxpay.open.payment.trade.complaint.dao;

import cn.daxpay.open.payment.trade.complaint.entity.PayComplaintNego;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import org.springframework.stereotype.Repository;

import java.util.List;

/// # 投诉协商记录管理器
///
@Repository
public class PayComplaintNegoManager extends BaseManager<PayComplaintNegoMapper, PayComplaintNego> {

    /// 按投诉单查询时间线(按协商时间升序)
    public List<PayComplaintNego> findByComplaintId(Long complaintId) {
        return lambdaQuery()
                .eq(PayComplaintNego::getComplaintId, complaintId)
                .orderByAsc(PayComplaintNego::getNegoTime)
                .list();
    }

    /// 判断渠道协商记录是否已存在(同步幂等, channelNegoId 为空时视为不存在)
    public boolean existsByChannelNegoId(Long complaintId, String channelNegoId) {
        if (channelNegoId == null || channelNegoId.isBlank()) {
            return false;
        }
        return lambdaQuery()
                .eq(PayComplaintNego::getComplaintId, complaintId)
                .eq(PayComplaintNego::getChannelNegoId, channelNegoId)
                .exists();
    }
}
