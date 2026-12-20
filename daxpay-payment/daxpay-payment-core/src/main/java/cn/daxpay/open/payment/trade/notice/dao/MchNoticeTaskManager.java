package cn.daxpay.open.payment.trade.notice.dao;

import cn.daxpay.open.payment.trade.notice.entity.MchNoticeTask;
import cn.daxpay.open.payment.trade.notice.param.MchNoticeTaskQuery;
import cn.daxpay.open.payment.trade.notice.service.NoticeRetryPolicy;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import cn.daxpay.open.platform.common.mybatisplus.query.generator.QueryGenerator;
import cn.daxpay.open.platform.common.mybatisplus.util.MpUtil;
import cn.daxpay.open.platform.core.annotation.IgnoreTenant;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

/// # 商户出站通知任务管理
///
@Repository
public class MchNoticeTaskManager extends BaseManager<MchNoticeTaskMapper, MchNoticeTask> {

    /// 分页查询
    public Page<MchNoticeTask> page(PageParam pageParam, MchNoticeTaskQuery query) {
        Page<MchNoticeTask> mpPage = MpUtil.getMpPage(pageParam);
        QueryWrapper<MchNoticeTask> wrapper = QueryGenerator.generator(query);
        appendStatus(wrapper, query.getStatus());
        wrapper.lambda().orderByDesc(MchNoticeTask::getId);
        return this.page(mpPage, wrapper);
    }

    /// 与 MchNoticeTaskResult#getStatus 一致。已执行的 next_time 不算下一次重试。
    static void appendStatus(QueryWrapper<MchNoticeTask> wrapper, String status) {
        if (status == null || status.isBlank()) {
            return;
        }
        switch (status) {
            case "success" -> wrapper.eq("success", true);
            case "retry" -> wrapper.eq("success", false).isNotNull("next_time")
                    .and(w -> w.isNull("latest_time").or().apply("next_time > latest_time"));
            case "pending" -> wrapper.eq("success", false).isNull("next_time").isNull("latest_time")
                    .and(w -> w.isNull("send_count").or().eq("send_count", 0))
                    .and(w -> w.isNull("error_msg").or().ne("error_msg", MchNoticeTask.SUPERSEDED_BY_PAYMENT_SUCCESS));
            case "fail" -> wrapper.eq("success", false)
                    .and(w -> w.isNull("next_time").or().apply("next_time <= latest_time"))
                    .and(w -> w.isNotNull("latest_time").or().ne("send_count", 0)
                            .or().eq("error_msg", MchNoticeTask.SUPERSEDED_BY_PAYMENT_SUCCESS));
            default -> wrapper.apply("1 = 0");
        }
    }

    /// 按幂等键查询已存在任务
    public Optional<MchNoticeTask> findByIdempotentKey(String mchNo, String appId, String event,
                                                       String bizNo, String transport, String format, String source) {
        return lambdaQuery()
                .eq(MchNoticeTask::getMchNo, mchNo)
                .eq(MchNoticeTask::getAppId, appId)
                .eq(MchNoticeTask::getEvent, event)
                .eq(MchNoticeTask::getBizNo, bizNo)
                .eq(MchNoticeTask::getTransport, transport)
                .eq(MchNoticeTask::getFormat, format)
                .eq(MchNoticeTask::getSource, source)
                .oneOpt();
    }

    /// 根据业务单号查询通知任务(忽略租户, AI 运营端工具查询专用)
    @IgnoreTenant
    public List<MchNoticeTask> findAllByBizNoNotTenant(String bizNo) {
        return lambdaQuery()
                .eq(MchNoticeTask::getBizNo, bizNo)
                .orderByDesc(MchNoticeTask::getId)
                .list();
    }

    /// 扫描未成功且超过冷却窗的孤儿任务(投递失败兜底)
    ///
    /// 覆盖 [cn.daxpay.open.payment.trade.notice.service.NoticeTaskScheduleService#scheduleImmediateAfterCommit]
    /// 投递失败导致任务卡在 success=false、nextTime=null 的场景(全仓无其他扫描入口)。
    /// 增加 2 分钟冷却缓冲(cutoff = now - 2min):
    /// - next_time IS NULL 且 create_time <= cutoff(避免与刚创建的正常即时投递撞车)
    /// - 或 next_time <= cutoff(避免与刚到期的 MQ 延时重投撞车)
    /// 跨租户扫描(定时任务无 HTTP 上下文), 单次上限 limit 防积压爆量。
    /// 按是否还存在未执行的排期过滤已耗尽任务，避免 NoticeRetryJob 无限重投。
    /// 第 [NoticeRetryPolicy#MAX_DELAY_COUNT] 次重试排期时 delayCount 已达上限，仍须兜底。
    @IgnoreTenant
    public List<MchNoticeTask> findStaleUnsent(int limit) {
        OffsetDateTime cutoff = OffsetDateTime.now(ZoneOffset.UTC).minusMinutes(2);
        return page(new Page<MchNoticeTask>(1, limit, false), staleQuery(cutoff)).getRecords();
    }

    static QueryWrapper<MchNoticeTask> staleQuery(OffsetDateTime cutoff) {
        return new QueryWrapper<MchNoticeTask>()
                .nested(w -> {
                    appendStatus(w, "pending");
                    w.le("create_time", cutoff);
                })
                .or(w -> {
                    appendStatus(w, "retry");
                    w.le("next_time", cutoff);
                })
                .orderByAsc("create_time");
    }
}
