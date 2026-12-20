package cn.daxpay.open.payment.trade.alloc.dao;

import cn.daxpay.open.payment.trade.alloc.entity.AllocOrder;
import cn.daxpay.open.payment.trade.alloc.enums.AllocOrderStatusEnum;
import cn.daxpay.open.payment.trade.alloc.enums.AllocOrderTypeEnum;
import cn.daxpay.open.payment.trade.alloc.param.AllocOrderQuery;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import cn.daxpay.open.platform.common.mybatisplus.handler.type.JsonbStringTypeHandler;
import cn.daxpay.open.platform.common.mybatisplus.query.generator.QueryGenerator;
import cn.daxpay.open.platform.common.mybatisplus.util.MpUtil;
import cn.daxpay.open.platform.core.annotation.IgnoreTenant;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/// # 分账订单管理器
///
@Repository
public class AllocOrderManager extends BaseManager<AllocOrderMapper, AllocOrder> {

    /// 根据平台分账单号查询
    public Optional<AllocOrder> findByAllocNo(String allocNo) {
        return findByField(AllocOrder::getAllocNo, allocNo);
    }

    /// 根据商户分账单号查询(按商户号自动租户隔离, 幂等主路径)
    public Optional<AllocOrder> findByBizAllocNo(String bizAllocNo, String mchNo) {
        return lambdaQuery()
                .eq(AllocOrder::getBizAllocNo, bizAllocNo)
                .eq(AllocOrder::getMchNo, mchNo)
                .oneOpt();
    }

    /// 按原支付交易号与商户分账单号基础前缀查询历史自动分账/完结单(含 -R{n} 重试单)
    ///
    /// 用于自动分账与自动完结的失败重试判定: 仅存在非 fail 单据时幂等跳过, 历史仅 fail 允许新单号重试。
    public List<AllocOrder> findAllByTradeNoAndBizPrefix(String tradeNo, String mchNo, String baseBizAllocNo) {
        return lambdaQuery()
                .eq(AllocOrder::getTradeNo, tradeNo)
                .eq(AllocOrder::getMchNo, mchNo)
                .and(w -> w.eq(AllocOrder::getBizAllocNo, baseBizAllocNo)
                        .or().likeRight(AllocOrder::getBizAllocNo, baseBizAllocNo + "-R"))
                .orderByAsc(AllocOrder::getCreateTime)
                .list();
    }

    /// 根据平台分账单号查询(忽略租户, 定时任务引导读用)
    @IgnoreTenant
    public Optional<AllocOrder> findByAllocNoNotTenant(String allocNo) {
        return findByField(AllocOrder::getAllocNo, allocNo);
    }

    /// 根据通道分账单号查询(回调容错: 部分通道仅回传其内部分账号)
    public Optional<AllocOrder> findByOutAllocNo(String outAllocNo, String mchNo, String channelMchNo, String channel) {
        return lambdaQuery()
                .eq(AllocOrder::getOutAllocNo, outAllocNo)
                .eq(AllocOrder::getMchNo, mchNo)
                .eq(AllocOrder::getChannelMchNo, channelMchNo)
                .eq(AllocOrder::getChannel, channel)
                .oneOpt();
    }

    /// 根据原支付交易号查询分账单(校验是否已分账)
    public Optional<AllocOrder> findByTradeNo(String tradeNo) {
        return findByField(AllocOrder::getTradeNo, tradeNo);
    }

    /// 统计原支付交易号下处理中(在途)的分账单总金额(多次分账额度校验用, 不含完结单)
    ///
    /// 在途单包含处理中的 alloc 单(amount 为该单申请全额);
    /// 与 pay_trade.allocated_amount(已成功累计)相加即为"已占用额度"。
    public long sumProcessingAmountByTradeNo(String tradeNo) {
        return lambdaQuery()
                .eq(AllocOrder::getTradeNo, tradeNo)
                .eq(AllocOrder::getStatus, AllocOrderStatusEnum.PROCESSING.getCode())
                .eq(AllocOrder::getAllocType, AllocOrderTypeEnum.ALLOC.getCode())
                .list()
                .stream()
                .mapToLong(o -> o.getAmount() != null ? o.getAmount() : 0L)
                .sum();
    }

    /// 原支付交易号下是否还存在处理中的分账单/完结单(排除指定单据, 失败回退状态判定用)
    public boolean existsProcessingByTradeNoExcept(String tradeNo, Long exceptOrderId) {
        return lambdaQuery()
                .eq(AllocOrder::getTradeNo, tradeNo)
                .eq(AllocOrder::getStatus, AllocOrderStatusEnum.PROCESSING.getCode())
                .ne(exceptOrderId != null, AllocOrder::getId, exceptOrderId)
                .exists();
    }

    /// 按状态 + 创建时间窗口扫描(定时同步任务用)
    ///
    /// 跨租户扫描(定时任务无 HTTP 上下文), 单次上限 500 防积压爆量。
    /// 命中索引 idx_pay_alloc_order_status_time。
    @IgnoreTenant
    public List<AllocOrder> findSyncAllocs(String status, OffsetDateTime start, OffsetDateTime end) {
        return listLimit(500, q -> q
                .eq(AllocOrder::getStatus, status)
                .ge(AllocOrder::getCreateTime, start)
                .le(AllocOrder::getCreateTime, end)
                .orderByAsc(AllocOrder::getCreateTime));
    }

    /// 分页查询(管理端), 默认按创建时间倒序
    public Page<AllocOrder> page(PageParam pageParam, AllocOrderQuery query) {
        Page<AllocOrder> mpPage = MpUtil.getMpPage(pageParam);
        QueryWrapper<AllocOrder> wrapper = QueryGenerator.generator(query);
        // 默认按创建时间倒序
        query.applyOrder(wrapper);
        return this.page(mpPage, wrapper);
    }

    /// CAS 式状态更新：仅当当前状态在 expectFrom 集合内时才更新，保证原子性
    ///
    /// SQL 语义：`UPDATE pay_alloc_order SET status=?, ... WHERE id=? AND status IN (...)`。
    ///
    /// @param allocOrder 已设置目标状态与关联字段的实体（从数据库加载后修改）
    /// @param expectFrom 合法的前置状态编码集合
    /// @return true=更新成功；false=状态已被其他线程改变，调用方应幂等退出
    public boolean casUpdateStatus(AllocOrder allocOrder, Set<String> expectFrom) {
        String outAllocNo = allocOrder.getOutAllocNo();
        boolean hasOutAllocNo = StrUtil.isNotBlank(outAllocNo);
        return lambdaUpdate()
                .eq(AllocOrder::getId, allocOrder.getId())
                .in(AllocOrder::getStatus, expectFrom)
                .set(AllocOrder::getStatus, allocOrder.getStatus())
                .set(AllocOrder::getFinishTime, allocOrder.getFinishTime())
                .and(hasOutAllocNo, w -> w.isNull(AllocOrder::getOutAllocNo)
                        .or().eq(AllocOrder::getOutAllocNo, "").or().eq(AllocOrder::getOutAllocNo, outAllocNo))
                .set(hasOutAllocNo, AllocOrder::getOutAllocNo, outAllocNo)
                .set(AllocOrder::getErrorCode, allocOrder.getErrorCode())
                .set(AllocOrder::getErrorMsg, allocOrder.getErrorMsg())
                .set(AllocOrder::getErrorKey, allocOrder.getErrorKey())
                // jsonb 列须显式指定类型处理器, 否则 varchar 参数会被 PG 拒绝
                .set(AllocOrder::getErrorArgs, allocOrder.getErrorArgs(),
                        "typeHandler=" + JsonbStringTypeHandler.class.getName())
                .setSql("version = version + 1")
                .update();
    }

    /// 处理中窄字段条件更新: 仅当状态仍为 processing 时回写通道分账号, 不触碰其他字段
    public boolean casUpdateOutAllocNo(Long id, String outAllocNo) {
        return lambdaUpdate()
                .eq(AllocOrder::getId, id)
                .eq(AllocOrder::getStatus, AllocOrderStatusEnum.PROCESSING.getCode())
                .and(w -> w.isNull(AllocOrder::getOutAllocNo)
                        .or().eq(AllocOrder::getOutAllocNo, "").or().eq(AllocOrder::getOutAllocNo, outAllocNo))
                .set(AllocOrder::getOutAllocNo, outAllocNo)
                .setSql("version = version + 1")
                .update();
    }
}
