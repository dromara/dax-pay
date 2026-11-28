package cn.daxpay.open.platform.common.i18n.util;

import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.context.support.StaticMessageSource;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/// 业务异常错误消息解析工具测试
///
/// 不断言项目词条的翻译文本(依赖 i18n 资源), 只断言结构化提取与回退行为。
class BizErrorMessageUtilTest {

    /// 测试用消息 key(仅注册在内存 MessageSource 中)
    private static final String KEY = "test.error.channel.payFailed";

    /// 库内已存的原始错误文案, 作为回退值
    private static final String FALLBACK = "通道支付失败";

    @AfterEach
    void tearDown() {
        // 清理全局静态状态, 避免污染同进程其他测试
        I18nUtil.setMessageSource(null);
        LocaleContextHolder.resetLocaleContext();
    }

    @Test
    void resolveDetailShouldExtractKeyAndArgs() {
        BizInfoException e = new BizInfoException(CommonCode.FAIL_CODE, KEY, "微信", 4001);
        var detail = BizErrorMessageUtil.resolveDetail(e);
        assertEquals(KEY, detail.errorKey());
        JSONArray args = JSONUtil.parseArray(detail.errorArgsJson());
        assertEquals(2, args.size());
        assertEquals("微信", args.getStr(0));
        assertEquals("4001", args.getStr(1));
    }

    @Test
    void resolveDetailShouldReturnNullArgsWhenNoArgs() {
        var detail = BizErrorMessageUtil.resolveDetail(new BizInfoException(KEY));
        assertEquals(KEY, detail.errorKey());
        assertNull(detail.errorArgsJson());
    }

    @Test
    void resolveDetailShouldTruncateLongArg() {
        String longArg = "x".repeat(300);
        var detail = BizErrorMessageUtil.resolveDetail(new BizInfoException(CommonCode.FAIL_CODE, KEY, longArg));
        assertEquals(200, JSONUtil.parseArray(detail.errorArgsJson()).getStr(0).length());
    }

    @Test
    void resolveDetailShouldKeepPlainMessageForNonBizException() {
        var detail = BizErrorMessageUtil.resolveDetail(new IllegalStateException("通道请求超时"));
        assertEquals("通道请求超时", detail.message());
        assertNull(detail.errorKey());
        assertNull(detail.errorArgsJson());
    }

    @Test
    void renderShouldFallbackWhenKeyBlank() {
        assertEquals(FALLBACK, BizErrorMessageUtil.render(null, "[\"微信\"]", FALLBACK));
        assertEquals(FALLBACK, BizErrorMessageUtil.render("  ", null, FALLBACK));
    }

    @Test
    void renderShouldFallbackWhenMessageMissing() {
        // 已装载 MessageSource 但无该词条: I18nUtil.exists 返回 false
        I18nUtil.setMessageSource(new StaticMessageSource());
        assertEquals(FALLBACK, BizErrorMessageUtil.render(KEY, "[\"微信\"]", FALLBACK));
    }

    @Test
    void renderShouldFallbackWhenArgsJsonInvalid() {
        LocaleContextHolder.setLocale(Locale.CHINA);
        StaticMessageSource source = new StaticMessageSource();
        source.addMessage(KEY, Locale.CHINA, "支付失败: {0}");
        I18nUtil.setMessageSource(source);
        assertEquals(FALLBACK, BizErrorMessageUtil.render(KEY, "[broken", FALLBACK));
    }

    @Test
    void renderShouldTranslateWithArgs() {
        LocaleContextHolder.setLocale(Locale.CHINA);
        StaticMessageSource source = new StaticMessageSource();
        source.addMessage(KEY, Locale.CHINA, "支付失败: {0}");
        I18nUtil.setMessageSource(source);
        assertEquals("支付失败: 微信", BizErrorMessageUtil.render(KEY, "[\"微信\"]", FALLBACK));
    }
}
