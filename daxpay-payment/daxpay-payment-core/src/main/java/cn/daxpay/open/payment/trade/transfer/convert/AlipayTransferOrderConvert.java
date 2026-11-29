package cn.daxpay.open.payment.trade.transfer.convert;

import cn.daxpay.open.payment.trade.transfer.entity.AlipayTransferOrder;
import cn.daxpay.open.payment.trade.transfer.result.AlipayTransferOrderResult;
import cn.daxpay.open.platform.common.i18n.util.BizErrorMessageUtil;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/// # 支付宝转账单转换器
///
/// 仅做实体到 Result 的同名映射; 管理端/商户端读接口另走 [toResultWithErrorMsg] 做错误消息读时翻译。
@Mapper
public interface AlipayTransferOrderConvert {

    AlipayTransferOrderConvert CONVERT = Mappers.getMapper(AlipayTransferOrderConvert.class);

    /// AlipayTransferOrder → Result
    AlipayTransferOrderResult toResult(AlipayTransferOrder entity);

    /// AlipayTransferOrder → Result, 错误消息按请求语言重译
    ///
    /// error_key/error_args 命中当前语言则重译, 否则回退库内 error_msg 原文(历史单/无词条)。
    default AlipayTransferOrderResult toResultWithErrorMsg(AlipayTransferOrder entity) {
        AlipayTransferOrderResult result = toResult(entity);
        result.setErrorMsg(BizErrorMessageUtil.render(entity.getErrorKey(), entity.getErrorArgs(), result.getErrorMsg()));
        return result;
    }
}
