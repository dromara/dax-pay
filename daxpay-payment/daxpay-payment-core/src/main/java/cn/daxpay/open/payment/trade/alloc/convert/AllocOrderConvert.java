package cn.daxpay.open.payment.trade.alloc.convert;

import cn.daxpay.open.payment.trade.alloc.entity.AllocDetail;
import cn.daxpay.open.payment.trade.alloc.entity.AllocOrder;
import cn.daxpay.open.payment.trade.alloc.result.AllocCreateResult;
import cn.daxpay.open.payment.trade.alloc.result.AllocDetailResult;
import cn.daxpay.open.payment.trade.alloc.result.AllocOrderResult;
import cn.daxpay.open.platform.common.i18n.util.BizErrorMessageUtil;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/// # 分账订单转换器
///
/// 仅做实体到 Result 的同名映射, 明细列表单独转换方法;
/// 管理端/商户端读接口另走 [toResultWithErrorMsg]/[toDetailResultsWithErrorMsg] 做错误消息读时翻译。
@Mapper
public interface AllocOrderConvert {

    AllocOrderConvert CONVERT = Mappers.getMapper(AllocOrderConvert.class);

    /// AllocOrder → Result
    AllocOrderResult toResult(AllocOrder entity);

    /// AllocDetail → Result
    AllocDetailResult toDetailResult(AllocDetail entity);

    /// 明细列表转换
    List<AllocDetailResult> toDetailResults(List<AllocDetail> details);

    /// AllocOrder → 发起结果
    AllocCreateResult toCreateResult(AllocOrder entity);

    /// AllocOrder → Result, 错误消息按请求语言重译
    ///
    /// error_key/error_args 命中当前语言则重译, 否则回退库内 error_msg 原文(历史单/无词条)。
    /// 出站通知等非 HTTP 读场景仍用 [toResult] 保留落库文案。
    default AllocOrderResult toResultWithErrorMsg(AllocOrder entity) {
        AllocOrderResult result = toResult(entity);
        result.setErrorMsg(BizErrorMessageUtil.render(entity.getErrorKey(), entity.getErrorArgs(), result.getErrorMsg()));
        return result;
    }

    /// 明细列表 → Result 列表, 错误消息按请求语言重译
    default List<AllocDetailResult> toDetailResultsWithErrorMsg(List<AllocDetail> details) {
        return details.stream()
                .map(detail -> {
                    AllocDetailResult result = toDetailResult(detail);
                    result.setErrorMsg(BizErrorMessageUtil.render(
                            detail.getErrorKey(), detail.getErrorArgs(), result.getErrorMsg()));
                    return result;
                })
                .toList();
    }
}
