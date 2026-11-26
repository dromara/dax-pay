package cn.daxpay.open.platform.system.util;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.safety.Safelist;

/// # 用户协议内容 HTML 净化
///
/// 运营录入的协议正文(Markdown 源 + 前端渲染后的 HTML)在落库与对外读取前统一走 jsoup 白名单清洗:
/// - Markdown 源: 清洗其中的原始 HTML 片段, Markdown 语法文本原样保留
/// - 渲染后 HTML: 只保留常用排版标签, 去掉 script/iframe/表单/事件属性与 javascript: 等伪协议
///
/// 一处净化覆盖 H5 匿名协议页、Web 登录页与运营端预览等全部消费端。
public final class ProtocolContentSanitizer {

    /// 排版标签白名单(Safelist.relaxed 已覆盖标题/列表/表格/代码/图片/链接等常用标签);
    /// 额外放行 class(代码块/表格样式类), 不放行 style(避免样式注入)
    private static final Safelist SAFELIST = Safelist.relaxed()
            .addAttributes(":all", "class");

    /// 输出设置: 关闭格式化换行, 避免破坏 Markdown 文本的行结构
    private static final Document.OutputSettings OUTPUT_SETTINGS = new Document.OutputSettings()
            .prettyPrint(false);

    private ProtocolContentSanitizer() {
    }

    /// 净化 Markdown 源中的原始 HTML(保留 Markdown 语法文本)
    public static String sanitizeMarkdown(String markdown) {
        if (markdown == null || markdown.isBlank()) {
            return markdown;
        }
        return Jsoup.clean(markdown, "", SAFELIST, OUTPUT_SETTINGS);
    }

    /// 净化渲染后的 HTML
    public static String sanitizeHtml(String html) {
        if (html == null || html.isBlank()) {
            return html;
        }
        return Jsoup.clean(html, "", SAFELIST, OUTPUT_SETTINGS);
    }
}
