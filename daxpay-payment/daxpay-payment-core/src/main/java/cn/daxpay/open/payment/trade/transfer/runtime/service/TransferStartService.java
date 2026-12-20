package cn.daxpay.open.payment.trade.transfer.runtime.service;

import cn.daxpay.open.payment.common.context.MerchantContextLoader;
import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.common.lock.TradeLockKeys;
import cn.daxpay.open.payment.strategy.transfer.AbsTransferStrategy;
import cn.daxpay.open.payment.strategy.transfer.TransferStrategyContext;
import cn.daxpay.open.payment.strategy.transfer.TransferStrategyFactory;
import cn.daxpay.open.payment.trade.enums.PayFundStatusEnum;
import cn.daxpay.open.payment.trade.runtime.mq.PayArtemisConstants;
import cn.daxpay.open.payment.trade.transfer.bo.TransferResultBo;
import cn.daxpay.open.payment.trade.transfer.entity.TransferTrade;
import cn.daxpay.open.payment.trade.transfer.param.TransferParam;
import cn.daxpay.open.payment.trade.transfer.runtime.mq.TransferSyncMessage;
import cn.daxpay.open.platform.common.artemis.service.ArtemisTemplateService;
import cn.daxpay.open.platform.common.i18n.util.BizErrorMessageUtil;
import cn.daxpay.open.platform.common.json.util.JacksonUtil;
import cn.daxpay.open.platform.common.redis.lock.LockExecutor;
import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.code.DaxPayErrorCode;
import cn.daxpay.open.platform.core.exception.BizException;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.ChannelResultUnknownException;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;

/// # 转账发起编排服务
///
/// 锁内编排：商户身份装载 → 幂等查重（仅 FAIL 可复用原单重试）
/// → 应用解析（新单路径, 空则取商户默认应用）→ 通道参数校验 → 建单（容器+凭证双写, 独立事务）→ 通道发起（事务外, 远程调用）
/// → 结果处理（成功/处理中/失败, 独立事务 CAS 双写 + 通知）。
/// 容器读写全部收敛在 [TransferAssistService]，本服务只面向凭证与策略上下文。
///
/// 锁键: `payment:transfer:{bizTransferNo}` 防同号并发重入。
@Slf4j
@Service
@RequiredArgsConstructor
public class TransferStartService {

    private final TransferAssistService assistService;
    private final MerchantContextLoader merchantContextLoader;
    private final PaymentContext paymentContext;
    private final LockExecutor lockExecutor;
    private final ArtemisTemplateService artemisTemplateService;

    /// 自注入: 保证建单/重试重置走 Spring 事务代理
    @Lazy
    private final TransferStartService self;

    /// 发起转账入口（按通道独立调用）
    ///
    /// @param channel 通道编码(wechat/alipay/douyin)
    /// @param param   转账参数
    /// @return 平台转账单号(transferNo)
    public String start(String channel, TransferParam param) {
        // 发起锁按商户隔离(幂等唯一键为 mchNo+bizTransferNo), 不同商户同单号不互相争锁;
        // 锁租期 60s 覆盖通道 HTTP 超时(40s), 等待 3s 让并发同号请求排队而非立即失败
        return lockExecutor.execute(
                TradeLockKeys.transfer(param.getMchNo(), param.getBizTransferNo()),
                TradeLockKeys.LONG_EXPIRE, TradeLockKeys.LONG_WAIT,
                () -> this.startHandle(channel, param),
                () -> new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.transfer.processing")
        );
    }

    /// 发起转账编排（锁内, 无事务）
    ///
    /// @return 平台转账单号(transferNo)
    public String startHandle(String channel, TransferParam param) {
        // 商户身份装载: 商户端强制当前登录商户, 运营端按传入 mchNo 代发
        merchantContextLoader.initMch(param.getMchNo());
        // 幂等查重: bizTransferNo + mchNo(同一商户下唯一)
        Optional<Long> existOpt = assistService.findExist(channel, param.getBizTransferNo(), paymentContext.getMchNo());
        if (existOpt.isPresent()) {
            Long containerId = existOpt.get();
            TransferTrade existTrade = assistService.findTradeByContainer(channel, containerId)
                    .orElseThrow(() -> new BizInfoException(CommonCode.FAIL_CODE, "pay.error.transfer.notFound"));
            // 仅 FAIL 允许复用原单重试
            if (Objects.equals(existTrade.getStatus(), PayFundStatusEnum.FAIL.getCode())) {
                TransferStrategyContext existContext = assistService.loadContext(channel, containerId)
                        .orElseThrow(() -> new BizInfoException(CommonCode.FAIL_CODE, "pay.error.transfer.notFound"));
                // 校验关键资金要素与原单一致, 防止同 bizTransferNo 变更金额/通道商户/收款人后误复用原单
                this.validateRetryParamConsistency(channel, param, existContext);
                // 与查单、回调共用凭证锁，避免重读和请求通道之间再次被纠正为成功。
                return lockExecutor.execute(TradeLockKeys.transferTrade(existTrade.getId()),
                        TradeLockKeys.LONG_EXPIRE, TradeLockKeys.LONG_WAIT,
                        () -> retryUnderLock(channel, existTrade),
                        () -> new BizInfoException(CommonCode.FAIL_CODE, "pay.error.transfer.processing"));
            }
            // 该商户转账号已存在，请勿重复转账
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.transfer.noDuplicate");
        }
        // 新单: 应用解析(appId 空则取商户默认应用, 校验启用与归属, 与支付链同款兜底)后建单,
        // 回填的 appId 随建单落库, 转账终态通知派发按 appId 必填校验, 缺失会整体跳过
        var mchApp = merchantContextLoader.resolveApp(paymentContext.getMchNo(), param.getAppId());
        param.setAppId(mchApp.getAppId());
        TransferStrategyContext context = self.createOrder(channel, param);
        this.transfer(channel, context);
        return context.getTransferNo();
    }

    /// 重置原单为处理中后重新发起
    private String retryUnderLock(String channel, TransferTrade trade) {
        self.resetOrder(channel, trade);
        TransferStrategyContext context = assistService.loadContext(channel, trade.getContainerId())
                .orElseThrow(() -> new BizInfoException(CommonCode.FAIL_CODE, "pay.error.transfer.notFound"));
        // 仅凭证和容器仍在处理中才能重新发起。
        String processing = PayFundStatusEnum.PROCESSING.getCode();
        if (!processing.equals(context.getTrade().getStatus()) || !processing.equals(context.getStatus())) {
            throw new BizInfoException(CommonErrorCode.REPETITIVE_OPERATION_ERROR, "pay.error.transfer.noDuplicate");
        }
        this.transfer(channel, context);
        return context.getTransferNo();
    }

    /// 校验 FAIL 状态原单重试的参数一致性
    ///
    /// 复用原单重试时核心资金要素(金额、通道商户、收款人类型/账号/姓名)必须与首次建单一致,
    /// 不一致说明商户复用了同 bizTransferNo 发起另一笔转账, 拒绝重试以防错打款。
    private void validateRetryParamConsistency(String channel, TransferParam param, TransferStrategyContext exist) {
        boolean amountMatch = Objects.equals(param.getAmount(), exist.getAmount());
        boolean channelMchMatch = Objects.equals(param.getChannelMchNo(), exist.getChannelMchNo());
        boolean payeeMatch;
        if (Objects.equals(channel, "wechat")) {
            payeeMatch = Objects.equals(param.getPayeeAccount(), exist.getPayeeOpenid())
                    && Objects.equals(StrUtil.nullToEmpty(param.getPayeeName()), StrUtil.nullToEmpty(exist.getUserName()));
        } else {
            payeeMatch = Objects.equals(param.getPayeeType(), exist.getPayeeType())
                    && Objects.equals(param.getPayeeAccount(), exist.getPayeeAccount())
                    && Objects.equals(StrUtil.nullToEmpty(param.getPayeeName()), StrUtil.nullToEmpty(exist.getPayeeName()));
        }
        if (!amountMatch || !channelMchMatch || !payeeMatch) {
            log.warn("转账重试参数不一致拒绝复用原单: channel={}, bizTransferNo={}, existAmount={}, reqAmount={}, existChannelMch={}, reqChannelMch={}",
                    channel, param.getBizTransferNo(), exist.getAmount(), param.getAmount(),
                    exist.getChannelMchNo(), param.getChannelMchNo());
            // 该商户转账号已存在，请勿重复转账
            throw new BizInfoException(CommonErrorCode.REPETITIVE_OPERATION_ERROR, "pay.error.transfer.noDuplicate");
        }
    }

    /// 建单（事务内: 通道参数校验 + 容器/凭证双写）
    @Transactional(rollbackFor = Exception.class)
    public TransferStrategyContext createOrder(String channel, TransferParam param) {
        // 通道特有参数校验(微信金额档位/收款人类型等)
        AbsTransferStrategy strategy = TransferStrategyFactory.create(channel);
        strategy.doValidateParam(param);
        // 商户号取上下文(initMch 已装载), 显式传给辅助服务避免依赖线程上下文
        return assistService.createOrder(channel, param, paymentContext.getMchNo());
    }

    /// 重试重置（事务内: 原单回 PROCESSING, 清空通道单号/完成时间/错误信息）
    @Transactional(rollbackFor = Exception.class)
    public void resetOrder(String channel, TransferTrade trade) {
        assistService.resetForRetry(channel, trade);
    }

    /// 调通道发起并处理结果（事务外, 远程调用不占事务）
    private void transfer(String channel, TransferStrategyContext context) {
        TransferTrade trade = context.getTrade();
        try {
            AbsTransferStrategy strategy = TransferStrategyFactory.create(channel);
            TransferResultBo result = strategy.doTransfer(context);
            if (Objects.equals(result.getStatus(), PayFundStatusEnum.SUCCESS)) {
                // 通道同步返回成功
                assistService.success(channel, trade,
                        result.getOutTransferNo(), result.getFinishTime(), result.getRelationNo(), null);
            } else {
                // 处理中: 回写通道单号(含特有字段: 微信拉起确认参数/抖音转账场景)并注册延迟同步
                assistService.processing(channel, trade,
                        result.getOutTransferNo(), result.getTransferBody(),
                        context.getTransferScene(), context.getWxAppId());
                this.registerDelaySync(trade.getTradeNo());
            }
        } catch (ChannelResultUnknownException e) {
            // 通道结果未知(网络超时/响应中断/传输协议违规/系统繁忙等): 通道可能已受理, 保留 PROCESSING 由延迟同步纠正。
            // 必须先于 BizException 分支识别(继承链 PayFailureException → BizException),
            // 误置 FAIL 会允许同号重试导致重复打款; 原样透传保留结果未知语义与错误码。
            log.warn("转账发起结果未知, 保持处理中交由同步纠正: tradeNo={}, channel={}",
                    trade.getTradeNo(), channel, e);
            this.registerDelaySync(trade.getTradeNo());
            throw e;
        } catch (Exception e) {
            log.error("转账发起失败: tradeNo={}, channel={}", trade.getTradeNo(), channel, e);
            if (e instanceof BizException biz) {
                // 通道明确拒绝(参数/收款人等业务异常): 置 FAIL 并记录错误明细, 然后直接透传,
                // 保留通道原始 messageKey(由 RestExceptionHandler 按请求 locale 解析),
                // 避免外层"转账发起失败"与通道前缀叠加成双重前缀
                BizErrorMessageUtil.BizErrorDetail detail = BizErrorMessageUtil.resolveDetail(e);
                assistService.fail(channel, trade, detail);
                throw biz;
            }
            // 结果未知(网络/超时/IO 等非业务异常): 无法确认通道是否已受理, 保留 PROCESSING 由延迟同步/定时任务纠正,
            // 不置 FAIL 以免商户复用原单重试引发重复打款
            this.registerDelaySync(trade.getTradeNo());
            throw new BizInfoException(DaxPayErrorCode.TRADE_FAIL, "pay.error.transfer.syncProcessing");
        }
    }

    /// 注册 2 分钟延迟同步(发送失败由定时同步任务兜底)
    private void registerDelaySync(String tradeNo) {
        try {
            TransferSyncMessage message = new TransferSyncMessage().setTransferNo(tradeNo);
            artemisTemplateService.sendDelay(PayArtemisConstants.TRANSFER_SYNC_QUEUE,
                    JacksonUtil.toJson(message), 120);
        } catch (Exception e) {
            log.warn("注册转账延迟同步失败, 由定时任务兜底, tradeNo={}", tradeNo, e);
        }
    }
}
