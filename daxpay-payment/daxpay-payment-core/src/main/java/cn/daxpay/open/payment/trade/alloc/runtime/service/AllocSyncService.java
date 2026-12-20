package cn.daxpay.open.payment.trade.alloc.runtime.service;

import cn.hutool.core.util.StrUtil;
import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.common.lock.TradeLockKeys;
import cn.daxpay.open.payment.trade.alloc.bo.AllocResultBo;
import cn.daxpay.open.payment.trade.alloc.dao.AllocOrderManager;
import cn.daxpay.open.payment.trade.alloc.entity.AllocOrder;
import cn.daxpay.open.payment.trade.alloc.enums.AllocDetailResultEnum;
import cn.daxpay.open.payment.trade.alloc.enums.AllocOrderStatusEnum;
import cn.daxpay.open.payment.trade.alloc.enums.AllocOrderTypeEnum;
import cn.daxpay.open.payment.trade.record.dao.PaySyncRecordManager;
import cn.daxpay.open.payment.trade.record.entity.PaySyncRecord;
import cn.daxpay.open.payment.strategy.alloc.AbsAllocStrategy;
import cn.daxpay.open.payment.strategy.alloc.AllocStrategyContext;
import cn.daxpay.open.payment.strategy.alloc.AllocStrategyFactory;
import cn.daxpay.open.platform.common.redis.lock.LockExecutor;
import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.enums.pay.trade.TradeTypeEnum;
import cn.daxpay.open.platform.common.i18n.util.BizErrorMessageUtil;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.ChannelResultUnknownException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Objects;

/// # 分账同步编排服务
///
/// 参照 [cn.daxpay.open.payment.trade.transfer.runtime.service.TransferSyncService] 设计。
/// 处理中(processing)的分账单通过同步查询通道状态, 推进到终态。
/// 触发路径: 延迟 MQ / 定时任务 / 手动同步。
@Slf4j
@Service
@RequiredArgsConstructor
public class AllocSyncService {

    private final AllocAssistService assistService;
    private final AllocOrderManager allocOrderManager;
    private final PaySyncRecordManager paySyncRecordManager;
    private final LockExecutor lockExecutor;
    private final PaymentContext paymentContext;

    /// 手动同步(管理端/开放API, 有 HTTP 上下文)
    public void sync(String allocNo) {
        AllocOrder allocOrder = allocOrderManager.findByAllocNo(allocNo).orElse(null);
        if (Objects.isNull(allocOrder)) {
            log.warn("分账同步: 分账单不存在, allocNo={}", allocNo);
            return;
        }
        this.syncWithLock(allocOrder, false);
    }

    /// 自动同步(延迟消息/定时任务入口, 无 HTTP 上下文)
    ///
    /// MQ 消费线程与定时任务线程无商户登录上下文, 须显式装载租户身份, 否则锁内 [syncWithLock]
    /// 的 MyBatis 查询会被租户拦截器 fail-closed 抛 mchContextMissing。
    /// 参照 [cn.daxpay.open.payment.trade.runtime.service.sync.TradeSyncService#syncPayTrade]。
    public void autoSync(String allocNo) {
        // 跨租户查询(定时任务无 HTTP 上下文)
        AllocOrder allocOrder = allocOrderManager.findByAllocNoNotTenant(allocNo).orElse(null);
        if (Objects.isNull(allocOrder)) {
            log.warn("分账同步: 分账单不存在, allocNo={}", allocNo);
            return;
        }
        // 非处理中直接跳过(终态幂等)
        if (!Objects.equals(allocOrder.getStatus(), AllocOrderStatusEnum.PROCESSING.getCode())) {
            return;
        }
        if (StrUtil.isBlank(allocOrder.getMchNo())) {
            log.error("分账同步: 分账单缺少商户号, 无法装载租户上下文, allocNo={}", allocNo);
            return;
        }
        // 装载租户身份后执行同步(syncWithLock 自带 Redis 锁 + 独立事务)
        paymentContext.runAs(() -> {
            paymentContext.setMchNo(allocOrder.getMchNo());
            this.syncWithLock(allocOrder, true);
        });
    }

    /// 锁内同步编排(无事务, 状态变更由 Assist 各方法独立事务提交)
    private void syncWithLock(AllocOrder allocOrder, boolean auto) {
        // 锁内含通道 HTTP 查单, 使用长租期避免通道响应慢导致锁提前过期
        lockExecutor.run(TradeLockKeys.allocTrade(allocOrder.getId()),
                TradeLockKeys.LONG_EXPIRE, TradeLockKeys.LONG_WAIT, () -> {
            // 锁内二次读: 须仍为 processing 才继续
            AllocOrder latest = allocOrderManager.findById(allocOrder.getId()).orElse(null);
            if (Objects.isNull(latest)
                    || !Objects.equals(latest.getStatus(), AllocOrderStatusEnum.PROCESSING.getCode())) {
                log.info("分账同步幂等: 分账单 {} 非处理中, 跳过", allocOrder.getAllocNo());
                return;
            }
            AllocResultBo result;
            try {
                result = this.queryChannel(latest);
            } catch (Exception e) {
                // 通道查单失败: 保持处理中, 落同步记录, 由定时任务兜底
                log.warn("分账同步查单失败: allocNo={}, 保持处理中", latest.getAllocNo(), e);
                this.reportFailure(latest, BizErrorMessageUtil.resolve(e), auto);
                return;
            }
            if (result == null || !result.isSyncSuccess()) {
                this.reportFailure(latest, result == null ? null : result.getSyncErrorMsg(), auto);
                return;
            }
            boolean adjusted;
            String originalOutAllocNo = latest.getOutAllocNo();
            try {
                adjusted = this.applyResult(latest, result);
            } catch (RuntimeException e) {
                // 不完整或错额回执也需要记录，并继续等待可靠的通道结果。
                latest.setOutAllocNo(originalOutAllocNo);
                log.warn("分账同步结果未推进: allocNo={}", latest.getAllocNo(), e);
                this.saveSyncRecord(latest, false, BizErrorMessageUtil.resolve(e));
                throw e;
            }
            if (!adjusted) {
                latest.setOutAllocNo(originalOutAllocNo);
            }
            this.saveSyncRecord(latest, adjusted, null);
        }, () -> new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.syncProcessing"));
    }

    private AllocResultBo queryChannel(AllocOrder order) {
        AllocStrategyContext context = assistService.loadContext(order).orElseThrow(
                () -> new BizInfoException(CommonCode.FAIL_CODE, "pay.error.channelResultUnknown"));
        AbsAllocStrategy strategy = AllocStrategyFactory.create(order.getChannel());
        return strategy.doSync(context);
    }

    private boolean applyResult(AllocOrder latest, AllocResultBo result) {
        String outAllocNo = result.getOutAllocNo();
        if (StrUtil.isNotBlank(outAllocNo) && StrUtil.isNotBlank(latest.getOutAllocNo())
                && !outAllocNo.equals(latest.getOutAllocNo())) {
            log.warn("分账查单通道分账号不一致: allocNo={}", latest.getAllocNo());
            throw new ChannelResultUnknownException("pay.error.channelResultUnknown");
        }
        // 终态结算核对明细后通过同一次 CAS 写入通道分账号。
        if (StrUtil.isNotBlank(outAllocNo)) {
            latest.setOutAllocNo(outAllocNo);
        }
        // 完结单: 无接收方明细, 按整体完结状态推进
        if (Objects.equals(latest.getAllocType(), AllocOrderTypeEnum.FINISH.getCode())) {
            String finishState = result.getFinishState();
            if (Objects.equals(finishState, AllocDetailResultEnum.SUCCESS.getCode())) {
                return assistService.success(latest, null);
            }
            if (Objects.equals(finishState, AllocDetailResultEnum.FAIL.getCode())) {
                return assistService.fail(latest, null, result.getSyncErrorMsg());
            }
            // pending/空: 保持 processing, 等下次同步
            return false;
        }
        var details = result.getDetails();
        if (details == null || details.isEmpty()) {
            return false;
        }
        long successCount = details.stream()
                .filter(d -> AllocDetailResultEnum.SUCCESS.getCode().equals(d.getResult())).count();
        long failCount = details.stream()
                .filter(d -> AllocDetailResultEnum.FAIL.getCode().equals(d.getResult())).count();
        int total = details.size();
        if (successCount == total) {
            return assistService.success(latest, details);
        }
        if (failCount == total) {
            String errorMsg = details.stream().map(AllocResultBo.DetailResult::getErrorMsg)
                    .filter(Objects::nonNull).findFirst().orElse(null);
            return assistService.fail(latest, details, errorMsg);
        }
        // 全部明细已有终态结果才推进部分成功，含 pending 时等下次同步。
        return successCount + failCount == total && assistService.partial(latest, details);
    }

    /// 先保留失败流水，再交给自动任务计数。手动查询保留原接口行为。
    private void reportFailure(AllocOrder order, String message, boolean auto) {
        this.saveSyncRecord(order, false, StrUtil.blankToDefault(message, "通道分账查询失败"));
        if (auto) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.channelResultUnknown");
        }
    }

    /// 落同步记录
    private void saveSyncRecord(AllocOrder allocOrder, boolean adjust, String errorMsg) {
        PaySyncRecord record = new PaySyncRecord()
                .setTradeNo(allocOrder.getAllocNo())
                .setBizTradeNo(allocOrder.getBizAllocNo())
                .setOutTradeNo(allocOrder.getOutAllocNo())
                .setTradeType(TradeTypeEnum.ALLOC.getCode())
                .setChannel(allocOrder.getChannel())
                .setAdjust(adjust)
                .setErrorMsg(errorMsg);
        // 商户号独立赋值(父类 setter 返回 MchBaseEntity, 禁止链式)
        record.setMchNo(allocOrder.getMchNo());
        paySyncRecordManager.save(record);
    }
}
