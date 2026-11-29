package cn.daxpay.open.payment.trade.transfer.convert;

import cn.daxpay.open.payment.trade.transfer.entity.WechatTransferOrder;
import cn.daxpay.open.payment.trade.transfer.result.WechatTransferOrderResult;
import cn.daxpay.open.platform.common.i18n.util.BizErrorMessageUtil;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/// # 微信转账单转换器
///
/// 仅做实体到 Result 的同名映射; 管理端/商户端读接口另走 [toResultWithErrorMsg] 做错误消息读时翻译。
@Mapper
public interface WechatTransferOrderConvert {

    WechatTransferOrderConvert CONVERT = Mappers.getMapper(WechatTransferOrderConvert.class);

    /// WechatTransferOrder → Result
    WechatTransferOrderResult toResult(WechatTransferOrder entity);

    /// WechatTransferOrder → Result, 错误消息按请求语言重译
    ///
    /// error_key/error_args 命中当前语言则重译, 否则回退库内 error_msg 原文(历史单/无词条)。
    default WechatTransferOrderResult toResultWithErrorMsg(WechatTransferOrder entity) {
        WechatTransferOrderResult result = toResult(entity);
        result.setErrorMsg(BizErrorMessageUtil.render(entity.getErrorKey(), entity.getErrorArgs(), result.getErrorMsg()));
        return result;
    }
}
