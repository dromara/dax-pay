package cn.daxpay.open.platform.common.i18n.util;

import cn.daxpay.open.platform.core.exception.BizException;
import cn.hutool.json.JSONUtil;
import lombok.experimental.UtilityClass;

import java.util.Locale;
import java.util.Objects;

/// # 业务异常错误消息解析工具
///
/// 将异常解析为固定中文(Locale.CHINA)的错误文案, 用于交易单/资金单等落库场景,
/// 保证落库文案不随请求语言变化。
///
/// 结构化落库([#resolveDetail])与读时重译([#render])配套: 落库同时保留 messageKey 与占位符参数,
/// 查询时按请求语言重新翻译; 历史单据无结构化字段则回退已存的 error_msg 原文。
@UtilityClass
public class BizErrorMessageUtil {

    /// 单个占位符参数落库前的最大长度, 避免通道长报文撑大 jsonb 列
    private static final int ARG_MAX_LENGTH = 200;

    /// # 结构化错误明细
    ///
    /// - message: 按固定中文翻译后的文案(落 error_msg 列, 不随请求语言变化)
    /// - errorKey: i18n messageKey(落 error_key 列); 非 [BizException] 为 null
    /// - errorArgsJson: 占位符参数的 JSON 数组文本(落 error_args 列); 无参数为 null
    public record BizErrorDetail(String message, String errorKey, String errorArgsJson) {
    }

    /// 解析异常为本地化(固定中文)错误消息
    ///
    /// [BizException] 的 getMessage() 返回 i18n messageKey(未经 I18nUtil 解析), 直接落库会导致单据
    /// errorMsg 存 key 字符串(如 "error.channel.wechat.refundFailed")。本方法按固定中文解析;
    /// 非 BizException 的 getMessage() 已是真实文案, 直接使用。
    public String resolve(Throwable e) {
        if (e instanceof BizException biz) {
            String key = biz.resolveMessageKey();
            if (Objects.nonNull(key)) {
                return I18nUtil.get(key, Locale.CHINA, biz.getArgs());
            }
        }
        return e.getMessage();
    }

    /// 解析异常为结构化错误明细(message + messageKey + 参数 JSON 数组)
    ///
    /// 落库时三者同时保存: message 供无词条/历史版本兜底, key 与 args 供查询时按请求语言重译。
    /// 参数逐个转字符串并截断到 [#ARG_MAX_LENGTH]; args 为空数组时 errorArgsJson 为 null。
    public BizErrorDetail resolveDetail(Throwable e) {
        if (e instanceof BizException biz) {
            String key = biz.resolveMessageKey();
            if (Objects.nonNull(key)) {
                return new BizErrorDetail(resolve(e), key, toArgsJson(biz.getArgs()));
            }
        }
        return new BizErrorDetail(e.getMessage(), null, null);
    }

    /// 由 messageKey 与占位符参数构造结构化错误明细(固定中文文案 + key + 参数 JSON)
    ///
    /// 用于业务代码主动留痕(如回调处理结果落审计表), 与 [#resolveDetail] 落库口径保持一致,
    /// 保证同一条错误无论在异常路径还是业务判断路径落库, 读时都能按请求语言重译。
    public BizErrorDetail of(String errorKey, Object... args) {
        return new BizErrorDetail(I18nUtil.get(errorKey, Locale.CHINA, args), errorKey, toArgsJson(args));
    }

    /// 按当前请求语言重译错误消息
    ///
    /// error_key 为空(历史单据/非业务异常) 或当前语言无词条时返回 fallback(库内已存的 error_msg 原文);
    /// error_args 解析失败同样回退 fallback, 保证查询不因脏数据报错。
    public String render(String errorKey, String errorArgsJson, String fallback) {
        if (Objects.isNull(errorKey) || errorKey.isBlank() || !I18nUtil.exists(errorKey)) {
            return fallback;
        }
        try {
            return I18nUtil.get(errorKey, parseArgs(errorArgsJson));
        } catch (Exception e) {
            return fallback;
        }
    }

    /// 占位符参数 → JSON 数组文本(null/空数组返回 null, 读时按无参渲染)
    private String toArgsJson(Object[] args) {
        if (Objects.isNull(args) || args.length == 0) {
            return null;
        }
        String[] values = new String[args.length];
        for (int i = 0; i < args.length; i++) {
            String text = Objects.toString(args[i], "");
            values[i] = text.length() <= ARG_MAX_LENGTH ? text : text.substring(0, ARG_MAX_LENGTH);
        }
        return JSONUtil.toJsonStr(values);
    }

    /// JSON 数组文本 → 占位符参数(null/空白/空数组返回 null, 按无参渲染)
    ///
    /// 非 JSON 数组文本显式抛错, 由 [#render] 捕获后回退 fallback, 避免宽松解析把脏数据当参数渲染。
    private Object[] parseArgs(String errorArgsJson) {
        if (Objects.isNull(errorArgsJson) || errorArgsJson.isBlank()) {
            return null;
        }
        if (!JSONUtil.isTypeJSONArray(errorArgsJson)) {
            throw new IllegalArgumentException("error_args is not a json array");
        }
        Object[] args = JSONUtil.toList(errorArgsJson, String.class).toArray();
        return args.length == 0 ? null : args;
    }
}
