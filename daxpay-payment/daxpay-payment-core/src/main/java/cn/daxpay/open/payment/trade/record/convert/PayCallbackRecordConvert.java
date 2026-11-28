package cn.daxpay.open.payment.trade.record.convert;

import cn.daxpay.open.payment.trade.record.entity.PayCallbackRecord;
import cn.daxpay.open.payment.trade.record.result.PayCallbackRecordResult;
import cn.daxpay.open.platform.common.i18n.util.BizErrorMessageUtil;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/// # 通道入站回调记录转换
///
/// 仅做实体到 Result 的同名映射; 管理端/商户端读接口另走 [toResultWithErrorMsg] 做错误消息读时翻译。
@Mapper
public interface PayCallbackRecordConvert {

    PayCallbackRecordConvert CONVERT = Mappers.getMapper(PayCallbackRecordConvert.class);

    /// PayCallbackRecord → Result
    PayCallbackRecordResult toResult(PayCallbackRecord entity);

    /// PayCallbackRecord → Result, 错误消息按请求语言重译
    ///
    /// error_key/error_args 命中当前语言则重译, 否则回退库内 error_msg 原文(历史记录/通道诊断原文)。
    default PayCallbackRecordResult toResultWithErrorMsg(PayCallbackRecord entity) {
        PayCallbackRecordResult result = toResult(entity);
        result.setErrorMsg(BizErrorMessageUtil.render(entity.getErrorKey(), entity.getErrorArgs(), result.getErrorMsg()));
        return result;
    }
}
