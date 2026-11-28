package cn.daxpay.open.payment.trade.alloc.auto.dao;

import cn.daxpay.open.payment.trade.alloc.auto.entity.AllocAutoTask;
import cn.daxpay.open.payment.trade.alloc.auto.enums.AllocAutoTaskStatusEnum;
import cn.daxpay.open.payment.trade.alloc.auto.param.AllocAutoTaskQuery;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import cn.daxpay.open.platform.common.mybatisplus.util.MpUtil;
import cn.daxpay.open.platform.core.annotation.IgnoreTenant;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/// # 自动分账任务管理器
///
/// 状态推进全部走条件更新(幂等): 执行侧以 pending → processing 抢占, 终态/改期只允许从 processing 出发,
/// 并发重复消费(msg 重投与定时补发同时到达)时只有一个线程能推进成功。
/// 条件更新同时显式回写 `last_modified_time`: 包裹式更新(entity 为空)不触发 MP 自动填充,
/// 不显式写会让"执行中超时回滚"永久判不出超时。
@Repository
public class AllocAutoTaskManager extends BaseManager<AllocAutoTaskMapper, AllocAutoTask> {

    /// 按交易号查询任务(忽略租户, MQ/定时任务引导读用)
    @IgnoreTenant
    public Optional<AllocAutoTask> findByTradeNoNotTenant(String tradeNo) {
        return findByField(AllocAutoTask::getTradeNo, tradeNo);
    }

    /// 按交易号查询任务(租户隔离, 有上下文场景用)
    public Optional<AllocAutoTask> findByTradeNo(String tradeNo) {
        return findByField(AllocAutoTask::getTradeNo, tradeNo);
    }

    /// 抢占执行: pending → processing(返回 false 表示已被其他线程领取或非待执行)
    public boolean casToProcessing(Long id) {
        return lambdaUpdate()
                .eq(AllocAutoTask::getId, id)
                .eq(AllocAutoTask::getStatus, AllocAutoTaskStatusEnum.PENDING.getCode())
                .set(AllocAutoTask::getStatus, AllocAutoTaskStatusEnum.PROCESSING.getCode())
                .set(AllocAutoTask::getLastModifiedTime, OffsetDateTime.now())
                .update();
    }

    /// 改期: processing → pending, 顺延计划时间并累加执行次数
    public boolean casToPending(Long id, OffsetDateTime planTime, int execCount, String reason) {
        return lambdaUpdate()
                .eq(AllocAutoTask::getId, id)
                .eq(AllocAutoTask::getStatus, AllocAutoTaskStatusEnum.PROCESSING.getCode())
                .set(AllocAutoTask::getStatus, AllocAutoTaskStatusEnum.PENDING.getCode())
                .set(AllocAutoTask::getPlanTime, planTime)
                .set(AllocAutoTask::getExecCount, execCount)
                .set(AllocAutoTask::getReason, reason)
                .set(AllocAutoTask::getLastModifiedTime, OffsetDateTime.now())
                .update();
    }

    /// 终态推进: processing → done/skipped/failed, 写完成时间与结果说明
    public boolean casToFinish(Long id, AllocAutoTaskStatusEnum status, String allocNo, String reason) {
        return lambdaUpdate()
                .eq(AllocAutoTask::getId, id)
                .eq(AllocAutoTask::getStatus, AllocAutoTaskStatusEnum.PROCESSING.getCode())
                .set(AllocAutoTask::getStatus, status.getCode())
                .set(AllocAutoTask::getAllocNo, allocNo)
                .set(AllocAutoTask::getReason, reason)
                .set(AllocAutoTask::getFinishTime, OffsetDateTime.now())
                .set(AllocAutoTask::getLastModifiedTime, OffsetDateTime.now())
                .update();
    }

    /// 执行中超时回滚: processing → pending(顺延计划时间并累加执行次数)
    ///
    /// 超过执行次数上限的处置由调用方改用 [casToFinish] 置跳过。
    public boolean rollbackToPending(Long id, OffsetDateTime planTime, int execCount, String reason) {
        return lambdaUpdate()
                .eq(AllocAutoTask::getId, id)
                .eq(AllocAutoTask::getStatus, AllocAutoTaskStatusEnum.PROCESSING.getCode())
                .set(AllocAutoTask::getStatus, AllocAutoTaskStatusEnum.PENDING.getCode())
                .set(AllocAutoTask::getPlanTime, planTime)
                .set(AllocAutoTask::getExecCount, execCount)
                .set(AllocAutoTask::getReason, reason)
                .set(AllocAutoTask::getLastModifiedTime, OffsetDateTime.now())
                .update();
    }

    /// 人工重新执行: skipped/failed → pending(计划时间取当前, 清空原因, 执行次数归零)
    ///
    /// 条件更新保证并发安全: 同一任务被同时点击重新执行时只有一次能推进成功。
    public boolean casToRetry(Long id) {
        OffsetDateTime now = OffsetDateTime.now();
        return lambdaUpdate()
                .eq(AllocAutoTask::getId, id)
                .in(AllocAutoTask::getStatus, List.of(
                        AllocAutoTaskStatusEnum.SKIPPED.getCode(),
                        AllocAutoTaskStatusEnum.FAILED.getCode()))
                .set(AllocAutoTask::getStatus, AllocAutoTaskStatusEnum.PENDING.getCode())
                .set(AllocAutoTask::getPlanTime, now)
                .set(AllocAutoTask::getReason, null)
                .set(AllocAutoTask::getExecCount, 0)
                .set(AllocAutoTask::getLastModifiedTime, now)
                .update();
    }

    /// 分页查询(交易号模糊匹配, 其余等值; ruleIds 非 null 时限定规则集合, 应用号筛选由服务层换算)
    public Page<AllocAutoTask> page(PageParam pageParam, AllocAutoTaskQuery query, List<Long> ruleIds) {
        Page<AllocAutoTask> mpPage = MpUtil.getMpPage(pageParam, AllocAutoTask.class);
        LambdaQueryWrapper<AllocAutoTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StrUtil.isNotBlank(query.getMchNo()), AllocAutoTask::getMchNo, query.getMchNo());
        String tradeNo = StrUtil.trimToNull(query.getTradeNo());
        wrapper.like(tradeNo != null, AllocAutoTask::getTradeNo, tradeNo);
        wrapper.eq(StrUtil.isNotBlank(query.getChannelMchNo()), AllocAutoTask::getChannelMchNo, query.getChannelMchNo());
        wrapper.eq(StrUtil.isNotBlank(query.getStatus()), AllocAutoTask::getStatus, query.getStatus());
        wrapper.in(ruleIds != null && !ruleIds.isEmpty(), AllocAutoTask::getRuleId, ruleIds);
        wrapper.orderByDesc(AllocAutoTask::getId);
        return this.page(mpPage, wrapper);
    }

    /// 补发扫描: 待执行且计划时间已过指定时刻的任务(跨租户, 单次上限防积压)
    @IgnoreTenant
    public List<AllocAutoTask> findResendTasks(OffsetDateTime planBefore, int limit) {
        return listLimit(limit, q -> q
                .eq(AllocAutoTask::getStatus, AllocAutoTaskStatusEnum.PENDING.getCode())
                .le(AllocAutoTask::getPlanTime, planBefore)
                .orderByAsc(AllocAutoTask::getPlanTime));
    }

    /// 回滚扫描: 执行中且最后修改时间早于阈值的任务(跨租户, 单次上限防积压)
    @IgnoreTenant
    public List<AllocAutoTask> findStaleProcessing(OffsetDateTime modifiedBefore, int limit) {
        return listLimit(limit, q -> q
                .eq(AllocAutoTask::getStatus, AllocAutoTaskStatusEnum.PROCESSING.getCode())
                .lt(AllocAutoTask::getLastModifiedTime, modifiedBefore)
                .orderByAsc(AllocAutoTask::getLastModifiedTime));
    }
}
