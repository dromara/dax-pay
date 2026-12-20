package cn.daxpay.open.payment.trade.alloc.runtime.service;

import cn.daxpay.open.payment.merchant.service.channel.UnsettledBusinessGuard;

import cn.daxpay.open.payment.trade.alloc.bo.AllocResultBo;
import cn.daxpay.open.payment.trade.alloc.convert.AllocOrderConvert;
import cn.daxpay.open.payment.trade.alloc.dao.AllocDetailManager;
import cn.daxpay.open.payment.trade.alloc.dao.AllocOrderManager;
import cn.daxpay.open.payment.trade.alloc.entity.AllocDetail;
import cn.daxpay.open.payment.trade.alloc.entity.AllocOrder;
import cn.daxpay.open.payment.trade.alloc.enums.AllocDetailResultEnum;
import cn.daxpay.open.payment.trade.alloc.enums.AllocFinishModeEnum;
import cn.daxpay.open.payment.trade.alloc.enums.AllocOrderStatusEnum;
import cn.daxpay.open.payment.trade.alloc.enums.AllocOrderTypeEnum;
import cn.daxpay.open.payment.trade.alloc.enums.TradeAllocStatusEnum;
import cn.daxpay.open.payment.trade.notice.service.TradeNoticeBridge;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.strategy.alloc.AllocStrategyContext;
import cn.daxpay.open.platform.common.i18n.util.BizErrorMessageUtil;
import cn.daxpay.open.platform.core.code.DaxPayErrorCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.ChannelResultUnknownException;
import cn.daxpay.open.platform.core.enums.pay.notice.NoticeEventEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/// # 分账辅助服务
///
/// 分账单(主表) + 明细表的读写唯一事实源。
/// 所有状态变更方法都要求调用方持分布式锁([TradeLockKeys#allocTrade]),
/// 与同步/回调路径互斥, 保证并发安全。
///
/// 与转账不同: 分账无"容器+凭证"双层, 主表直接携带通道凭证快照,
/// 明细表通过 allocNo 关联, 状态变更只 CAS 主表 + 更新明细。
@Slf4j
@Service
@RequiredArgsConstructor
public class AllocAssistService {
    private final UnsettledBusinessGuard unsettledBusinessGuard;

    private final AllocOrderManager allocOrderManager;
    private final AllocDetailManager allocDetailManager;
    private final PayTradeManager payTradeManager;
    private final TradeNoticeBridge tradeNoticeBridge;

    /// 根据商户分账单号查找已有分账单(幂等查重主路径)
    public Optional<AllocOrder> findByBizAllocNo(String bizAllocNo, String mchNo) {
        return allocOrderManager.findByBizAllocNo(bizAllocNo, mchNo);
    }

    /// 按原支付交易号与商户分账单号基础前缀查询历史自动分账/完结单(含 -R{n} 重试单)
    public List<AllocOrder> findAllByTradeNoAndBizPrefix(String tradeNo, String mchNo, String baseBizAllocNo) {
        return allocOrderManager.findAllByTradeNoAndBizPrefix(tradeNo, mchNo, baseBizAllocNo);
    }

    /// 装配策略上下文(主单 + 明细)
    public Optional<AllocStrategyContext> loadContext(AllocOrder allocOrder) {
        if (Objects.isNull(allocOrder)) {
            return Optional.empty();
        }
        List<AllocDetail> details = allocDetailManager.findAllByAllocNo(allocOrder.getAllocNo());
        AllocStrategyContext context = new AllocStrategyContext()
                .setAllocOrder(allocOrder)
                .setDetails(details)
                .setChannel(allocOrder.getChannel())
                .setMchNo(allocOrder.getMchNo())
                .setChannelMchNo(allocOrder.getChannelMchNo())
                .setChannelAppId(allocOrder.getChannelAppId())
                .setSpAppId(allocOrder.getSpAppId())
                .setSubAppId(allocOrder.getSubAppId())
                .setOutOrderNo(allocOrder.getOutOrderNo())
                .setNotifyUrl(allocOrder.getNotifyUrl());
        return Optional.of(context);
    }

    /// 建单(主表 + 明细, status=processing, 明细 result=pending)
    ///
    /// 调用方须持发起锁, 此方法独立事务。
    @Transactional(rollbackFor = Exception.class)
    public AllocOrder createOrder(AllocOrder allocOrder, List<AllocDetail> details) {
        unsettledBusinessGuard.lockForCreation(allocOrder.getMchNo(), allocOrder.getAppId(), allocOrder.getChannelMchNo());
        allocOrderManager.save(allocOrder);
        for (AllocDetail detail : details) {
            detail.setAllocNo(allocOrder.getAllocNo());
            // 明细表继承 MpBaseEntity, 不参与 mch 行级隔离, 无需 setMchNo
            allocDetailManager.save(detail);
        }
        // 标记原支付交易分账中
        markTradeAllocStatus(allocOrder.getTradeNo(), TradeAllocStatusEnum.PROCESSING.getCode(), 0);
        return allocOrder;
    }

    /// 分账成功(全部明细成功): CAS 主表 processing → success, 更新明细, 累计已分金额, 注册通知
    ///
    /// 原支付分账状态按单据类型决策: 完结单 / 分账即完结(auto) → finished;
    /// 多次分账(manual) → allocated(已分账未完结, 可继续分账或完结)。
    /// @return true=本次流转成功; false=CAS 竞争失败/终态幂等
    @Transactional(rollbackFor = Exception.class)
    public boolean success(AllocOrder allocOrder, List<AllocResultBo.DetailResult> detailResults) {
        if (!Objects.equals(allocOrder.getStatus(), AllocOrderStatusEnum.PROCESSING.getCode())) {
            log.warn("分账成功忽略: allocNo={} 状态为 {} 非 processing", allocOrder.getAllocNo(), allocOrder.getStatus());
            return false;
        }
        List<AllocDetail> details = matchDetails(allocOrder, detailResults, AllocOrderStatusEnum.SUCCESS);
        // CAS 主表
        allocOrder.setStatus(AllocOrderStatusEnum.SUCCESS.getCode());
        allocOrder.setFinishTime(OffsetDateTime.now());
        boolean updated = allocOrderManager.casUpdateStatus(allocOrder, Set.of(AllocOrderStatusEnum.PROCESSING.getCode()));
        if (!updated) {
            log.warn("分账成功CAS竞争失败: allocNo={}", allocOrder.getAllocNo());
            return false;
        }
        // 更新明细并累计成功金额(多次分账额度账本)
        long successAmount = applyDetailResults(details);
        // 标记原支付交易分账状态(累计已分金额)
        String tradeStatus = resolveSuccessTradeStatus(allocOrder);
        markTradeAllocStatus(allocOrder.getTradeNo(), tradeStatus, successAmount);
        // 注册商户通知
        tradeNoticeBridge.dispatchAlloc(allocOrder, NoticeEventEnum.ALLOC_SUCCESS);
        return true;
    }

    /// 分账部分成功: CAS 主表 processing → partial, 更新明细, 累计成功部分, 注册通知
    ///
    /// 单次分账终态, 不可再追加(本单维度); 多次模式下订单仍可发起新分账单。
    @Transactional(rollbackFor = Exception.class)
    public boolean partial(AllocOrder allocOrder, List<AllocResultBo.DetailResult> detailResults) {
        if (!Objects.equals(allocOrder.getStatus(), AllocOrderStatusEnum.PROCESSING.getCode())) {
            log.warn("分账部分成功忽略: allocNo={} 状态为 {} 非 processing", allocOrder.getAllocNo(), allocOrder.getStatus());
            return false;
        }
        List<AllocDetail> details = matchDetails(allocOrder, detailResults, AllocOrderStatusEnum.PARTIAL);
        allocOrder.setStatus(AllocOrderStatusEnum.PARTIAL.getCode());
        allocOrder.setFinishTime(OffsetDateTime.now());
        boolean updated = allocOrderManager.casUpdateStatus(allocOrder, Set.of(AllocOrderStatusEnum.PROCESSING.getCode()));
        if (!updated) {
            log.warn("分账部分成功CAS竞争失败: allocNo={}", allocOrder.getAllocNo());
            return false;
        }
        long successAmount = applyDetailResults(details);
        // 部分成功按完结模式决策(auto 已随单解冻=终态, manual 仍可继续分账)
        markTradeAllocStatus(allocOrder.getTradeNo(), resolveSuccessTradeStatus(allocOrder), successAmount);
        tradeNoticeBridge.dispatchAlloc(allocOrder, NoticeEventEnum.ALLOC_SUCCESS);
        return true;
    }

    /// 分账失败(全部明细失败): CAS 主表 processing → fail, 更新明细, 注册通知
    ///
    /// 多次分账语义下失败回退不再简单置 none: 若该订单已存在成功分账(allocatedAmount>0)回退 allocated,
    /// 仍有其他在途单保持 processing, 全部归零才回退 none。
    ///
    /// 仅传原始文案(如通道返回的明细失败原因), 无结构化 key/args。
    @Transactional(rollbackFor = Exception.class)
    public boolean fail(AllocOrder allocOrder, List<AllocResultBo.DetailResult> detailResults, String errorMsg) {
        return this.fail(allocOrder, detailResults, new BizErrorMessageUtil.BizErrorDetail(errorMsg, null, null));
    }

    /// 分账失败(全部明细失败, 结构化错误明细)
    ///
    /// error_msg 落固定中文文案, error_key/error_args 供查询时按请求语言重译。
    @Transactional(rollbackFor = Exception.class)
    public boolean fail(AllocOrder allocOrder, List<AllocResultBo.DetailResult> detailResults,
                        BizErrorMessageUtil.BizErrorDetail detail) {
        if (!Objects.equals(allocOrder.getStatus(), AllocOrderStatusEnum.PROCESSING.getCode())) {
            log.warn("分账失败忽略: allocNo={} 状态为 {} 非 processing", allocOrder.getAllocNo(), allocOrder.getStatus());
            return false;
        }
        // 通道明确拒绝整笔请求时没有明细，保留原有的整单失败路径。
        List<AllocDetail> details = detailResults == null ? List.of()
                : matchDetails(allocOrder, detailResults, AllocOrderStatusEnum.FAIL);
        allocOrder.setStatus(AllocOrderStatusEnum.FAIL.getCode());
        allocOrder.setFinishTime(OffsetDateTime.now());
        allocOrder.setErrorMsg(Objects.isNull(detail) ? null : detail.message());
        allocOrder.setErrorKey(Objects.isNull(detail) ? null : detail.errorKey());
        allocOrder.setErrorArgs(Objects.isNull(detail) ? null : detail.errorArgsJson());
        boolean updated = allocOrderManager.casUpdateStatus(allocOrder, Set.of(AllocOrderStatusEnum.PROCESSING.getCode()));
        if (!updated) {
            log.warn("分账失败CAS竞争失败: allocNo={}", allocOrder.getAllocNo());
            return false;
        }
        applyDetailResults(details);
        // 失败回退: 按是否仍有在途单/已分累计决策回退状态(允许重新发起)
        markTradeAllocStatus(allocOrder.getTradeNo(), resolveRollbackStatus(allocOrder), 0);
        tradeNoticeBridge.dispatchAlloc(allocOrder, NoticeEventEnum.ALLOC_FAIL);
        return true;
    }

    /// 处理中回写: 窄字段条件更新通道分账号(仅 status=processing 时生效, 不触碰其他字段)
    ///
    /// 用于发起返回处理中时回写通道分账号(outAllocNo), 供后续同步/回调反查;
    /// 避免整对象 updateById 覆写并发回调已推进的终态字段。
    @Transactional(rollbackFor = Exception.class)
    public void processing(AllocOrder allocOrder, String outAllocNo) {
        allocOrder.setOutAllocNo(outAllocNo);
        allocOrderManager.casUpdateOutAllocNo(allocOrder.getId(), outAllocNo);
    }

    /// 全量核对通道与本地接收方后才能进入终态。缺项、重复、未知账号均保留处理中，等待同步。
    private List<AllocDetail> matchDetails(AllocOrder order, List<AllocResultBo.DetailResult> results,
                                           AllocOrderStatusEnum expected) {
        if (AllocOrderTypeEnum.FINISH.getCode().equals(order.getAllocType())) {
            return List.of();
        }
        List<AllocDetail> details = allocDetailManager.findAllByAllocNo(order.getAllocNo());
        if (results == null || details.isEmpty() || results.size() != details.size()) {
            throw invalidDetails(order);
        }
        var byAccount = new HashMap<String, AllocResultBo.DetailResult>();
        int successes = 0;
        for (var result : results) {
            if (result == null || result.getReceiverAccount() == null || result.getReceiverAccount().isBlank()
                    || byAccount.putIfAbsent(result.getReceiverAccount(), result) != null) {
                throw invalidDetails(order);
            }
            if (AllocDetailResultEnum.SUCCESS.getCode().equals(result.getResult())) {
                successes++;
            } else if (!AllocDetailResultEnum.FAIL.getCode().equals(result.getResult())) {
                throw invalidDetails(order);
            }
        }
        if ((expected == AllocOrderStatusEnum.SUCCESS && successes != details.size())
                || (expected == AllocOrderStatusEnum.FAIL && successes != 0)
                || (expected == AllocOrderStatusEnum.PARTIAL && (successes == 0 || successes == details.size()))) {
            throw invalidDetails(order);
        }
        // 按接收方账号匹配明细。取出后移除，同一账号不能命中两次。
        for (AllocDetail detail : details) {
            var result = byAccount.remove(detail.getReceiverAccount());
            if (result == null || detail.getAmount() == null || detail.getAmount() <= 0
                    || (result.getAmount() != null && !result.getAmount().equals(detail.getAmount()))) {
                throw invalidDetails(order);
            }
            detail.setResult(result.getResult());
            detail.setOutDetailId(result.getOutDetailId());
            detail.setErrorCode(result.getErrorCode());
            detail.setErrorMsg(result.getErrorMsg());
            detail.setFinishTime(result.getFinishTime());
        }
        return details;
    }

    private ChannelResultUnknownException invalidDetails(AllocOrder order) {
        log.warn("分账明细与本地订单不匹配, 等待同步核实: allocNo={}", order.getAllocNo());
        // 通道结果未知，不能视为分账被拒绝。
        return new ChannelResultUnknownException("pay.error.channelResultUnknown");
    }

    /// 按通道结果更新明细(逐条 CAS, 仅 pending 来源)
    ///
    /// @return 本次推进为成功的明细金额合计(多次分账额度账本累计依据)
    private long applyDetailResults(List<AllocDetail> details) {
        long successAmount = 0L;
        for (AllocDetail detail : details) {
            // CAS 明细: 仅 pending 来源可更新
            if (!allocDetailManager.casUpdateResult(detail, Set.of(AllocDetailResultEnum.PENDING.getCode()))) {
                // 任一明细并发变化，回滚主单及其他明细。
                throw new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR, "pay.error.alloc.allocProcessing");
            }
            // 成功金额按通道返回结果统计(以库中明细金额为准, 通道结果可能无金额字段)
            if (AllocDetailResultEnum.SUCCESS.getCode().equals(detail.getResult())) {
                successAmount = Math.addExact(successAmount, detail.getAmount());
            }
        }
        return successAmount;
    }

    /// 成功/部分成功后原支付分账状态决策
    ///
    /// 完结单 → finished(解冻即终态); 分账即完结(auto) → finished; 多次分账(manual) → allocated。
    private String resolveSuccessTradeStatus(AllocOrder allocOrder) {
        if (Objects.equals(allocOrder.getAllocType(), AllocOrderTypeEnum.FINISH.getCode())) {
            return TradeAllocStatusEnum.FINISHED.getCode();
        }
        if (Objects.equals(allocOrder.getFinishMode(), AllocFinishModeEnum.MANUAL.getCode())) {
            return TradeAllocStatusEnum.ALLOCATED.getCode();
        }
        return TradeAllocStatusEnum.FINISHED.getCode();
    }

    /// 失败后原支付分账回退状态决策
    ///
    /// 仍有其他在途单 → processing(不可发起); 已有成功分账累计 → allocated; 否则 → none(允许重新发起)。
    private String resolveRollbackStatus(AllocOrder allocOrder) {
        if (allocOrderManager.existsProcessingByTradeNoExcept(allocOrder.getTradeNo(), allocOrder.getId())) {
            return TradeAllocStatusEnum.PROCESSING.getCode();
        }
        PayTrade trade = payTradeManager.findByTradeNo(allocOrder.getTradeNo()).orElse(null);
        if (Objects.nonNull(trade) && Objects.nonNull(trade.getAllocatedAmount()) && trade.getAllocatedAmount() > 0) {
            return TradeAllocStatusEnum.ALLOCATED.getCode();
        }
        return TradeAllocStatusEnum.NONE.getCode();
    }

    /// 标记原支付交易的分账状态(并累计已分金额, successAmount>0 时加计)
    ///
    /// 存量订单 allocatedAmount 为 null 按 0 处理。
    private void markTradeAllocStatus(String tradeNo, String allocStatus, long successAmount) {
        Optional<PayTrade> tradeOpt = payTradeManager.findByTradeNo(tradeNo);
        if (tradeOpt.isEmpty()) {
            log.warn("原支付交易不存在, 跳过分账状态标记: tradeNo={}", tradeNo);
            return;
        }
        PayTrade trade = tradeOpt.get();
        trade.setAllocStatus(allocStatus);
        if (successAmount > 0) {
            long allocated = Objects.nonNull(trade.getAllocatedAmount()) ? trade.getAllocatedAmount() : 0L;
            trade.setAllocatedAmount(allocated + successAmount);
        }
        // 原支付并发变更时由 PayTradeManager 抛异常，分账状态和金额一起回滚。
        payTradeManager.updateById(trade);
    }
}
