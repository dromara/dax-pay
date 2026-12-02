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
        this.syncWithLock(allocOrder);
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
            this.syncWithLock(allocOrder);
        });
    }

    /// 锁内同步编排(无事务, 状态变更由 Assist 各方法独立事务提交)
    private void syncWithLock(AllocOrder allocOrder) {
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
            // 装配策略上下文
            AllocStrategyContext context = assistService.loadContext(latest).orElse(null);
            if (Objects.isNull(context)) {
                log.warn("分账同步: 上下文装配失败, allocNo={}", latest.getAllocNo());
                return;
            }
            // 通道查询
            AbsAllocStrategy strategy = AllocStrategyFactory.create(latest.getChannel());
            AllocResultBo result;
            try {
                result = strategy.doSync(context);
            } catch (Exception e) {
                // 通道查单失败: 保持处理中, 落同步记录, 由定时任务兜底
                log.warn("分账同步查单失败: allocNo={}, 保持处理中", latest.getAllocNo(), e);
                this.saveSyncRecord(latest, null, false, BizErrorMessageUtil.resolve(e));
                return;
            }
            // 回写通道分账号(如有)
            if (Objects.nonNull(result.getOutAllocNo()) && !Objects.equals(result.getOutAllocNo(), latest.getOutAllocNo())) {
                assistService.processing(latest, result.getOutAllocNo());
            }
            // 完结单: 无接收方明细, 按整体完结状态推进
            if (Objects.equals(latest.getAllocType(), AllocOrderTypeEnum.FINISH.getCode())) {
                String finishState = result.getFinishState();
                if (Objects.equals(finishState, AllocDetailResultEnum.SUCCESS.getCode())) {
                    assistService.success(latest, null);
                } else if (Objects.equals(finishState, AllocDetailResultEnum.FAIL.getCode())) {
                    assistService.fail(latest, null, result.getSyncErrorMsg());
                }
                // pending/空: 保持 processing, 等下次同步
            } else if (Objects.nonNull(result.getDetails()) && !result.getDetails().isEmpty()) {
                long successCount = result.getDetails().stream()
                        .filter(d -> Objects.equals(d.getResult(), "success")).count();
                long failCount = result.getDetails().stream()
                        .filter(d -> Objects.equals(d.getResult(), "fail")).count();
                long total = result.getDetails().size();

                if (successCount == total) {
                    assistService.success(latest, result.getDetails());
                } else if (failCount == total) {
                    String errorMsg = result.getDetails().stream()
                            .map(AllocResultBo.DetailResult::getErrorMsg)
                            .filter(Objects::nonNull).findFirst().orElse(null);
                    assistService.fail(latest, result.getDetails(), errorMsg);
                } else if (successCount + failCount == total) {
                    // 全部明细已有终态结果(部分成功)
                    assistService.partial(latest, result.getDetails());
                }
                // 否则仍有 pending, 不流转, 等下次同步
            }
            this.saveSyncRecord(latest, result, result.isSyncSuccess(), null);
        }, () -> new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.syncProcessing"));
    }

    /// 落同步记录
    private void saveSyncRecord(AllocOrder allocOrder, AllocResultBo result, boolean adjust, String errorMsg) {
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
