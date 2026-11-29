package cn.daxpay.open.payment.trade.transfer.convert;

import cn.daxpay.open.payment.trade.transfer.entity.DouyinTransferOrder;
import cn.daxpay.open.payment.trade.transfer.result.DouyinTransferOrderResult;
import cn.daxpay.open.platform.common.i18n.util.BizErrorMessageUtil;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/// # 抖音转账单转换器
///
/// 仅做实体到 Result 的同名映射; 管理端/商户端读接口另走 [toResultWithErrorMsg] 做错误消息读时翻译。
@Mapper
public interface DouyinTransferOrderConvert {

    DouyinTransferOrderConvert CONVERT = Mappers.getMapper(DouyinTransferOrderConvert.class);

    /// DouyinTransferOrder → Result
    DouyinTransferOrderResult toResult(DouyinTransferOrder entity);

    /// DouyinTransferOrder → Result, 错误消息按请求语言重译
    ///
    /// error_key/error_args 命中当前语言则重译, 否则回退库内 error_msg 原文(历史单/无词条)。
    default DouyinTransferOrderResult toResultWithErrorMsg(DouyinTransferOrder entity) {
        DouyinTransferOrderResult result = toResult(entity);
        result.setErrorMsg(BizErrorMessageUtil.render(entity.getErrorKey(), entity.getErrorArgs(), result.getErrorMsg()));
        return result;
    }
}
