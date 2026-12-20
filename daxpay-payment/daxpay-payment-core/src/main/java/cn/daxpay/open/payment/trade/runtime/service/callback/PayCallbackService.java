package cn.daxpay.open.payment.trade.runtime.service.callback;

import cn.daxpay.open.payment.common.exception.CallbackBusyException;
import cn.daxpay.open.payment.common.lock.TradeLockKeys;
import cn.daxpay.open.payment.trade.abnormal.service.AbnormalOrderService;
import cn.daxpay.open.payment.trade.runtime.bo.CallbackData;
import cn.daxpay.open.payment.trade.enums.PayFundStatusEnum;
import cn.daxpay.open.payment.trade.enums.PayTradeTypeEnum;
import cn.daxpay.open.payment.trade.order.dao.GatewayPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.NormalPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.entity.GatewayPayOrder;
import cn.daxpay.open.payment.trade.order.entity.NormalPayOrder;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.runtime.service.pay.common.PayUniHandleService;
import cn.daxpay.open.platform.common.redis.lock.LockExecutor;
import cn.daxpay.open.platform.common.redis.lock.TryLockResult;
import cn.daxpay.open.platform.core.enums.pay.notice.CallbackStatusEnum;
import cn.daxpay.open.platform.core.enums.pay.channel.ChannelEnum;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Objects;

/// # 支付回调处理
///
/// 回调数据通过函数参数显式传递([CallbackData]),不依赖线程上下文。
/// 成功/失败均做终态守卫: 已 SUCCESS 幂等忽略; INIT/PROCESSING 正常流转;
/// FAIL/CLOSE/CANCEL 终态收到成功回调不翻转, 转异常订单人工处置。
///
/// 锁包事务模式: [payCallback] 持锁(无事务) → [doPayCallback] 走代理(@Transactional)。
/// self 调用返回时事务已提交, 然后才释放锁, 消除"锁释放早于事务提交"窗口。
///
/// 抢锁失败抛 [CallbackBusyException]: 由通道适配器应答处理失败触发通道重发, 不静默丢弃回调。
@Slf4j
@Service
@RequiredArgsConstructor
public class PayCallbackService {

    private final PayTradeManager payTradeManager;
    private final NormalPayOrderManager payNormalOrderManager;
    private final GatewayPayOrderManager gatewayPayOrderManager;
    private final PayUniHandleService payUniHandleService;
    private final AbnormalOrderService abnormalOrderService;
    private final LockExecutor lockExecutor;

    /// 自注入: 保证 [doPayCallback] 走 Spring 事务代理
    @Lazy
    private final PayCallbackService self;

    /// 已区分终态的通道使用此入口。非终态只记录通知，不触发失败结算。
    public void payCallbackIfFinal(CallbackData data) {
        if (CallbackStatusEnum.SUCCESS.getCode().equals(data.getTradeStatus())
                || CallbackStatusEnum.FAIL.getCode().equals(data.getTradeStatus())) {
            payCallback(data);
        } else {
            data.setCallbackStatus(CallbackStatusEnum.IGNORE);
        }
    }

    /// 支付统一回调处理（锁外层，无事务），返回支付产品编码
    ///
    /// 先查 trade 获取 tradeId 作为统一锁键, 与同步/关单路径互斥。
    /// 抢锁失败抛 [CallbackBusyException](本次回调未处理, 由通道重发); 交易不存在返回 null(不触发重试)。
    public String payCallback(CallbackData callbackData) {
        // 锁外层: 先查 trade 获取 tradeId 作为锁键维度
        PayTrade trade = payTradeManager.findByTradeNo(callbackData.getTradeNo())
                .orElse(null);
        if (Objects.isNull(trade)) {
            trade = payTradeManager.findByOutOrderNo(callbackData.getOutTradeNo())
                    .orElse(null);
        }
        if (Objects.isNull(trade)) {
            callbackData.setCallbackStatus(CallbackStatusEnum.NOT_FOUND)
                    .setCallbackError("error.payment.callback.payNotFound");
            return null;
        }
        // 统一锁键: payment:trade:{tradeId}, 与同步/关单路径互斥
        Long tradeId = trade.getId();
        TryLockResult<String> result = lockExecutor.tryExecute(
                TradeLockKeys.trade(tradeId),
                // 执行具体逻辑
                () -> self.doPayCallback(callbackData, tradeId)
        );
        if (!result.acquired()) {
            callbackData.setCallbackStatus(CallbackStatusEnum.IGNORE)
                    .setCallbackError("error.payment.callback.payProcessing");
            log.warn("订单号: {} 回调正在处理中，本次回调未处理，等待通道重试", callbackData.getTradeNo());
            // 抢锁失败不能静默丢弃: 抛出让回调适配器应答通道处理失败, 由通道重发本次回调
            throw new CallbackBusyException();
        }
        return result.value();
    }

    /// 回调核心处理（锁内层，事务边界），通过 self 走代理保证 @Transactional 生效
    @Transactional(rollbackFor = Exception.class)
    public String doPayCallback(CallbackData callbackData, Long tradeId) {
        // 持锁后二次读取最新状态
        PayTrade trade = payTradeManager.findById(tradeId).orElse(null);
        if (Objects.isNull(trade)) {
            callbackData.setCallbackStatus(CallbackStatusEnum.NOT_FOUND)
                    .setCallbackError("error.payment.callback.payNotFound");
            return null;
        }
        String outTradeNo = callbackData.getOutTradeNo();
        boolean success = CallbackStatusEnum.SUCCESS.getCode().equals(callbackData.getTradeStatus());
        if (StrUtil.isNotBlank(outTradeNo) && StrUtil.isNotBlank(trade.getOutOrderNo())
                && !Objects.equals(outTradeNo, trade.getOutOrderNo())) {
            callbackData.setCallbackStatus(CallbackStatusEnum.FAIL)
                    .setCallbackErrorMsg("支付回调通道订单号与已绑定号码不一致");
            return resolveProduct(trade);
        }
        String channel = trade.getChannel();
        if (success && (ChannelEnum.WECHAT.getCode().equals(channel) || ChannelEnum.ALIPAY.getCode().equals(channel))
                && (callbackData.getAmount() == null || StrUtil.isBlank(outTradeNo)
                        || !Objects.equals(callbackData.getTradeNo(), trade.getTradeNo()))) {
            callbackData.setCallbackStatus(CallbackStatusEnum.FAIL)
                    .setCallbackErrorMsg("支付成功回调缺少有效的订单金额或订单号");
            return resolveProduct(trade);
        }
        if (success) {
            // 成功处理
            this.success(trade, callbackData);
        } else {
            // 失败处理
            this.fail(trade, callbackData);
        }
        return resolveProduct(trade);
    }

    /// 从容器获取 product(回调返回供通道策略识别来源)
    private String resolveProduct(PayTrade trade) {
        if (Objects.equals(trade.getTradeType(), PayTradeTypeEnum.GATEWAY.getCode())) {
            return gatewayPayOrderManager.findById(trade.getContainerId())
                    .map(GatewayPayOrder::getProduct).orElse(null);
        }
        return payNormalOrderManager.findById(trade.getContainerId())
                .map(NormalPayOrder::getProduct).orElse(null);
    }

    /// 支付成功: 仅 PROCESSING/INIT 可转入 SUCCESS; 已 SUCCESS 幂等忽略;
    /// FAIL/CLOSE/CANCEL 终态不自动翻转(2026-08-29 决策), 落异常订单人工处置
    private void success(PayTrade trade, CallbackData callbackData) {
        // 金额一致性: 回调金额与订单金额不等时不确认成功(防伪造/错额回调把订单置为已支付)
        if (this.amountMismatched(trade, callbackData.getAmount())) {
            this.handleAmountMismatch(trade, callbackData);
            return;
        }
        String status = trade.getStatus();
        if (Objects.equals(status, PayFundStatusEnum.SUCCESS.getCode())) {
            callbackData.setCallbackStatus(CallbackStatusEnum.IGNORE)
                    .setCallbackError("error.payment.callback.paySuccessIgnore");
            log.info("支付回调: 交易 {} 已成功，幂等忽略", trade.getTradeNo());
            return;
        }
        if (Objects.equals(status, PayFundStatusEnum.PROCESSING.getCode())
                || Objects.equals(status, PayFundStatusEnum.INIT.getCode())) {
            trade.setStatus(PayFundStatusEnum.SUCCESS.getCode());
            // 通道未回传完成时间时以当前 UTC 时间兜底, 避免 pay_time 落空
            trade.setPayTime(Objects.isNull(callbackData.getFinishTime())
                    ? OffsetDateTime.now(ZoneOffset.UTC) : callbackData.getFinishTime());
            trade.setCloseTime(null);
            if (StrUtil.isNotBlank(callbackData.getOutTradeNo())) {
                trade.setOutOrderNo(callbackData.getOutTradeNo());
            }
            // 聚合支付一码多付: 通道回调带回实付钱包时先回填 provider(仅聚合/空态覆盖, 分钱包单不动)
            payUniHandleService.applyCallbackProvider(trade, callbackData.getProvider());
            // 回写 buyerId 并事后风控补录（统一由 paySuccess 重载处理）
            payUniHandleService.paySuccess(trade, callbackData.getBuyerId());
            return;
        }
        // 终态(FAIL/CLOSE/CANCEL)收到成功回调: 通道已收款但本地已终态, 转异常订单人工处置
        abnormalOrderService.recordTerminalFromCallback(trade, callbackData);
        callbackData.setCallbackStatus(CallbackStatusEnum.EXCEPTION)
                .setCallbackError("error.payment.callback.payTerminalSuccess", status);
        log.warn("支付回调: 交易 {} 状态为 {}，通道回调成功，已转异常订单", trade.getTradeNo(), status);
    }

    /// 支付失败: 仅 PROCESSING 可关失败; 与同步路径一致走 payFail(资金态 FAIL)
    ///
    /// 已成功单收到失败/关闭回调时只落 success_conflict 异常留痕, 不翻转成功状态。
    private void fail(PayTrade trade, CallbackData callbackData) {
        if (!Objects.equals(trade.getStatus(), PayFundStatusEnum.PROCESSING.getCode())) {
            if (Objects.equals(trade.getStatus(), PayFundStatusEnum.SUCCESS.getCode())) {
                abnormalOrderService.recordSuccessConflictFromCallback(trade, callbackData);
            }
            callbackData.setCallbackStatus(CallbackStatusEnum.IGNORE)
                    .setCallbackError("error.payment.callback.payNotPayingIgnore");
            return;
        }
        payUniHandleService.payFail(trade, callbackData.getTradeErrorMsg());
    }

    /// 回调金额是否与订单金额不一致(回调未携带金额时不判定, 保持既有通道行为)
    private boolean amountMismatched(PayTrade trade, Long callbackAmount) {
        return Objects.nonNull(callbackAmount)
                && Objects.nonNull(trade.getAmount())
                && !Objects.equals(callbackAmount, trade.getAmount());
    }

    /// 回调金额不一致: 不置成功; 按本地状态分别留痕, 由运营核实后人工处置
    ///
    /// - PROCESSING: 转失败(不确认)并落 amount_mismatch;
    /// - SUCCESS: 已成功不可逆, 落 amount_mismatch 待核实, 不翻转;
    /// - FAIL/CLOSE/CANCEL: 落对应的终态收款异常(通道金额与订单金额同时留存);
    /// - INIT: 无支付动作, 仅记录回调异常, 不落台账。
    private void handleAmountMismatch(PayTrade trade, CallbackData callbackData) {
        log.error("支付回调金额不一致: tradeNo={}, orderAmount={}, callbackAmount={}",
                trade.getTradeNo(), trade.getAmount(), callbackData.getAmount());
        callbackData.setCallbackStatus(CallbackStatusEnum.EXCEPTION)
                .setCallbackError("error.payment.callback.payAmountMismatch",
                        trade.getAmount(), callbackData.getAmount());
        // 固定中文文案沿用上面生成的同一份, 保证回调记录/资金处理/异常台账三处留痕一致
        String msg = callbackData.getCallbackErrorMsg();
        String status = trade.getStatus();
        if (Objects.equals(status, PayFundStatusEnum.PROCESSING.getCode())) {
            payUniHandleService.payFail(trade, msg);
            abnormalOrderService.recordAmountMismatchFromCallback(trade, callbackData,
                    PayFundStatusEnum.PROCESSING.getCode());
        } else if (Objects.equals(status, PayFundStatusEnum.SUCCESS.getCode())) {
            // 已成功单不翻转, 仅落金额不一致台账待核实
            abnormalOrderService.recordAmountMismatchFromCallback(trade, callbackData,
                    PayFundStatusEnum.SUCCESS.getCode());
        } else if (this.isTerminalAbnormal(status)) {
            abnormalOrderService.recordTerminalFromCallback(trade, callbackData);
        }
    }

    /// 终态异常集合(FAIL/CLOSE/CANCEL): 这些终态收到通道收款证据时转异常订单
    private boolean isTerminalAbnormal(String status) {
        return Objects.equals(status, PayFundStatusEnum.FAIL.getCode())
                || Objects.equals(status, PayFundStatusEnum.CLOSE.getCode())
                || Objects.equals(status, PayFundStatusEnum.CANCEL.getCode());
    }
}