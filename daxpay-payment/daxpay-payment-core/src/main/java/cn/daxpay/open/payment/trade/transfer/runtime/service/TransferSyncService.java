package cn.daxpay.open.payment.trade.transfer.runtime.service;

import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.common.lock.TradeLockKeys;
import cn.daxpay.open.payment.strategy.transfer.AbsTransferStrategy;
import cn.daxpay.open.payment.strategy.transfer.TransferStrategyContext;
import cn.daxpay.open.payment.strategy.transfer.TransferStrategyFactory;
import cn.daxpay.open.payment.trade.enums.PayFundStatusEnum;
import cn.daxpay.open.payment.trade.record.dao.PaySyncRecordManager;
import cn.daxpay.open.payment.trade.record.entity.PaySyncRecord;
import cn.daxpay.open.payment.trade.transfer.bo.TransferResultBo;
import cn.daxpay.open.payment.trade.transfer.dao.TransferTradeManager;
import cn.daxpay.open.payment.trade.transfer.entity.TransferTrade;
import cn.daxpay.open.platform.common.i18n.util.BizErrorMessageUtil;
import cn.daxpay.open.platform.common.redis.lock.LockExecutor;
import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.enums.pay.trade.TradeTypeEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Objects;

/// # 转账同步服务
///
/// 管理端手动同步 / 延迟任务 / 定时任务共用一套锁内流程：
/// 持锁二次读凭证（PROCESSING 正常同步, FAIL 查证成功走 FAIL→SUCCESS 纠正, 其余终态幂等跳过）
/// → 装载策略上下文 → 通道查询 → 按通道结果双表 CAS + 落同步记录。
/// 容器读写收敛在 [TransferAssistService]，本服务只面向凭证与策略上下文。
/// 锁键 `payment:transfer-trade:{id}` 与回调/关闭路径互斥。
@Slf4j
@Service
@RequiredArgsConstructor
public class TransferSyncService {

    private final TransferAssistService assistService;
    private final TransferTradeManager transferTradeManager;
    private final PaySyncRecordManager paySyncRecordManager;
    private final LockExecutor lockExecutor;
    private final PaymentContext paymentContext;

    /// 管理端手动同步（按通道+转账单ID）
    public void sync(String channel, Long id) {
        TransferTrade trade = assistService.findTradeByContainer(channel, id)
                .orElseThrow(() -> new BizInfoException(CommonCode.FAIL_CODE, "pay.error.transfer.notFound"));
        this.syncWithLock(channel, trade);
    }

    /// 按平台转账单号同步（延迟消息/定时任务入口, 无 HTTP 上下文）
    ///
    /// MQ 消费线程与定时任务线程无商户登录上下文, 须显式装载租户身份, 否则锁内 [syncWithLock]
    /// 的 MyBatis 查询会被租户拦截器 fail-closed 抛 mchContextMissing。
    public void autoSync(String transferNo) {
        TransferTrade trade = transferTradeManager.findByTradeNoNotTenant(transferNo).orElse(null);
        if (Objects.isNull(trade)) {
            log.warn("转账同步: 凭证不存在, tradeNo={}", transferNo);
            return;
        }
        if (StrUtil.isBlank(trade.getMchNo())) {
            log.warn("转账同步: 凭证缺少商户号, 无法装载租户上下文, tradeNo={}", transferNo);
            return;
        }
        // 装载租户身份后执行同步(syncWithLock 自带 Redis 锁 + 独立事务)
        paymentContext.runAs(() -> {
            paymentContext.setMchNo(trade.getMchNo());
            this.syncWithLock(trade.getContainerChannel(), trade);
        });
    }

    /// 锁内同步编排（无事务, 状态变更由 Assist 各方法独立事务提交）
    private void syncWithLock(String channel, TransferTrade trade) {
        // 锁内含通道 HTTP 查单, 使用长租期避免通道响应慢导致锁提前过期
        lockExecutor.run(TradeLockKeys.transferTrade(trade.getId()),
                TradeLockKeys.LONG_EXPIRE, TradeLockKeys.LONG_WAIT, () -> {
            // 锁内二次读: PROCESSING 正常同步; FAIL 放行走 FAIL→SUCCESS 纠正(Assist CAS 支持,
            // 查证结果非成功时各 Assist 方法自身守卫幂等退出); 其余终态跳过
            TransferTrade latestTrade = transferTradeManager.findById(trade.getId()).orElse(null);
            if (Objects.isNull(latestTrade)
                    || (!Objects.equals(latestTrade.getStatus(), PayFundStatusEnum.PROCESSING.getCode())
                        && !Objects.equals(latestTrade.getStatus(), PayFundStatusEnum.FAIL.getCode()))) {
                log.info("转账同步幂等: 凭证 {} 非处理中, 跳过", trade.getTradeNo());
                return;
            }
            // 装载容器并装配策略上下文(容器缺失视为同步失败, 保持处理中由定时任务兜底)
            TransferStrategyContext context = assistService.loadContext(channel, latestTrade.getContainerId()).orElse(null);
            if (Objects.isNull(context)) {
                log.warn("转账同步: 容器不存在, tradeNo={}", latestTrade.getTradeNo());
                return;
            }
            // 通道查询
            AbsTransferStrategy strategy = TransferStrategyFactory.create(channel);
            TransferResultBo result;
            try {
                result = strategy.doSync(context);
            } catch (Exception e) {
                // 通道查单失败: 保持处理中, 落同步记录, 由定时任务兜底重试
                log.warn("转账同步查单失败: tradeNo={}, 保持处理中", latestTrade.getTradeNo(), e);
                this.saveSyncRecord(channel, latestTrade, null, false, BizErrorMessageUtil.resolve(e));
                return;
            }
            // 按通道结果调整状态
            if (Objects.equals(result.getStatus(), PayFundStatusEnum.SUCCESS)) {
                assistService.success(channel, latestTrade,
                        result.getOutTransferNo(), result.getFinishTime(), result.getRelationNo(), null);
            } else if (Objects.equals(result.getStatus(), PayFundStatusEnum.FAIL)) {
                assistService.fail(channel, latestTrade, result.getSyncErrorMsg());
            } else if (Objects.equals(result.getStatus(), PayFundStatusEnum.CLOSE)) {
                assistService.close(channel, latestTrade, result.getSyncErrorMsg());
            }
            // 落同步记录
            this.saveSyncRecord(channel, latestTrade, result, result.isSyncSuccess(), null);
        }, () -> new BizInfoException(CommonCode.FAIL_CODE, "pay.error.transfer.syncProcessing"));
    }

    /// 落同步记录（无 HTTP 上下文, 显式设置商户/应用）
    private void saveSyncRecord(String channel, TransferTrade trade, TransferResultBo result,
                                boolean adjust, String errorMsg) {
        PaySyncRecord record = new PaySyncRecord()
                .setAppId(trade.getAppId())
                .setTradeNo(trade.getTradeNo())
                .setBizTradeNo(trade.getBizTransferNo())
                .setOutTradeNo(trade.getOutTransferNo())
                .setOutTradeStatus(Objects.isNull(result) || Objects.isNull(result.getStatus())
                        ? null : result.getStatus().getCode())
                .setTradeType(TradeTypeEnum.TRANSFER.getCode())
                .setChannel(channel)
                .setSyncInfo(null)
                .setAdjust(adjust)
                .setErrorMsg(errorMsg);
        // 商户号独立赋值(父类 setter 返回 MchBaseEntity, 禁止链式)
        record.setMchNo(trade.getMchNo());
        paySyncRecordManager.save(record);
    }
}
