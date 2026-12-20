package cn.daxpay.open.payment.trade.runtime.service.close;

import cn.daxpay.open.payment.trade.runtime.TradeCapabilities;
import cn.daxpay.open.payment.strategy.pay.AbsPayCloseStrategy;
import cn.daxpay.open.payment.strategy.pay.PayStrategyContext;
import cn.daxpay.open.payment.trade.record.entity.PayCloseRecord;
import cn.daxpay.open.payment.trade.record.service.PayCloseRecordService;
import cn.daxpay.open.platform.common.i18n.util.BizErrorMessageUtil;
import cn.daxpay.open.platform.core.enums.pay.pay.CloseTypeEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/// 首次关单和查单后关单共用。查询失败、准备凭证失败时尚未发起关闭，不写关单流水。
@Service
@RequiredArgsConstructor
public class TimeoutCloseExecutor {
    private final PayCloseRecordService records;

    public void execute(AbsPayCloseStrategy strategy, PayStrategyContext context,
                        String bizOrderNo, String product, String channel) {
        strategy.doBeforeClose(context);
        var trade = context.getTrade();
        var record = new PayCloseRecord().setAppId(trade.getAppId()).setTradeNo(trade.getTradeNo())
                .setBizTradeNo(bizOrderNo).setProduct(product).setChannel(channel)
                .setCloseType(TradeCapabilities.recordType(product, CloseTypeEnum.TIMEOUT).getCode());
        record.setMchNo(trade.getMchNo());
        try {
            strategy.doClose(context, false);
        } catch (RuntimeException error) {
            // 通道关闭失败时不强关，保留结构化错误供查询时按请求语言重译。
            var detail = BizErrorMessageUtil.resolveDetail(error);
            record.setClosed(false).setErrorMsg(detail.message()).setErrorKey(detail.errorKey())
                    .setErrorArgs(detail.errorArgsJson());
            try {
                records.saveRecord(record);
            } catch (RuntimeException writeFailure) {
                error.addSuppressed(writeFailure);
            }
            throw error;
        }
        records.saveRecord(record.setClosed(true));
    }
}
