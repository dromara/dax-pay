package cn.daxpay.open.payment.trade.alloc.runtime.service;

import cn.daxpay.open.payment.common.exception.CallbackBusyException;
import cn.daxpay.open.payment.common.lock.TradeLockKeys;
import cn.daxpay.open.payment.trade.alloc.bo.AllocResultBo;
import cn.daxpay.open.payment.trade.alloc.dao.AllocOrderManager;
import cn.daxpay.open.payment.trade.alloc.entity.AllocOrder;
import cn.daxpay.open.payment.trade.alloc.enums.AllocOrderStatusEnum;
import cn.daxpay.open.payment.trade.alloc.enums.AllocOrderTypeEnum;
import cn.daxpay.open.payment.trade.runtime.bo.CallbackData;
import cn.daxpay.open.platform.common.redis.lock.LockExecutor;
import cn.daxpay.open.platform.core.enums.pay.notice.CallbackStatusEnum;
import cn.daxpay.open.platform.core.exception.ChannelResultUnknownException;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/// # 分账回调处理服务
///
/// 处理抖音等通道的异步分账结果回调。
/// 支付宝/微信无分账回调(纯查询式), 不走本服务。
///
/// 参照 [cn.daxpay.open.payment.trade.transfer.runtime.service.TransferCallbackService] 设计：
/// - 锁外层反查分账单
/// - 持锁 + 事务内终态守卫 + 状态流转
@Slf4j
@Service
@RequiredArgsConstructor
public class AllocCallbackService {

    private final AllocAssistService assistService;
    private final AllocOrderManager allocOrderManager;
    private final LockExecutor lockExecutor;

    /// 分账回调入口
    ///
    /// @param data 回调数据(tradeNo=allocNo 主定位, 仅缺少主单号时按 outTradeNo 定位)
    /// @param detailResults 通道解析出的逐明细结果(由通道回调 Service 装配)
    public void allocCallback(CallbackData data, List<AllocResultBo.DetailResult> detailResults,
                              String mchNo, String channelMchNo, String channel) {
        // allocNo 与通道分账号须至少一项非空(通道差异容忍: 部分通道通知仅含通道侧单号)
        if (Objects.isNull(data) || (StrUtil.isBlank(data.getTradeNo()) && StrUtil.isBlank(data.getOutTradeNo()))) {
            log.warn("分账回调: 分账单号与通道分账号均为空, 跳过");
            return;
        }
        // 按 allocNo 反查(忽略租户, 回调无 HTTP 上下文)
        AllocOrder allocOrder = StrUtil.isNotBlank(data.getTradeNo())
                ? allocOrderManager.findByAllocNoNotTenant(data.getTradeNo()).orElse(null)
                : allocOrderManager.findByOutAllocNo(data.getOutTradeNo(), mchNo, channelMchNo, channel).orElse(null);
        if (Objects.isNull(allocOrder)) {
            log.warn("分账回调: 分账单不存在, allocNo={}, outAllocNo={}", data.getTradeNo(), data.getOutTradeNo());
            // 回传处理状态, 供外层落回调记录(本服务不落记录, 只审计不重放)
            data.setCallbackStatus(CallbackStatusEnum.NOT_FOUND).setCallbackError("error.payment.callback.allocNotFound");
            return;
        }
        this.doAllocCallback(allocOrder, data, detailResults, mchNo, channelMchNo, channel);
    }

    /// 锁内回调处理
    private void doAllocCallback(AllocOrder allocOrder, CallbackData data, List<AllocResultBo.DetailResult> detailResults,
                                 String mchNo, String channelMchNo, String channel) {
        boolean acquired = lockExecutor.tryRun(TradeLockKeys.allocTrade(allocOrder.getId()), () -> {
            // 锁内二次读: 须仍为 processing 才继续(终态幂等忽略)
            AllocOrder latest = allocOrderManager.findById(allocOrder.getId()).orElse(null);
            if (Objects.isNull(latest)
                    || !Objects.equals(latest.getStatus(), AllocOrderStatusEnum.PROCESSING.getCode())) {
                log.info("分账回调幂等: 分账单 {} 非处理中, 跳过", allocOrder.getAllocNo());
                // 回传处理状态: 非处理中不流转, 幂等忽略(供外层落回调记录)
                data.setCallbackStatus(CallbackStatusEnum.IGNORE).setCallbackError("error.payment.callback.allocNotProcessingIgnore");
                return;
            }
            verifyReceipt(latest, data, mchNo, channelMchNo, channel);
            // 完结单无接收方明细: 按回调携带的整体状态推进(与同步路径对齐)
            if (Objects.equals(latest.getAllocType(), AllocOrderTypeEnum.FINISH.getCode())) {
                if (Objects.equals(data.getTradeStatus(), CallbackStatusEnum.SUCCESS.getCode())) {
                    assistService.success(latest, null);
                } else if (Objects.equals(data.getTradeStatus(), CallbackStatusEnum.CLOSE.getCode())) {
                    assistService.fail(latest, null, data.getTradeErrorMsg());
                    data.setCallbackStatus(CallbackStatusEnum.FAIL);
                } else {
                    // 其他状态(处理中/未知): 保持 processing, 等下次同步或兜底任务
                    data.setCallbackStatus(CallbackStatusEnum.IGNORE);
                }
                return;
            }
            // 按逐明细结果聚合状态
            if (Objects.isNull(detailResults) || detailResults.isEmpty()) {
                log.warn("分账回调: 明细结果为空, allocNo={}", latest.getAllocNo());
                // 回传处理状态: 通知数据异常, 不流转(供外层落回调记录)
                data.setCallbackStatus(CallbackStatusEnum.EXCEPTION).setCallbackError("error.payment.callback.allocEmptyDetail");
                return;
            }
            long successCount = detailResults.stream()
                    .filter(d -> Objects.equals(d.getResult(), "success")).count();
            long failCount = detailResults.stream()
                    .filter(d -> Objects.equals(d.getResult(), "fail")).count();
            long total = detailResults.size();

            if (successCount == total) {
                assistService.success(latest, detailResults);
            } else if (failCount == total) {
                String errorMsg = detailResults.stream()
                        .map(AllocResultBo.DetailResult::getErrorMsg)
                        .filter(Objects::nonNull).findFirst().orElse(null);
                assistService.fail(latest, detailResults, errorMsg);
            } else if (successCount + failCount == total) {
                // 全部明细已有终态结果(部分成功)
                assistService.partial(latest, detailResults);
            } else {
                // 仍有 pending 明细(异步分账尚未完成): 保持 processing, 等下次回调或同步兜底
                data.setCallbackStatus(CallbackStatusEnum.IGNORE);
            }
        });
        if (!acquired) {
            data.setCallbackStatus(CallbackStatusEnum.IGNORE)
                    .setCallbackError("pay.error.callback.busy");
            log.warn("分账回调: allocNo={} 正在处理中，本次回调未处理，等待通道重试", allocOrder.getAllocNo());
            // 抢锁失败不能静默丢弃: 抛出让回调适配器应答通道处理失败, 由通道重发本次回调
            throw new CallbackBusyException();
        }
    }

    /// 已验签的回执还须匹配本地分账单和其原支付所用的商户、通道商户及通道。
    private void verifyReceipt(AllocOrder order, CallbackData data, String mchNo, String channelMchNo, String channel) {
        if (StrUtil.hasBlank(mchNo, channelMchNo, channel)
                || !mchNo.equals(order.getMchNo()) || !channelMchNo.equals(order.getChannelMchNo())
                || !channel.equals(order.getChannel())) {
            log.warn("分账回调路由与分账单不一致: allocNo={}", order.getAllocNo());
            throw new ChannelResultUnknownException("pay.error.channelResultUnknown");
        }
        String outAllocNo = data.getOutTradeNo();
        if (StrUtil.isBlank(outAllocNo)) {
            return;
        }
        String bound = order.getOutAllocNo();
        boolean conflict = StrUtil.isNotBlank(bound) ? !bound.equals(outAllocNo)
                : allocOrderManager.findByOutAllocNo(outAllocNo, mchNo, channelMchNo, channel)
                        .filter(other -> !Objects.equals(other.getId(), order.getId())).isPresent();
        if (conflict) {
            log.warn("分账回调通道分账号不一致: allocNo={}", order.getAllocNo());
            throw new ChannelResultUnknownException("pay.error.channelResultUnknown");
        }
        // 仅在终态结算的 CAS 中提交；未完成或未通过明细校验的回执不写库。
        order.setOutAllocNo(outAllocNo);
    }
}
