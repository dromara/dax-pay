package cn.daxpay.open.payment.trade.order.dao;

import cn.daxpay.open.payment.trade.enums.PayFundStatusEnum;

import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import cn.daxpay.open.platform.common.mybatisplus.query.generator.QueryGenerator;
import cn.daxpay.open.platform.common.mybatisplus.util.MpUtil;
import cn.daxpay.open.platform.core.annotation.IgnoreTenant;
import cn.daxpay.open.platform.core.exception.DangerSqlException;
import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.order.param.PayTradeQuery;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import cn.hutool.core.collection.CollUtil;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/// # 资金交易凭证管理器
///
@Repository
public class PayTradeManager extends BaseManager<PayTradeMapper, PayTrade> {

    /// 根据交易号查询
    public Optional<PayTrade> findByTradeNo(String tradeNo) {
        return findByField(PayTrade::getTradeNo, tradeNo);
    }

    /// 根据交易号 + 商户号查询(开放 API 单号解析用, 显式归属条件, 不依赖租户拦截器)
    public Optional<PayTrade> findByTradeNoAndMch(String tradeNo, String mchNo) {
        return lambdaQuery()
                .eq(PayTrade::getTradeNo, tradeNo)
                .eq(PayTrade::getMchNo, mchNo)
                .oneOpt();
    }

    /// 根据交易号查询（忽略租户）
    @IgnoreTenant
    public Optional<PayTrade> findByTradeNoNotTenant(String tradeNo) {
        return findByField(PayTrade::getTradeNo, tradeNo);
    }

    /// 按交易号集合批量查询(投诉单回填关联交易金额用, 租户语义同 [PayTradeManager#findByTradeNo])
    public List<PayTrade> findByTradeNos(Collection<String> tradeNos) {
        if (CollUtil.isEmpty(tradeNos)) {
            return List.of();
        }
        return lambdaQuery().in(PayTrade::getTradeNo, tradeNos).list();
    }

    /// 根据通道订单号查询（按商户号自动租户隔离）
    public Optional<PayTrade> findByOutOrderNo(String outOrderNo) {
        return lambdaQuery()
                .eq(PayTrade::getOutOrderNo, outOrderNo)
                .oneOpt();
    }

    /// 根据通道订单号 + 商户号查询(该列非唯一索引, 返回上限 2 条供调用方判重)
    public List<PayTrade> findByOutOrderNoAndMch(String outOrderNo, String mchNo) {
        return listLimit(2, q -> q
                .eq(PayTrade::getOutOrderNo, outOrderNo)
                .eq(PayTrade::getMchNo, mchNo));
    }

    /// 根据实际上送串(relationOrderNo/submitNo)反查
    public Optional<PayTrade> findByRelationOrderNo(String relationOrderNo) {
        return lambdaQuery()
                .eq(PayTrade::getRelationOrderNo, relationOrderNo)
                .oneOpt();
    }

    /// 根据容器ID查询（按商户号自动租户隔离）
    public Optional<PayTrade> findByContainerId(Long containerId) {
        return lambdaQuery()
                .eq(PayTrade::getContainerId, containerId)
                .oneOpt();
    }

    /// 根据容器ID + 交易形态查询
    public Optional<PayTrade> findByContainerId(Long containerId, String tradeType) {
        return lambdaQuery()
                .eq(PayTrade::getContainerId, containerId)
                .eq(PayTrade::getTradeType, tradeType)
                .oneOpt();
    }

    /// 按容器ID批量查询(列表异常标识用, 走 idx_pay_trade_container)
    public List<PayTrade> findByContainerIds(Collection<Long> containerIds, String tradeType) {
        if (CollUtil.isEmpty(containerIds)) {
            return List.of();
        }
        return lambdaQuery()
                .in(PayTrade::getContainerId, containerIds)
                .eq(PayTrade::getTradeType, tradeType)
                .list();
    }

    /// 按容器ID批量查询(忽略租户, 运营端跨商户列表专用)
    @IgnoreTenant
    public List<PayTrade> findByContainerIdsNotTenant(Collection<Long> containerIds, String tradeType) {
        if (CollUtil.isEmpty(containerIds)) {
            return List.of();
        }
        return lambdaQuery()
                .in(PayTrade::getContainerId, containerIds)
                .eq(PayTrade::getTradeType, tradeType)
                .list();
    }

    /// 根据容器ID + 交易形态 + 商户号查询(开放 API 单号解析用, 显式归属条件)
    public Optional<PayTrade> findByContainerIdAndMch(Long containerId, String tradeType, String mchNo) {
        return lambdaQuery()
                .eq(PayTrade::getContainerId, containerId)
                .eq(PayTrade::getTradeType, tradeType)
                .eq(PayTrade::getMchNo, mchNo)
                .oneOpt();
    }

    /// 查询网关支付已超时但仍处理中的资金交易(兜底)
    ///
    /// expiredTime 在容器(pay_gateway_order)上, SQL 见 [PayTradeMapper#findGatewayTimeoutTrades]。
    /// 跨租户扫描(定时任务无 HTTP 上下文), 单次上限 500 防积压爆量(分页插件生成方言 limit)。
    @IgnoreTenant
    public List<PayTrade> findGatewayTimeoutTrades(OffsetDateTime now) {
        Page<PayTrade> page = new Page<>(1, 500);
        page.setSearchCount(false);
        return withRetries(getBaseMapper().findGatewayTimeoutTrades(page, now).getRecords(), "gateway", now);
    }

    /// 分页查询(管理端), 默认按创建时间倒序
    public Page<PayTrade> page(PageParam pageParam, PayTradeQuery query) {
        Page<PayTrade> mpPage = MpUtil.getMpPage(pageParam);
        QueryWrapper<PayTrade> wrapper = QueryGenerator.generator(query);
        // 默认按创建时间倒序
        query.applyOrder(wrapper);
        return this.page(mpPage, wrapper);
    }

    /// 按状态 + 创建时间窗口扫描(定时同步任务用)
    ///
    /// 跨租户扫描(定时任务无 HTTP 上下文), 单次上限 500 防积压爆量。
    /// 支持 processing(常规同步)和 close(CLOSE→SUCCESS 纠正)两种状态扫描。
    /// 命中索引 idx_pay_trade_status_create_time。
    @IgnoreTenant
    public List<PayTrade> findSyncTrades(String status, OffsetDateTime start, OffsetDateTime end) {
        return listLimit(500, q -> q
                .eq(PayTrade::getStatus, status)
                .notExists("processing".equals(status), "select 1 from pay_close_retry r "
                        + "where r.trade_no=pay_trade.trade_no and r.mch_no=pay_trade.mch_no "
                        + "and r.deleted=false and r.status='paused_channel'")
                .ge(PayTrade::getCreateTime, start)
                .le(PayTrade::getCreateTime, end)
                .orderByAsc(PayTrade::getCreateTime));
    }

    /// 按状态 + close_time 窗口扫描(CLOSE→SUCCESS 纠正专用)
    ///
    /// 与 [findSyncTrades](按 create_time)的区别: 默认 30min 到期的订单超时关单时,
    /// create_time 已落在 30min 窗口下限之外会被永久漏扫; 改按 close_time 扫描可覆盖默认到期单。
    /// 跨租户扫描(定时任务无 HTTP 上下文), 单次上限 500 防积压爆量。
    @IgnoreTenant
    public List<PayTrade> findSyncTradesByCloseTime(String status, OffsetDateTime start, OffsetDateTime end) {
        return listLimit(500, q -> q
                .eq(PayTrade::getStatus, status)
                .ge(PayTrade::getCloseTime, start)
                .le(PayTrade::getCloseTime, end)
                .orderByAsc(PayTrade::getCloseTime));
    }

    /// 扫描支付成功超时仍待分账的交易(自动分账超时解冻兜底用)
    ///
    /// 条件: alloc_status=none 且 status=success 且 pay_time &lt; payTimeBefore。
    /// 命中 pay_trade 部分索引 (pay_time) WHERE deleted = false AND alloc_status = 'none';
    /// 跨租户扫描(定时任务无 HTTP 上下文), 单次上限由 limit 控制防积压爆量。
    @IgnoreTenant
    public List<PayTrade> findTimeoutAllocTrades(OffsetDateTime payTimeBefore, int limit) {
        return listLimit(limit, q -> q
                // 固定业务条件，避免通用执行计划因参数值未知而无法匹配待分账部分索引
                .apply("alloc_status = 'none' AND status = 'success'")
                .lt(PayTrade::getPayTime, payTimeBefore)
                .orderByAsc(PayTrade::getPayTime));
    }

    /// 查询普通支付已超时但仍处理中的资金交易(兜底定时任务用)
    ///
    /// 条件: tradeType=NORMAL 且 status=PROCESSING 且容器 expiredTime < now。
    /// expiredTime 在容器(pay_normal_order)上, SQL 见 [PayTradeMapper#findNormalTimeoutTrades]。
    /// 跨租户扫描(定时任务无 HTTP 上下文), 单次上限 500 防积压爆量(分页插件生成方言 limit)。
    @IgnoreTenant
    public List<PayTrade> findNormalTimeoutTrades(OffsetDateTime now) {
        Page<PayTrade> page = new Page<>(1, 500);
        page.setSearchCount(false);
        return withRetries(getBaseMapper().findNormalTimeoutTrades(page, now).getRecords(), "normal", now);
    }

    /// 首次超时与到期重试各有独立名额。重复命中由交易锁内的阶段认领拦截。
    private List<PayTrade> withRetries(List<PayTrade> fresh, String type, OffsetDateTime now) {
        var result = new ArrayList<>(fresh);
        result.addAll(getBaseMapper().dueRetries(new Page<PayTrade>(1, 100, false), type, now).getRecords());
        return result;
    }

    /// 查单只为仍在处理且未绑定通道单号的凭证补齐号码，保留并发终态和已绑定号码。
    public void bindSyncOutOrderNo(Long id, String currentOrderNo, String outOrderNo) {
        var update = lambdaUpdate().eq(PayTrade::getId, id)
                .eq(PayTrade::getStatus, PayFundStatusEnum.PROCESSING.getCode());
        if (currentOrderNo == null) {
            update.isNull(PayTrade::getOutOrderNo);
        } else {
            update.eq(PayTrade::getOutOrderNo, currentOrderNo);
        }
        update.set(PayTrade::getOutOrderNo, outOrderNo).setSql("version = version + 1").update();
    }

    /// 根据id进行更新，失败时抛出异常
    @Override
    public int updateById(PayTrade entity) {
        int i = super.updateById(entity);
        if (i < 1) {
            throw new DangerSqlException(CommonCode.DANGER_SQL, "pay.error.pay.updateTradeFailed", entity.getTradeNo());
        }
        return i;
    }

    /// CAS 式状态更新：仅当当前状态在 expectFrom 集合内时才更新，保证原子性
    ///
    /// 用途：替代回调/同步/关单路径中"先读后盲写"的 [updateById]，消除并发竞态。
    /// SQL 语义：`UPDATE pay_trade SET status=?, pay_time=?, ... WHERE id=? AND status IN (...)`。
    ///
    /// @param trade      已设置目标状态与关联字段的实体（从数据库加载后修改）
    /// @param expectFrom 合法的前置状态编码集合（由调用方根据业务路径决定子集）
    /// @return true=更新成功；false=状态已被其他线程改变，调用方应幂等退出或重试
    public boolean casUpdateStatus(PayTrade trade, Set<String> expectFrom) {
        boolean changed = lambdaUpdate()
                .eq(PayTrade::getId, trade.getId())
                .in(PayTrade::getStatus, expectFrom)
                .set(PayTrade::getStatus, trade.getStatus())
                .set(PayTrade::getPayTime, trade.getPayTime())
                .set(PayTrade::getCloseTime, trade.getCloseTime())
                .set(PayTrade::getOutOrderNo, trade.getOutOrderNo())
                .set(PayTrade::getPostedAmount, trade.getPostedAmount())
                .set(PayTrade::getRefundableBalance, trade.getRefundableBalance())
                .set(PayTrade::getRelationOrderNo, trade.getRelationOrderNo())
                .set(PayTrade::getProvider, trade.getProvider())
                .setSql("version = version + 1")
                .update();
        if (changed && expectFrom.contains("processing") && !"processing".equals(trade.getStatus())) {
            getBaseMapper().finishRetry(trade.getTradeNo(), trade.getMchNo());
        }
        return changed;
    }
}
