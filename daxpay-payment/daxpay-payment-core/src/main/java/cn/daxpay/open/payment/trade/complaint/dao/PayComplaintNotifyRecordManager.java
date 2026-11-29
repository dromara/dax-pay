package cn.daxpay.open.payment.trade.complaint.dao;

import cn.daxpay.open.payment.trade.complaint.entity.PayComplaintNotifyRecord;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import cn.daxpay.open.platform.common.mybatisplus.util.MpUtil;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Repository;

import java.util.List;

/// # 投诉回调记录管理器
///
@Repository
public class PayComplaintNotifyRecordManager extends BaseManager<PayComplaintNotifyRecordMapper,
        PayComplaintNotifyRecord> {

    /// 分页查询(运营端台账), 默认按主键倒序(雪花顺序即接收顺序)
    ///
    /// 查询条件按非空才拼接, 避免空参数生成 `= null` 查不到数据。
    public Page<PayComplaintNotifyRecord> page(PageParam pageParam, String channel, String channelComplaintId) {
        Page<PayComplaintNotifyRecord> mpPage = MpUtil.getMpPage(pageParam);
        return this.lambdaQuery()
                .eq(StrUtil.isNotBlank(channel), PayComplaintNotifyRecord::getChannel, channel)
                .eq(StrUtil.isNotBlank(channelComplaintId),
                        PayComplaintNotifyRecord::getChannelComplaintId, channelComplaintId)
                .orderByDesc(PayComplaintNotifyRecord::getId)
                .page(mpPage);
    }

    /// 按投诉单反查回调记录(投诉详情展示, 最近 N 条)
    ///
    /// platform 一并参与过滤以命中 (channel, platform, channel_complaint_id) 组合索引。
    public List<PayComplaintNotifyRecord> findByComplaint(String channel, String platform,
                                                          String channelComplaintId, int limit) {
        return this.lambdaQuery()
                .eq(PayComplaintNotifyRecord::getChannel, channel)
                .eq(PayComplaintNotifyRecord::getPlatform, platform)
                .eq(PayComplaintNotifyRecord::getChannelComplaintId, channelComplaintId)
                .orderByDesc(PayComplaintNotifyRecord::getId)
                .last("LIMIT " + limit)
                .list();
    }
}
