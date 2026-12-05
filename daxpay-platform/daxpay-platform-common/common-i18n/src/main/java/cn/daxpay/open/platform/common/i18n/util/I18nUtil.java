package cn.daxpay.open.platform.common.i18n.util;

import cn.daxpay.open.platform.common.i18n.source.JsonMessageSource;
import cn.daxpay.open.platform.core.i18n.I18nSupport;
import lombok.experimental.UtilityClass;
import org.springframework.context.MessageSource;
import org.springframework.context.NoSuchMessageException;
import org.springframework.context.i18n.LocaleContextHolder;

import java.util.Locale;
import java.util.Objects;

/// # 国际化工具类
///
/// 提供静态方法获取翻译文本, 自动从 LocaleContextHolder 获取当前请求的语言
@UtilityClass
public class I18nUtil {

    private MessageSource messageSource;

    /// 设置 MessageSource, 由 I18nAutoConfiguration 在启动时调用
    public void setMessageSource(MessageSource messageSource) {
        I18nUtil.messageSource = messageSource;
    }

    /// 获取翻译文本
    /// @param code 消息 key
    /// @param args 消息参数（可选）
    public String get(String code, Object... args) {
        if (Objects.isNull(messageSource)) {
            return code;
        }
        var locale = LocaleContextHolder.getLocale();
        try {
            return messageSource.getMessage(code, args, code, locale);
        }
        catch (Exception e) {
            return code;
        }
    }

    /// 获取翻译文本(指定 locale, 不受请求上下文影响, 用于日志等固定语言场景)
    /// @param code 消息 key
    /// @param locale 指定语言(如 Locale.CHINA 取中文)
    /// @param args 消息参数（可选）
    public String get(String code, Locale locale, Object... args) {
        if (Objects.isNull(messageSource)) {
            return code;
        }
        try {
            return messageSource.getMessage(code, args, code, locale);
        }
        catch (Exception e) {
            return code;
        }
    }

    /// 获取翻译文本原文(不做 MessageFormat 参数渲染)
    ///
    /// 用于消息本身含命名占位符 `{xxx}` 的场景(如站内消息模板): 这类占位符交给业务渲染器替换.
    /// JSON 词条源直接读原文; 其他 MessageSource 退化为无参读取(不支持命名占位符).
    /// @param code 消息 key
    public String getRaw(String code) {
        MessageSource source = messageSource;
        if (Objects.isNull(source)) {
            return code;
        }
        var locale = LocaleContextHolder.getLocale();
        try {
            if (source instanceof JsonMessageSource jsonMessageSource) {
                String message = jsonMessageSource.findRawText(code, locale);
                return Objects.isNull(message) ? code : message;
            }
            return source.getMessage(code, null, code, locale);
        }
        catch (Exception e) {
            return code;
        }
    }

    /// 获取枚举的国际化名称
    /// @param i18nSupport 实现了 I18nSupport 的枚举常量
    public String getEnumName(I18nSupport i18nSupport) {
        if (Objects.isNull(i18nSupport)) {
            return null;
        }
        return get(i18nSupport.getI18nPrefix() + "." + i18nSupport.getCode());
    }

    /// 判断当前请求语言下是否存在翻译(含回退链, 如非默认语种缺 key 回退 zh-CN 后命中也算存在)
    /// @param code 消息 key
    public boolean exists(String code) {
        if (Objects.isNull(messageSource)) {
            return false;
        }
        try {
            messageSource.getMessage(code, null, LocaleContextHolder.getLocale());
            return true;
        }
        catch (NoSuchMessageException e) {
            return false;
        }
    }
}
