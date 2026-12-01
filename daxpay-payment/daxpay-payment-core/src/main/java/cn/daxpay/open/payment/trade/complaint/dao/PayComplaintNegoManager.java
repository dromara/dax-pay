package cn.daxpay.open.payment.trade.complaint.dao;

import cn.daxpay.open.payment.trade.complaint.entity.PayComplaintNego;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintNegoDirectionEnum;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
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

    /// 按渠道协商记录ID查询(同步幂等与图片资源刷新, channelNegoId 为空时视为不存在)
    public PayComplaintNego findByChannelNegoId(Long complaintId, String channelNegoId) {
        if (channelNegoId == null || channelNegoId.isBlank()) {
            return null;
        }
        return lambdaQuery()
                .eq(PayComplaintNego::getComplaintId, complaintId)
                .eq(PayComplaintNego::getChannelNegoId, channelNegoId)
                .last("limit 1")
                .one();
    }

    /// 查找与同步回来的商户留言对应的本地回复记录(内容相同且时间相近, 用于合并重复气泡并续用通道图片资源)
    ///
    /// 本地回复先落库(带操作人), 微信协商历史回查会把同一条回复再以 sync 记录带回;
    /// 不合并会出现两条重复气泡, 且本地记录只有上传返回的 media_id(不可下载)。
    public PayComplaintNego findLocalReplyCandidate(Long complaintId, String content, OffsetDateTime negoTime) {
        if (content == null || content.isBlank() || negoTime == null) {
            return null;
        }
        return lambdaQuery()
                .eq(PayComplaintNego::getComplaintId, complaintId)
                .eq(PayComplaintNego::getSource, "local")
                .isNull(PayComplaintNego::getChannelNegoId)
                .eq(PayComplaintNego::getDirection, ComplaintNegoDirectionEnum.MERCHANT.getCode())
                .eq(PayComplaintNego::getContent, content)
                .between(PayComplaintNego::getNegoTime, negoTime.minusMinutes(3), negoTime.plusMinutes(3))
                .orderByAsc(PayComplaintNego::getNegoTime)
                .last("limit 1")
                .one();
    }
}
