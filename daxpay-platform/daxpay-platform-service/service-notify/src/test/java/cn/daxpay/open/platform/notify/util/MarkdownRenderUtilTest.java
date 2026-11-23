package cn.daxpay.open.platform.notify.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// # Markdown 渲染工具测试
///
/// 覆盖正常 Markdown 语法渲染、原始 HTML 转义与危险链接净化、GFM 表格扩展, 不启 Spring.
class MarkdownRenderUtilTest {

    @Test
    @DisplayName("加粗语法正常渲染为 strong 标签")
    void shouldRenderStrong() {
        String html = MarkdownRenderUtil.toHtml("**加粗**");
        assertTrue(html.contains("<strong>加粗</strong>"));
    }

    @Test
    @DisplayName("原始 HTML 被转义为文本, 不产出可执行 script 标签")
    void shouldEscapeRawHtml() {
        String html = MarkdownRenderUtil.toHtml("<script>alert(1)</script>");
        // 公告可由外部写入, 原始 HTML 必须转义, 否则 APP 的 mp-html 直接渲染会形成注入面
        assertFalse(html.contains("<script"), "输出不应包含可执行 script 标签");
        assertTrue(html.contains("&lt;script&gt;"), "script 标签应被转义为文本");
    }

    @Test
    @DisplayName("javascript 伪协议链接被净化")
    void shouldSanitizeDangerousUrl() {
        String html = MarkdownRenderUtil.toHtml("[点我](javascript:alert(1))");
        assertFalse(html.toLowerCase().contains("javascript:"), "输出不应保留 javascript 伪协议");
    }

    @Test
    @DisplayName("GFM 表格扩展仍可渲染")
    void shouldRenderTable() {
        String markdown = """
            | 名称 | 数量 |
            | --- | --- |
            | 苹果 | 3 |
            """;
        String html = MarkdownRenderUtil.toHtml(markdown);
        assertTrue(html.contains("<table>"));
        assertTrue(html.contains("<th>名称</th>"));
        assertTrue(html.contains("<td>苹果</td>"));
    }

    @Test
    @DisplayName("空或空白正文返回空串")
    void shouldReturnEmptyForBlankContent() {
        assertEquals("", MarkdownRenderUtil.toHtml(null));
        assertEquals("", MarkdownRenderUtil.toHtml("   "));
    }
}
