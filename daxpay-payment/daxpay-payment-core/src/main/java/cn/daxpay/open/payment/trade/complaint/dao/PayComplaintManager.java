package cn.daxpay.open.payment.trade.complaint.dao;

import cn.daxpay.open.payment.trade.complaint.entity.PayComplaint;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintStatusEnum;
import cn.daxpay.open.payment.trade.complaint.param.ComplaintQuery;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import cn.daxpay.open.platform.common.mybatisplus.query.generator.QueryGenerator;
import cn.daxpay.open.platform.common.mybatisplus.util.MpUtil;
import cn.daxpay.open.platform.core.annotation.IgnoreTenant;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/// # 投诉单管理器
///
@Repository
public class PayComplaintManager extends BaseManager<PayComplaintMapper, PayComplaint> {

    /// 按通道+投诉平台+渠道投诉ID查询(同步幂等)
    public Optional<PayComplaint> findByChannelAndPlatformAndChannelComplaintId(String channel, String platform,
                                                                               String channelComplaintId) {
        return lambdaQuery()
                .eq(PayComplaint::getChannel, channel)
                .eq(PayComplaint::getPlatform, platform)
                .eq(PayComplaint::getChannelComplaintId, channelComplaintId)
                .oneOpt();
    }

    /// 按本地支付交易号查询(订单详情关联投诉入口)
    public List<PayComplaint> findByTradeNo(String tradeNo) {
        return lambdaQuery()
                .eq(PayComplaint::getTradeNo, tradeNo)
                .list();
    }

    /// 分页查询(管理端), 默认按主键倒序(雪花顺序即创建顺序)
    public Page<PayComplaint> page(PageParam pageParam, ComplaintQuery query) {
        Page<PayComplaint> mpPage = MpUtil.getMpPage(pageParam);
        QueryWrapper<PayComplaint> wrapper = QueryGenerator.generator(query);
        // 默认按创建顺序倒序
        wrapper.lambda().orderByDesc(PayComplaint::getId);
        return this.page(mpPage, wrapper);
    }

    /// 未完结投诉(单笔刷新候选): 待处理/处理中, 按最近同步时间升序轮转(最久未刷新优先), 限制单轮条数
    ///
    /// 按 id 升序会让长期未完结的老单永久占用单轮名额, 超过上限后新单永远轮不到刷新;
    /// 改为按 [PayComplaint#getSyncTime] 升序, 刷新后该单的 sync_time 更新到队尾, 保证轮转公平。
    /// 定时任务无 HTTP 上下文, 跨租户扫描需忽略租户隔离。
    @IgnoreTenant
    public List<PayComplaint> findUnfinished(int limit) {
        return lambdaQuery()
                .ne(PayComplaint::getStatus, ComplaintStatusEnum.FINISHED.getCode())
                .orderByAsc(PayComplaint::getSyncTime)
                .last("NULLS FIRST LIMIT " + limit)
                .list();
    }

    /// 超时扫描: 处理时限已过且未完结未标超时的投诉置 overdue(逐条返回供告警日志)
    ///
    /// 定时任务无 HTTP 上下文, 跨租户扫描与置标需忽略租户隔离
    @IgnoreTenant
    public List<PayComplaint> scanAndMarkOverdue(OffsetDateTime now) {
        List<PayComplaint> hits = lambdaQuery()
                .lt(PayComplaint::getDeadline, now)
                .eq(PayComplaint::getOverdue, false)
                .ne(PayComplaint::getStatus, ComplaintStatusEnum.FINISHED.getCode())
                .list();
        for (PayComplaint complaint : hits) {
            complaint.setOverdue(true);
            updateById(complaint);
        }
        return hits;
    }
}
