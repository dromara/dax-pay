package cn.daxpay.open.payment.trade.order.convert;

import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import cn.daxpay.open.payment.trade.order.result.RefundOrderResult;
import cn.daxpay.open.platform.common.i18n.util.BizErrorMessageUtil;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/// # 退款订单转换器
///
/// 仅做实体到 Result 的同名映射; 管理端/商户端读接口另走 [toResultWithErrorMsg] 做错误消息读时翻译。
@Mapper
public interface RefundOrderConvert {

    RefundOrderConvert CONVERT = Mappers.getMapper(RefundOrderConvert.class);

    /// RefundOrder → Result
    RefundOrderResult toResult(RefundOrder entity);

    /// RefundOrder → Result, 错误消息按请求语言重译
    ///
    /// error_key/error_args 命中当前语言则重译, 否则回退库内 error_msg 原文(历史单/无词条)。
    /// 出站通知等非 HTTP 读场景仍用 [toResult] 保留落库文案。
    default RefundOrderResult toResultWithErrorMsg(RefundOrder entity) {
        RefundOrderResult result = toResult(entity);
        result.setErrorMsg(BizErrorMessageUtil.render(entity.getErrorKey(), entity.getErrorArgs(), result.getErrorMsg()));
        return result;
    }
}
