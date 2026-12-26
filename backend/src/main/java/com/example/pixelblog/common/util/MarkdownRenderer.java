package com.example.pixelblog.common.util;

import com.vladsch.flexmark.ext.autolink.AutolinkExtension;
import com.vladsch.flexmark.ext.gfm.strikethrough.StrikethroughExtension;
import com.vladsch.flexmark.ext.tables.TablesExtension;
import com.vladsch.flexmark.html.HtmlRenderer;
import com.vladsch.flexmark.parser.Parser;
import com.vladsch.flexmark.util.misc.Extension;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.safety.Cleaner;
import org.jsoup.safety.Safelist;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Markdown 渲染与安全清洗（服务端）
 * <ul>
 *   <li>flexmark 将 Markdown 渲染为 HTML（支持表格、删除线、自动链接）</li>
 *   <li>jsoup 白名单清洗：剥离 script / 事件属性 / javascript: 协议等 XSS 载荷</li>
 *   <li>链接统一补充 rel="noopener noreferrer"</li>
 *   <li>保留代码块 class="language-*"（前端 highlight.js 高亮依赖）与 /uploads/ 相对图片地址</li>
 * </ul>
 */
@Component
public class MarkdownRenderer {

    /** 仅用于解析相对路径（/uploads/...）的占位 baseUri，不会写入输出 */
    private static final String SANITIZE_BASE_URI = "https://pixel-blog.local/";

    /** 白名单：在 jsoup relaxed 基础上补充 hr/del/s 与 code 的 class（语言标记） */
    private static final Safelist SAFELIST = Safelist.relaxed()
            .addTags("hr", "del", "s")
            .addAttributes("code", "class")
            .addProtocols("a", "href", "http", "https", "mailto")
            .addProtocols("img", "src", "http", "https")
            .preserveRelativeLinks(true);

    private static final List<Extension> EXTENSIONS = List.of(
            TablesExtension.create(),
            StrikethroughExtension.create(),
            AutolinkExtension.create());

    private static final Parser PARSER = Parser.builder().extensions(EXTENSIONS).build();
    private static final HtmlRenderer RENDERER = HtmlRenderer.builder().extensions(EXTENSIONS).build();

    /**
     * Markdown -> 渲染并经白名单清洗后的安全 HTML（文章 content_html 落库用）
     */
    public String renderToSafeHtml(final String markdown) {
        if (markdown == null || markdown.isBlank()) {
            return "";
        }
        final String rawHtml = RENDERER.render(PARSER.parse(markdown));
        final Document dirty = Jsoup.parseBodyFragment(rawHtml, SANITIZE_BASE_URI);
        final Document clean = new Cleaner(SAFELIST).clean(dirty);
        clean.outputSettings().prettyPrint(false);
        clean.body().select("a[href]").forEach(link -> link.attr("rel", "noopener noreferrer"));
        return clean.body().html();
    }

    /**
     * Markdown -> 纯文本（自动生成摘要用）
     */
    public String toPlainText(final String markdown) {
        if (markdown == null || markdown.isBlank()) {
            return "";
        }
        return Jsoup.parse(renderToSafeHtml(markdown)).text();
    }
}
