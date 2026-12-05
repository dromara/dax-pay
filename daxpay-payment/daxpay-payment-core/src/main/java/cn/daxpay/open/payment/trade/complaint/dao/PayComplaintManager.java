package cn.daxpay.open.payment.trade.complaint.dao;

import cn.daxpay.open.payment.trade.complaint.entity.PayComplaint;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintStatusEnum;
import cn.daxpay.open.payment.trade.complaint.param.ComplaintQuery;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import cn.daxpay.open.platform.common.mybatisplus.query.generator.QueryGenerator;
import cn.daxpay.open.platform.common.mybatisplus.util.MpUtil;
import cn.daxpay.open.platform.core.annotation.IgnoreTenant;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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

    /// 首响超时扫描: 首响截止已过、尚未回复且未标首响超时的未完结投诉(置位由调用方执行)
    ///
    /// 定时任务无 HTTP 上下文, 跨租户扫描需忽略租户隔离
    @IgnoreTenant
    public List<PayComplaint> findFirstReplyOverdue(OffsetDateTime now) {
        return lambdaQuery()
                .lt(PayComplaint::getFirstReplyDeadline, now)
                .isNull(PayComplaint::getFirstReplyTime)
                .eq(PayComplaint::getFirstReplyOverdue, false)
                .ne(PayComplaint::getStatus, ComplaintStatusEnum.FINISHED.getCode())
                .list();
    }

    /// 首响临期: 首响截止落在 [now, until] 且尚未回复的未完结投诉
    @IgnoreTenant
    public List<PayComplaint> findNearFirstReply(OffsetDateTime now, OffsetDateTime until) {
        return lambdaQuery()
                .between(PayComplaint::getFirstReplyDeadline, now, until)
                .isNull(PayComplaint::getFirstReplyTime)
                .eq(PayComplaint::getFirstReplyOverdue, false)
                .ne(PayComplaint::getStatus, ComplaintStatusEnum.FINISHED.getCode())
                .list();
    }

    /// 完结临期: 完结截止落在 [now, until] 且未超时、未完结的投诉
    @IgnoreTenant
    public List<PayComplaint> findNearFinish(OffsetDateTime now, OffsetDateTime until) {
        return lambdaQuery()
                .between(PayComplaint::getDeadline, now, until)
                .eq(PayComplaint::getOverdue, false)
                .ne(PayComplaint::getStatus, ComplaintStatusEnum.FINISHED.getCode())
                .list();
    }

    /// 待处理投诉数(租户内)
    public long countPending() {
        return this.baseMapper.selectCount(this.pendingWrapper());
    }

    /// 待处理投诉数(跨租户, 运营端工作台)
    @IgnoreTenant
    public long countPendingNotTenant() {
        return this.baseMapper.selectCount(this.pendingWrapper());
    }

    /// 超时投诉数(首响或完结超时, 未完结; 租户内)
    public long countOverdue() {
        return this.baseMapper.selectCount(this.overdueWrapper());
    }

    /// 超时投诉数(首响或完结超时, 未完结; 跨租户)
    @IgnoreTenant
    public long countOverdueNotTenant() {
        return this.baseMapper.selectCount(this.overdueWrapper());
    }

    /// 临期投诉数(首响或完结截止进入提前量窗口; 租户内)
    public long countNear(OffsetDateTime now, OffsetDateTime until) {
        return this.baseMapper.selectCount(this.nearWrapper(now, until));
    }

    /// 临期投诉数(首响或完结截止进入提前量窗口; 跨租户)
    @IgnoreTenant
    public long countNearNotTenant(OffsetDateTime now, OffsetDateTime until) {
        return this.baseMapper.selectCount(this.nearWrapper(now, until));
    }

    /// 待处理条件: 统一状态为待处理
    private LambdaQueryWrapper<PayComplaint> pendingWrapper() {
        return new LambdaQueryWrapper<PayComplaint>()
                .eq(PayComplaint::getStatus, ComplaintStatusEnum.PENDING.getCode());
    }

    /// 超时条件: 未完结且首响/完结任一时限已超时
    private LambdaQueryWrapper<PayComplaint> overdueWrapper() {
        return new LambdaQueryWrapper<PayComplaint>()
                .ne(PayComplaint::getStatus, ComplaintStatusEnum.FINISHED.getCode())
                .and(w -> w.eq(PayComplaint::getFirstReplyOverdue, true)
                        .or()
                        .eq(PayComplaint::getOverdue, true));
    }

    /// 临期条件: 未完结且(首响未回复且截止在窗口内, 或完结未超时且截止在窗口内)
    private LambdaQueryWrapper<PayComplaint> nearWrapper(OffsetDateTime now, OffsetDateTime until) {
        return new LambdaQueryWrapper<PayComplaint>()
                .ne(PayComplaint::getStatus, ComplaintStatusEnum.FINISHED.getCode())
                .and(w -> w.and(a -> a.isNull(PayComplaint::getFirstReplyTime)
                                .between(PayComplaint::getFirstReplyDeadline, now, until))
                        .or(b -> b.eq(PayComplaint::getOverdue, false)
                                .between(PayComplaint::getDeadline, now, until)));
    }
}
