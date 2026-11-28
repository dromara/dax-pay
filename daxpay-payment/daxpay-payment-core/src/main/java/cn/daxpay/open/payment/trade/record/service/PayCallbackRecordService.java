package cn.daxpay.open.payment.trade.record.service;

import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.merchant.dao.channel.ChannelMerchantManager;
import cn.daxpay.open.payment.trade.record.dao.PayCallbackRecordManager;
import cn.daxpay.open.payment.trade.record.entity.PayCallbackRecord;
import cn.daxpay.open.payment.trade.runtime.bo.CallbackData;
import cn.daxpay.open.payment.trade.runtime.bo.RefundCallbackData;
import cn.daxpay.open.platform.common.i18n.util.I18nUtil;
import cn.daxpay.open.platform.common.json.util.JsonUtil;
import cn.daxpay.open.platform.core.enums.pay.notice.CallbackStatusEnum;
import cn.daxpay.open.platform.core.enums.pay.trade.TradeFlowTypeEnum;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Objects;

/// # 通道入站回调记录服务
///
/// 新开事务保存, 不受业务事务回滚影响; 只审计不重放
@Slf4j
@Service
@RequiredArgsConstructor
public class PayCallbackRecordService {

    private final PayCallbackRecordManager callbackRecordManager;
    private final ChannelMerchantManager channelMerchantManager;
    private final PaymentContext paymentContext;

    /// 保存支付回调记录
    /// @param channelMchNo 通道商户号(回调 path 入站身份)
    /// @param data 回调解析数据
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void savePay(String channelMchNo, CallbackData data) {
        if (Objects.isNull(data)) {
            return;
        }
        PayCallbackRecord record = new PayCallbackRecord()
                .setTradeNo(data.getTradeNo())
                .setOutTradeNo(data.getOutTradeNo())
                .setProduct(channelMerchantManager.findProductByChannelMchNo(channelMchNo))
                .setChannelMchNo(channelMchNo)
                .setCallbackType(TradeFlowTypeEnum.PAY.getCode())
                .setNotifyInfo(toNotifyInfo(data.getCallbackData()))
                .setStatus(resolveStatus(data.getCallbackStatus()))
                .setErrorMsg(resolveErrorMsg(StrUtil.blankToDefault(data.getCallbackErrorMsg(), data.getTradeErrorMsg())))
                .setErrorKey(data.getCallbackErrorKey())
                .setErrorArgs(data.getCallbackErrorArgs());
        // 显式写入商户号, 避免运营端/无上下文场景踩 Fill
        record.setMchNo(paymentContext.getMchNo());
        callbackRecordManager.save(record);
    }

    /// 保存退款回调记录(trade_no 存 refundNo, out_trade_no 存 outRefundNo)
    /// @param channelMchNo 通道商户号(回调 path 入站身份)
    /// @param data 退款回调解析数据
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveRefund(String channelMchNo, RefundCallbackData data) {
        if (Objects.isNull(data)) {
            return;
        }
        PayCallbackRecord record = new PayCallbackRecord()
                .setTradeNo(data.getRefundNo())
                .setOutTradeNo(data.getOutRefundNo())
                .setProduct(channelMerchantManager.findProductByChannelMchNo(channelMchNo))
                .setChannelMchNo(channelMchNo)
                .setCallbackType(TradeFlowTypeEnum.REFUND.getCode())
                .setNotifyInfo(toNotifyInfo(data.getCallbackData()))
                .setStatus(resolveStatus(data.getCallbackStatus()))
                .setErrorMsg(resolveErrorMsg(StrUtil.blankToDefault(data.getCallbackErrorMsg(), data.getTradeErrorMsg())))
                .setErrorKey(data.getCallbackErrorKey())
                .setErrorArgs(data.getCallbackErrorArgs());
        record.setMchNo(paymentContext.getMchNo());
        callbackRecordManager.save(record);
    }

    /// 保存转账回调记录(trade_no 存 transferNo, out_trade_no 存 outTransferNo)
    /// @param channelMchNo 通道商户号(回调 path 入站身份)
    /// @param data 转账回调解析数据
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveTransfer(String channelMchNo, CallbackData data) {
        if (Objects.isNull(data)) {
            return;
        }
        PayCallbackRecord record = new PayCallbackRecord()
                .setTradeNo(data.getTradeNo())
                .setOutTradeNo(data.getOutTradeNo())
                .setProduct(channelMerchantManager.findProductByChannelMchNo(channelMchNo))
                .setChannelMchNo(channelMchNo)
                .setCallbackType(TradeFlowTypeEnum.TRANSFER.getCode())
                .setNotifyInfo(toNotifyInfo(data.getCallbackData()))
                .setStatus(resolveStatus(data.getCallbackStatus()))
                .setErrorMsg(resolveErrorMsg(StrUtil.blankToDefault(data.getCallbackErrorMsg(), data.getTradeErrorMsg())))
                .setErrorKey(data.getCallbackErrorKey())
                .setErrorArgs(data.getCallbackErrorArgs());
        // 显式写入商户号, 避免无上下文场景踩 Fill
        record.setMchNo(paymentContext.getMchNo());
        callbackRecordManager.save(record);
    }

    /// 保存分账回调记录(trade_no 存 allocNo, out_trade_no 存 outAllocNo)
    /// @param channelMchNo 通道商户号(回调 path 入站身份)
    /// @param data 分账回调解析数据(复用通用 CallbackData)
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveAlloc(String channelMchNo, CallbackData data) {
        if (Objects.isNull(data)) {
            return;
        }
        PayCallbackRecord record = new PayCallbackRecord()
                .setTradeNo(data.getTradeNo())
                .setOutTradeNo(data.getOutTradeNo())
                .setProduct(channelMerchantManager.findProductByChannelMchNo(channelMchNo))
                .setChannelMchNo(channelMchNo)
                .setCallbackType(TradeFlowTypeEnum.ALLOC.getCode())
                .setNotifyInfo(toNotifyInfo(data.getCallbackData()))
                .setStatus(resolveStatus(data.getCallbackStatus()))
                .setErrorMsg(resolveErrorMsg(StrUtil.blankToDefault(data.getCallbackErrorMsg(), data.getTradeErrorMsg())))
                .setErrorKey(data.getCallbackErrorKey())
                .setErrorArgs(data.getCallbackErrorArgs());
        // 显式写入商户号, 避免无上下文场景踩 Fill
        record.setMchNo(paymentContext.getMchNo());
        callbackRecordManager.save(record);
    }

    /// 序列化回调报文; 空 Map 落 {}
    private String toNotifyInfo(Map<String, ?> callbackData) {
        Map<String, ?> map = Optional.ofNullable(callbackData).orElse(Collections.emptyMap());
        return JsonUtil.toJsonStr(map);
    }

    /// 取处理状态码, 缺省 fail
    private String resolveStatus(CallbackStatusEnum status) {
        return Objects.nonNull(status) ? status.getCode() : CallbackStatusEnum.FAIL.getCode();
    }

    /// 错误信息落库统一为固定中文
    ///
    /// 通道侧部分分支把异常 message 直接写入回调错误(如验签失败), 而 [cn.daxpay.open.platform.core.exception.BizException]
    /// 的 getMessage() 返回的是 i18n messageKey, 原样落库会让页面显示裸 key。此处按固定中文解析;
    /// 非词条文本(通道返回原文/通道状态串)原样保留, 不参与翻译。
    private String resolveErrorMsg(String errorMsg) {
        if (StrUtil.isBlank(errorMsg) || !I18nUtil.exists(errorMsg)) {
            return errorMsg;
        }
        return I18nUtil.get(errorMsg, Locale.CHINA);
    }
}
