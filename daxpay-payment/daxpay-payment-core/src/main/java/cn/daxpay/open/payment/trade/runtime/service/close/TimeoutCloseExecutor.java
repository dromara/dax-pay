package cn.daxpay.open.payment.trade.runtime.service.close;

import cn.daxpay.open.payment.trade.runtime.TradeCapabilities;
import cn.daxpay.open.payment.strategy.pay.AbsPayCloseStrategy;
import cn.daxpay.open.payment.strategy.pay.PayStrategyContext;
import cn.daxpay.open.payment.trade.record.entity.PayCloseRecord;
import cn.daxpay.open.payment.trade.record.service.PayCloseRecordService;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.runtime.service.pay.common.PayUniHandleService;
import cn.daxpay.open.platform.common.i18n.util.BizErrorMessageUtil;
import cn.daxpay.open.platform.core.code.DaxPayErrorCode;
import cn.daxpay.open.platform.core.enums.pay.pay.CloseTypeEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/// 首次关单和查单后关单共用。查询失败、准备凭证失败时尚未发起关闭，不写关单流水。
@Service
@RequiredArgsConstructor
public class TimeoutCloseExecutor {
    private final PayCloseRecordService records;
    private final PayUniHandleService handler;

    public CloseTypeEnum execute(AbsPayCloseStrategy strategy, PayStrategyContext context,
                                 String bizOrderNo, String product, String channel) {
        strategy.doBeforeClose(context);
        try {
            var actual = requireAction(strategy.doClose(context, false));
            return actual == CloseTypeEnum.CANCEL ? CloseTypeEnum.CANCEL : CloseTypeEnum.TIMEOUT;
        } catch (RuntimeException error) {
            // 通道关闭失败时不强关，保留结构化错误供查询时按请求语言重译。
            recordFailure(context.getTrade(), bizOrderNo, product, channel, CloseTypeEnum.TIMEOUT, error);
            throw error;
        }
    }

    static CloseTypeEnum requireAction(CloseTypeEnum action) {
        if (action != CloseTypeEnum.CLOSE && action != CloseTypeEnum.CANCEL) {
            throw new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR, "pay.error.pay.closeFailed");
        }
        return action;
    }

    /// 仅在本地资金与容器关闭后记录成功，三者随商户通知一起提交。
    @Transactional(rollbackFor = Exception.class)
    public void complete(PayTrade trade, String bizOrderNo, String product, String channel, CloseTypeEnum action) {
        if (action == CloseTypeEnum.TIMEOUT) {
            handler.payTimeout(trade);
        } else {
            handler.payClose(trade, requireAction(action) == CloseTypeEnum.CANCEL);
        }
        records.saveSuccess(record(trade, bizOrderNo, product, channel, action).setClosed(true));
    }

    public void recordFailure(PayTrade trade, String bizOrderNo, String product, String channel,
                              CloseTypeEnum action, RuntimeException error) {
        var detail = BizErrorMessageUtil.resolveDetail(error);
        var record = record(trade, bizOrderNo, product, channel, action).setClosed(false)
                .setErrorMsg(detail.message()).setErrorKey(detail.errorKey()).setErrorArgs(detail.errorArgsJson());
        try {
            records.saveRecord(record);
        } catch (RuntimeException writeFailure) {
            error.addSuppressed(writeFailure);
        }
    }

    private PayCloseRecord record(PayTrade trade, String bizOrderNo, String product, String channel, CloseTypeEnum action) {
        var record = new PayCloseRecord().setAppId(trade.getAppId()).setTradeNo(trade.getTradeNo())
                .setBizTradeNo(bizOrderNo).setProduct(product).setChannel(channel)
                .setCloseType(TradeCapabilities.recordType(product, action).getCode());
        record.setMchNo(trade.getMchNo());
        return record;
    }
}
