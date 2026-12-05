package cn.daxpay.open.platform.common.i18n.source;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/// JsonMessageSource 加载与 key 解析测试
class JsonMessageSourceTest {

    private JsonMessageSource messageSource;

    @BeforeEach
    void setUp() {
        messageSource = new JsonMessageSource(new PathMatchingResourcePatternResolver());
        messageSource.setDefaultLocale(Locale.CHINA);
    }

    @Test
    void shouldResolvePayRouteNoMatchInZhCn() {
        String message = messageSource.getMessage("pay.route.error.noMatch", null, Locale.CHINA);
        assertEquals("未匹配到可用支付产品", message);
    }

    @Test
    void shouldResolvePayRouteNoMatchInEnUs() {
        String message = messageSource.getMessage("pay.route.error.noMatch", null, Locale.forLanguageTag("en-US"));
        assertEquals("No available payment product matched", message);
    }

    @Test
    void extractRelativePathShouldDecodeUrlEncodedJarPath() {
        String encoded = "jar:file:/app/common-i18n.jar!/i18n%2Fzh-CN%2Fpay%2Froute%2Ferror.json";
        String relative = messageSource.extractRelativePath(encoded, "zh-CN");
        assertEquals("pay.route.error", relative);
    }

    @Test
    void extractRelativePathShouldParsePlainClasspathUrl() {
        String url = "file:/project/common-i18n/target/classes/i18n/zh-CN/pay/route/error.json";
        String relative = messageSource.extractRelativePath(url, "zh-CN");
        assertEquals("pay.route.error", relative);
    }

    @Test
    void shouldLoadPayRouteErrorKeysFromClasspath() {
        String strategyNotFound = messageSource.getMessage("pay.route.error.strategyNotFound", null, Locale.CHINA);
        assertNotNull(strategyNotFound);
        assertEquals("应用未配置通道路由策略", strategyNotFound);
    }

    @Test
    void shouldResolveRouteModeNotExistWithPlaceholder() {
        String message = messageSource.getMessage("pay.route.error.routeModeNotExist", new Object[]{"invalid"}, Locale.CHINA);
        assertEquals("通道路由配置维度不存在: invalid", message);
    }

    @Test
    void shouldResolveChannelErrorInEnUs() {
        String message = messageSource.getMessage("channel.error.channelNotFound", null, Locale.forLanguageTag("en-US"));
        assertEquals("Unsupported channel code", message);
    }

    /// 请求纯语言码 en（无 en/ 目录）时应反向匹配到 en-US 资源，而非回退默认中文
    @Test
    void shouldReverseMatchEnToEnUs() {
        String message = messageSource.getMessage("pay.route.error.noMatch", null, Locale.forLanguageTag("en"));
        assertEquals("No available payment product matched", message);
    }

    /// 请求纯语言码 zh（无 zh/ 目录）时应反向匹配到 zh-CN 资源
    @Test
    void shouldReverseMatchZhToZhCn() {
        String message = messageSource.getMessage("pay.route.error.noMatch", null, Locale.forLanguageTag("zh"));
        assertEquals("未匹配到可用支付产品", message);
    }

    /// 请求 zh-Hans（uni-app 中文 locale，无对应目录）时应反向匹配到 zh-CN 资源
    @Test
    void shouldReverseMatchZhHansToZhCn() {
        String message = messageSource.getMessage("pay.route.error.noMatch", null, Locale.forLanguageTag("zh-Hans"));
        assertEquals("未匹配到可用支付产品", message);
    }

    /// 无地区繁体 zh-Hant 默认落到 zh-TW
    @Test
    void shouldAliasZhHantToZhTw() {
        String tw = messageSource.getMessage("pay.route.error.noMatch", null, Locale.forLanguageTag("zh-TW"));
        String hant = messageSource.getMessage("pay.route.error.noMatch", null, Locale.forLanguageTag("zh-Hant"));
        assertEquals(tw, hant);
    }

    /// 澳门映射到香港繁体包
    @Test
    void shouldAliasZhMoToZhHk() {
        String hk = messageSource.getMessage("pay.route.error.noMatch", null, Locale.forLanguageTag("zh-HK"));
        String mo = messageSource.getMessage("pay.route.error.noMatch", null, Locale.forLanguageTag("zh-MO"));
        assertEquals(hk, mo);
    }

    /// 日语资源精确命中
    @Test
    void shouldResolvePayRouteNoMatchInJaJp() {
        String message = messageSource.getMessage("pay.route.error.noMatch", null, Locale.forLanguageTag("ja-JP"));
        assertNotNull(message);
        // 不应回退为中文默认文案
        assertEquals(false, "未匹配到可用支付产品".equals(message));
        // 不应返回 key 原串
        assertEquals(false, "pay.route.error.noMatch".equals(message));
    }

    /// 韩语资源精确命中
    @Test
    void shouldResolvePayRouteNoMatchInKoKr() {
        String message = messageSource.getMessage("pay.route.error.noMatch", null, Locale.forLanguageTag("ko-KR"));
        assertNotNull(message);
        assertEquals(false, "未匹配到可用支付产品".equals(message));
        assertEquals(false, "pay.route.error.noMatch".equals(message));
    }

    /// 纯语言码 ja 反向/别名匹配到 ja-JP
    @Test
    void shouldAliasJaToJaJp() {
        String jaJp = messageSource.getMessage("pay.route.error.noMatch", null, Locale.forLanguageTag("ja-JP"));
        String ja = messageSource.getMessage("pay.route.error.noMatch", null, Locale.forLanguageTag("ja"));
        assertEquals(jaJp, ja);
    }

    /// 纯语言码 ko 反向/别名匹配到 ko-KR
    @Test
    void shouldAliasKoToKoKr() {
        String koKr = messageSource.getMessage("pay.route.error.noMatch", null, Locale.forLanguageTag("ko-KR"));
        String ko = messageSource.getMessage("pay.route.error.noMatch", null, Locale.forLanguageTag("ko"));
        assertEquals(koKr, ko);
    }

    /// 印尼语资源精确命中
    @Test
    void shouldResolvePayRouteNoMatchInIdId() {
        String message = messageSource.getMessage("pay.route.error.noMatch", null, Locale.forLanguageTag("id-ID"));
        assertNotNull(message);
        assertEquals(false, "未匹配到可用支付产品".equals(message));
        assertEquals(false, "pay.route.error.noMatch".equals(message));
    }

    /// 越南语资源精确命中
    @Test
    void shouldResolvePayRouteNoMatchInViVn() {
        String message = messageSource.getMessage("pay.route.error.noMatch", null, Locale.forLanguageTag("vi-VN"));
        assertNotNull(message);
        assertEquals(false, "未匹配到可用支付产品".equals(message));
        assertEquals(false, "pay.route.error.noMatch".equals(message));
    }

    /// 泰语资源精确命中
    @Test
    void shouldResolvePayRouteNoMatchInThTh() {
        String message = messageSource.getMessage("pay.route.error.noMatch", null, Locale.forLanguageTag("th-TH"));
        assertNotNull(message);
        assertEquals(false, "未匹配到可用支付产品".equals(message));
        assertEquals(false, "pay.route.error.noMatch".equals(message));
    }

    /// 马来语资源精确命中
    @Test
    void shouldResolvePayRouteNoMatchInMsMy() {
        String message = messageSource.getMessage("pay.route.error.noMatch", null, Locale.forLanguageTag("ms-MY"));
        assertNotNull(message);
        assertEquals(false, "未匹配到可用支付产品".equals(message));
        assertEquals(false, "pay.route.error.noMatch".equals(message));
    }

    /// 纯语言码 id 反向/别名匹配到 id-ID
    @Test
    void shouldAliasIdToIdId() {
        String full = messageSource.getMessage("pay.route.error.noMatch", null, Locale.forLanguageTag("id-ID"));
        String shortLang = messageSource.getMessage("pay.route.error.noMatch", null, Locale.forLanguageTag("id"));
        assertEquals(full, shortLang);
    }

    /// 纯语言码 vi 反向/别名匹配到 vi-VN
    @Test
    void shouldAliasViToViVn() {
        String full = messageSource.getMessage("pay.route.error.noMatch", null, Locale.forLanguageTag("vi-VN"));
        String shortLang = messageSource.getMessage("pay.route.error.noMatch", null, Locale.forLanguageTag("vi"));
        assertEquals(full, shortLang);
    }

    /// 纯语言码 th 反向/别名匹配到 th-TH
    @Test
    void shouldAliasThToThTh() {
        String full = messageSource.getMessage("pay.route.error.noMatch", null, Locale.forLanguageTag("th-TH"));
        String shortLang = messageSource.getMessage("pay.route.error.noMatch", null, Locale.forLanguageTag("th"));
        assertEquals(full, shortLang);
    }

    /// 纯语言码 ms 反向/别名匹配到 ms-MY
    @Test
    void shouldAliasMsToMsMy() {
        String full = messageSource.getMessage("pay.route.error.noMatch", null, Locale.forLanguageTag("ms-MY"));
        String shortLang = messageSource.getMessage("pay.route.error.noMatch", null, Locale.forLanguageTag("ms"));
        assertEquals(full, shortLang);
    }

    /// 命名占位符模板按原文读取: 不构造 MessageFormat(否则 {xxx} 会因参数名非数字而抛错)
    @Test
    void shouldReadRawTextWithNamedPlaceholders() {
        String raw = messageSource.findRawText("notify.message.template.complaintCreatedContent", Locale.CHINA);
        assertNotNull(raw);
        // 原文须保留命名占位符, 供站内消息渲染器替换
        assertEquals(true, raw.contains("{complaintNo}"));
        assertEquals(true, raw.contains("{tradeNo}"));
    }

    /// 英文模板按原文读取
    @Test
    void shouldReadRawTextInEnUs() {
        String raw = messageSource.findRawText("notify.message.template.complaintNearDeadlineContent",
                Locale.forLanguageTag("en-US"));
        assertNotNull(raw);
        assertEquals(true, raw.contains("{deadlineTime}"));
    }
}
