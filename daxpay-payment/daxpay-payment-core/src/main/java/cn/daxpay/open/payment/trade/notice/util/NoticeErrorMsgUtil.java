package cn.daxpay.open.payment.trade.notice.util;

import cn.daxpay.open.platform.common.i18n.util.I18nUtil;
import cn.hutool.core.util.StrUtil;

/// # 出站通知错误信息展示工具
///
/// 发送失败时写入的错误信息有两种来源: 业务异常抛出的 i18n messageKey(如 `error.notify.url.denyLoopback`),
/// 以及目标响应原文/框架错误文本。messageKey 在发送线程(MQ/定时任务)中无法确定展示语言, 因此落库保留 key,
/// 查询时按 [I18nUtil] 的当前请求语言翻译; 非词条文本原样返回。
public final class NoticeErrorMsgUtil {

    private NoticeErrorMsgUtil() {
    }

    /// 读时翻译错误信息
    ///
    /// @param errorMsg 落库的错误信息(可能是 i18n messageKey 或普通文本)
    /// @return 当前语言文案; 不存在对应词条时原样返回
    public static String translate(String errorMsg) {
        if (StrUtil.isBlank(errorMsg) || !I18nUtil.exists(errorMsg)) {
            return errorMsg;
        }
        return I18nUtil.get(errorMsg);
    }
}
