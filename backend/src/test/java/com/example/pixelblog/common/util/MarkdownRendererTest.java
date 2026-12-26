package com.example.pixelblog.common.util;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MarkdownRendererTest {

    private final MarkdownRenderer renderer = new MarkdownRenderer();

    @Test
    void renderToSafeHtml_withBasicMarkdown_shouldProduceExpectedStructure() {
        final String html = renderer.renderToSafeHtml("## 标题\n\n段落 **加粗**\n\n```java\nint a = 1;\n```");

        assertThat(html).contains("<h2>标题</h2>");
        assertThat(html).contains("<strong>加粗</strong>");
        assertThat(html).contains("<code class=\"language-java\">");
    }

    @Test
    void renderToSafeHtml_withScriptTag_shouldStripScript() {
        final String html = renderer.renderToSafeHtml("hello\n\n<script>alert('xss')</script>\n\nworld");

        assertThat(html).doesNotContain("<script");
        assertThat(html).doesNotContain("alert");
        assertThat(html).contains("hello");
        assertThat(html).contains("world");
    }

    @Test
    void renderToSafeHtml_withEventAttribute_shouldStripOnErrorButKeepUploadsImage() {
        final String html = renderer.renderToSafeHtml("<img src=\"/uploads/a.png\" onerror=\"alert(1)\">");

        assertThat(html).doesNotContain("onerror");
        assertThat(html).doesNotContain("alert");
        assertThat(html).contains("/uploads/a.png");
    }

    @Test
    void renderToSafeHtml_withJavascriptLink_shouldRemoveHref() {
        final String html = renderer.renderToSafeHtml("[click](javascript:alert(1))");

        assertThat(html).doesNotContain("javascript:");
        assertThat(html).contains("click");
    }

    @Test
    void renderToSafeHtml_withHttpLink_shouldKeepHrefAndAddRel() {
        final String html = renderer.renderToSafeHtml("[ok](https://example.com)");

        assertThat(html).contains("href=\"https://example.com\"");
        assertThat(html).contains("rel=\"noopener noreferrer\"");
    }

    @Test
    void renderToSafeHtml_withRelativeUploadImage_shouldKeepSrc() {
        final String html = renderer.renderToSafeHtml("![图](/uploads/2026/12/demo.png)");

        assertThat(html).contains("src=\"/uploads/2026/12/demo.png\"");
    }

    @Test
    void renderToSafeHtml_withBlank_shouldReturnEmpty() {
        assertThat(renderer.renderToSafeHtml(null)).isEmpty();
        assertThat(renderer.renderToSafeHtml("  ")).isEmpty();
    }

    @Test
    void toPlainText_shouldStripMarkdownSyntax() {
        final String text = renderer.toPlainText("## 标题\n\n这是**正文**，`code`。\n\n- 列表项");

        assertThat(text).contains("标题").contains("这是正文").contains("列表项");
        assertThat(text).doesNotContain("#");
        assertThat(text).doesNotContain("**");
    }
}
