package com.example.pixelblog.controller;

import com.example.pixelblog.common.constant.SettingKeys;
import com.example.pixelblog.common.exception.BusinessException;
import com.example.pixelblog.common.result.ResultCode;
import com.example.pixelblog.dto.response.FeedArticleVO;
import com.example.pixelblog.dto.response.TagBriefVO;
import com.example.pixelblog.service.ArticleService;
import com.example.pixelblog.service.CategoryService;
import com.example.pixelblog.service.MomentService;
import com.example.pixelblog.service.SettingService;
import com.example.pixelblog.service.TagService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 内容分发与机器可读入口（GEO）：RSS、Sitemap、robots.txt、llms.txt、文章 Markdown 与公开 JSON API
 * <p>全部为只读公开端点，供订阅器、搜索引擎与 AI Agent 使用；CORS 对只读 GET 全量开放（见 CorsConfig）</p>
 */
@Tag(name = "内容分发")
@RestController
@RequiredArgsConstructor
public class FeedController {

    private static final ZoneId ZONE = ZoneId.of("Asia/Shanghai");
    private static final DateTimeFormatter RFC_1123 = DateTimeFormatter.RFC_1123_DATE_TIME;
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final int LLMS_SUMMARY_MAX = 80;

    private final ArticleService articleService;
    private final MomentService momentService;
    private final CategoryService categoryService;
    private final TagService tagService;
    private final SettingService settingService;
    private final ObjectMapper objectMapper;

    // ==================== RSS 2.0（全文） ====================

    @Operation(summary = "RSS 2.0 全文订阅源")
    @GetMapping(value = "/rss.xml", produces = "application/rss+xml;charset=UTF-8")
    public String rss(final HttpServletRequest request) {
        final Map<String, String> settings = settingService.getSettings();
        final String base = baseUrl(request, settings);
        final StringBuilder sb = new StringBuilder(4096);
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append("<rss version=\"2.0\" xmlns:atom=\"http://www.w3.org/2005/Atom\" ")
                .append("xmlns:content=\"http://purl.org/rss/1.0/modules/content/\">\n");
        sb.append("  <channel>\n");
        sb.append("    <title>").append(escapeXml(settings.get(SettingKeys.SITE_NAME))).append("</title>\n");
        sb.append("    <link>").append(escapeXml(base + "/")).append("</link>\n");
        sb.append("    <description>").append(escapeXml(siteDescription(settings))).append("</description>\n");
        sb.append("    <language>zh-CN</language>\n");
        sb.append("    <lastBuildDate>").append(ZonedDateTime.now(ZONE).format(RFC_1123)).append("</lastBuildDate>\n");
        sb.append("    <atom:link href=\"").append(escapeXml(base + "/rss.xml"))
                .append("\" rel=\"self\" type=\"application/rss+xml\"/>\n");
        for (final FeedArticleVO article : articleService.listFeedArticles()) {
            final String link = base + "/article/" + article.getSlug();
            sb.append("    <item>\n");
            sb.append("      <title>").append(escapeXml(article.getTitle())).append("</title>\n");
            sb.append("      <link>").append(escapeXml(link)).append("</link>\n");
            sb.append("      <guid isPermaLink=\"true\">").append(escapeXml(link)).append("</guid>\n");
            if (article.getPublishedAt() != null) {
                sb.append("      <pubDate>")
                        .append(article.getPublishedAt().atZone(ZONE).format(RFC_1123))
                        .append("</pubDate>\n");
            }
            sb.append("      <description>").append(escapeXml(nullToEmpty(article.getSummary())))
                    .append("</description>\n");
            sb.append("      <content:encoded><![CDATA[").append(safeCdata(article.getContentHtml()))
                    .append("]]></content:encoded>\n");
            sb.append("    </item>\n");
        }
        sb.append("  </channel>\n</rss>\n");
        return sb.toString();
    }

    // ==================== sitemap.xml ====================

    @Operation(summary = "站点地图")
    @GetMapping(value = "/sitemap.xml", produces = "application/xml;charset=UTF-8")
    public String sitemap(final HttpServletRequest request) {
        final Map<String, String> settings = settingService.getSettings();
        final String base = baseUrl(request, settings);
        final StringBuilder sb = new StringBuilder(2048);
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append("<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">\n");
        for (final String path : List.of("/", "/categories", "/tags", "/archives", "/moments", "/about")) {
            sb.append("  <url><loc>").append(escapeXml(base + path)).append("</loc></url>\n");
        }
        for (final FeedArticleVO article : articleService.listFeedArticles()) {
            sb.append("  <url><loc>").append(escapeXml(base + "/article/" + article.getSlug())).append("</loc>");
            final LocalDateTime lastmod = article.getUpdatedAt() != null
                    ? article.getUpdatedAt() : article.getPublishedAt();
            if (lastmod != null) {
                sb.append("<lastmod>").append(lastmod.format(DATE_TIME)).append("+08:00</lastmod>");
            }
            sb.append("</url>\n");
        }
        sb.append("</urlset>\n");
        return sb.toString();
    }

    // ==================== robots.txt ====================

    @Operation(summary = "robots.txt")
    @GetMapping(value = "/robots.txt", produces = MediaType.TEXT_PLAIN_VALUE)
    public String robots(final HttpServletRequest request) {
        final Map<String, String> settings = settingService.getSettings();
        final String base = baseUrl(request, settings);
        return "User-agent: *\n"
                + "Allow: /\n"
                + "Disallow: /admin\n"
                + "Disallow: /api/admin\n"
                + "Sitemap: " + base + "/sitemap.xml\n";
    }

    // ==================== llms.txt ====================

    @Operation(summary = "llms.txt：面向 LLM 的站点导航索引")
    @GetMapping(value = "/llms.txt", produces = MediaType.TEXT_PLAIN_VALUE)
    public String llmsTxt(final HttpServletRequest request) {
        final Map<String, String> settings = settingService.getSettings();
        final String base = baseUrl(request, settings);
        final List<FeedArticleVO> articles = articleService.listFeedArticles();
        final StringBuilder sb = new StringBuilder(4096);
        sb.append("# ").append(settings.get(SettingKeys.SITE_NAME)).append("\n\n");
        sb.append("> ").append(siteDescription(settings)).append("\n\n");
        sb.append("## 站点页面\n");
        sb.append("- [首页](").append(base).append("/): 文章列表与搜索\n");
        sb.append("- [文章列表 (Markdown)](").append(base).append("/posts.md): 全部文章的 Markdown 索引\n");
        sb.append("- [朋友圈](").append(base).append("/moments): 生活动态与照片\n");
        sb.append("- [归档](").append(base).append("/archives): 按年份归档\n");
        sb.append("- [关于](").append(base).append("/about): 关于本站\n\n");
        sb.append("## 机器可读接口\n");
        sb.append("- [API 目录](").append(base).append("/api/index.json): 公开内容 API 的端点与数量说明\n");
        sb.append("- [文章元数据 JSON](").append(base).append("/api/posts.json): 全部已发布文章的元数据\n");
        sb.append("- [全量文章 JSON Lines](").append(base).append("/api/posts.jsonl): 每行一篇文章（含 Markdown 正文）\n");
        sb.append("- [RSS](").append(base).append("/rss.xml): RSS 2.0 全文订阅源\n");
        sb.append("- [Sitemap](").append(base).append("/sitemap.xml): 站点地图\n");
        sb.append("- [OpenAPI](").append(base).append("/openapi.json): 公开内容 API 的 OpenAPI 描述\n");
        sb.append("- 单篇文章 Markdown: `").append(base).append("/api/articles/{slug}.md`\n\n");
        sb.append("## 文章\n");
        for (final FeedArticleVO article : articles) {
            sb.append("- [").append(article.getTitle()).append("](")
                    .append(base).append("/article/").append(article.getSlug()).append(")");
            if (StringUtils.hasText(article.getSummary())) {
                sb.append(": ").append(firstChars(article.getSummary().replaceAll("\\s+", " "), LLMS_SUMMARY_MAX));
            }
            sb.append("\n  - Markdown: ").append(base).append("/api/articles/").append(article.getSlug()).append(".md\n");
        }
        return sb.toString();
    }

    // ==================== llms-full.txt ====================

    @Operation(summary = "llms-full.txt：全站内容（Markdown）")
    @GetMapping(value = "/llms-full.txt", produces = MediaType.TEXT_PLAIN_VALUE)
    public String llmsFullTxt(final HttpServletRequest request) {
        final Map<String, String> settings = settingService.getSettings();
        final String base = baseUrl(request, settings);
        final List<FeedArticleVO> articles = articleService.listFeedArticles();
        final StringBuilder sb = new StringBuilder(16384);
        sb.append("# ").append(settings.get(SettingKeys.SITE_NAME)).append(" 全站内容\n\n");
        sb.append("> ").append(siteDescription(settings)).append("\n\n");
        sb.append("生成时间：").append(LocalDateTime.now().format(DATE_TIME))
                .append(" · 共 ").append(articles.size()).append(" 篇文章\n\n");
        final String about = settings.get(SettingKeys.ABOUT_MD);
        if (StringUtils.hasText(about)) {
            sb.append("## 关于本站\n\n").append(about.trim()).append("\n\n");
        }
        for (final FeedArticleVO article : articles) {
            sb.append("---\n\n# ").append(article.getTitle()).append("\n\n");
            sb.append("- URL: ").append(base).append("/article/").append(article.getSlug()).append("\n");
            sb.append("- Markdown: ").append(base).append("/api/articles/").append(article.getSlug())
                    .append(".md\n");
            if (article.getPublishedAt() != null) {
                sb.append("- 发布于: ").append(article.getPublishedAt().format(DATE_TIME)).append("\n");
            }
            if (article.getCategory() != null) {
                sb.append("- 分类: ").append(article.getCategory().getName()).append("\n");
            }
            if (!article.getTags().isEmpty()) {
                sb.append("- 标签: ")
                        .append(String.join(", ", article.getTags().stream().map(TagBriefVO::getName).toList()))
                        .append("\n");
            }
            sb.append("\n").append(article.getContentMd().trim()).append("\n\n");
        }
        return sb.toString();
    }

    // ==================== posts.md（文章列表 Markdown） ====================

    @Operation(summary = "posts.md：文章列表的 Markdown 索引")
    @GetMapping(value = "/posts.md", produces = "text/markdown;charset=UTF-8")
    public String postsMd(final HttpServletRequest request) {
        final Map<String, String> settings = settingService.getSettings();
        final String base = baseUrl(request, settings);
        final List<FeedArticleVO> articles = articleService.listFeedArticles();
        final StringBuilder sb = new StringBuilder(4096);
        sb.append("# ").append(settings.get(SettingKeys.SITE_NAME)).append(" 文章列表\n\n");
        sb.append("共 ").append(articles.size()).append(" 篇，按发布时间倒序。\n\n");
        for (final FeedArticleVO article : articles) {
            sb.append("- [").append(article.getTitle()).append("](")
                    .append(base).append("/article/").append(article.getSlug()).append(") — ");
            if (article.getPublishedAt() != null) {
                sb.append(article.getPublishedAt().format(DATE)).append(" · ");
            }
            if (StringUtils.hasText(article.getSummary())) {
                sb.append(article.getSummary().replaceAll("\\s+", " ")).append(" ");
            }
            sb.append("（[Markdown](").append(base).append("/api/articles/")
                    .append(article.getSlug()).append(".md)）\n");
        }
        return sb.toString();
    }

    // ==================== 公开 JSON API ====================

    @Operation(summary = "文章元数据 JSON（机器可读）")
    @GetMapping(value = "/api/posts.json", produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> postsJson(final HttpServletRequest request) {
        final Map<String, String> settings = settingService.getSettings();
        final String base = baseUrl(request, settings);
        final List<Map<String, Object>> posts = articleService.listFeedArticles().stream()
                .map(article -> postMeta(article, base)).toList();
        final Map<String, Object> result = new LinkedHashMap<>();
        result.put("site", siteMeta(settings, base));
        result.put("total", posts.size());
        result.put("posts", posts);
        return result;
    }

    @Operation(summary = "全量文章 JSON Lines（每行一篇，含 Markdown 正文）")
    @GetMapping(value = "/api/posts.jsonl", produces = "application/x-ndjson;charset=UTF-8")
    public String postsJsonl(final HttpServletRequest request) {
        final Map<String, String> settings = settingService.getSettings();
        final String base = baseUrl(request, settings);
        final StringBuilder sb = new StringBuilder(16384);
        for (final FeedArticleVO article : articleService.listFeedArticles()) {
            final Map<String, Object> line = postMeta(article, base);
            line.put("contentMd", article.getContentMd());
            sb.append(toJson(line)).append('\n');
        }
        return sb.toString();
    }

    @Operation(summary = "公开内容 API 目录（自描述）")
    @GetMapping(value = "/api/index.json", produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> index(final HttpServletRequest request) {
        final Map<String, String> settings = settingService.getSettings();
        final String base = baseUrl(request, settings);
        final Map<String, Object> result = new LinkedHashMap<>();
        result.put("name", "个人博客公开内容 API");
        result.put("description", "只读、无需密钥的公开内容端点，供订阅器、搜索引擎与 AI Agent 使用");
        result.put("version", "1.0");
        result.put("generatedAt", LocalDateTime.now().format(DATE_TIME));
        result.put("baseUrl", base);
        final Map<String, Object> counts = new LinkedHashMap<>();
        counts.put("articles", articleService.countPublished());
        counts.put("moments", momentService.count());
        counts.put("categories", categoryService.count());
        counts.put("tags", tagService.count());
        result.put("counts", counts);
        final List<Map<String, String>> endpoints = new ArrayList<>();
        endpoints.add(endpoint("GET", "/api/posts.json", "application/json",
                "全部已发布文章的元数据"));
        endpoints.add(endpoint("GET", "/api/posts.jsonl", "application/x-ndjson",
                "每行一篇已发布文章（含 Markdown 正文）"));
        endpoints.add(endpoint("GET", "/api/articles/{slug}.md", "text/markdown",
                "单篇文章的 Markdown 原文"));
        endpoints.add(endpoint("GET", "/posts.md", "text/markdown",
                "文章列表的 Markdown 索引"));
        endpoints.add(endpoint("GET", "/api/articles?keyword=&category=&tag=&page=&size=",
                "application/json", "文章列表（分页 / 搜索 / 筛选）"));
        endpoints.add(endpoint("GET", "/api/moments?page=&size=", "application/json", "朋友圈时间轴（分页）"));
        endpoints.add(endpoint("GET", "/rss.xml", "application/rss+xml", "RSS 2.0 全文订阅源"));
        endpoints.add(endpoint("GET", "/sitemap.xml", "application/xml", "站点地图"));
        endpoints.add(endpoint("GET", "/llms.txt", "text/plain", "LLM 站点导航索引"));
        endpoints.add(endpoint("GET", "/llms-full.txt", "text/plain", "全站内容（Markdown）"));
        endpoints.add(endpoint("GET", "/openapi.json", "application/json",
                "公开内容 API 的 OpenAPI 描述"));
        result.put("endpoints", endpoints);
        return result;
    }

    // ==================== 私有辅助 ====================

    private Map<String, Object> postMeta(final FeedArticleVO article, final String base) {
        final Map<String, Object> item = new LinkedHashMap<>();
        item.put("title", article.getTitle());
        item.put("slug", article.getSlug());
        item.put("url", base + "/article/" + article.getSlug());
        item.put("markdownUrl", base + "/api/articles/" + article.getSlug() + ".md");
        item.put("summary", article.getSummary());
        item.put("cover", article.getCover());
        item.put("category", article.getCategory() == null ? null : article.getCategory().getName());
        item.put("tags", article.getTags().stream().map(TagBriefVO::getName).toList());
        item.put("publishedAt", article.getPublishedAt() == null ? null : article.getPublishedAt().format(DATE_TIME));
        item.put("updatedAt", article.getUpdatedAt() == null ? null : article.getUpdatedAt().format(DATE_TIME));
        item.put("viewCount", article.getViewCount());
        item.put("wordCount", article.getWordCount());
        item.put("readingMinutes", article.getReadingMinutes());
        return item;
    }

    private Map<String, Object> siteMeta(final Map<String, String> settings, final String base) {
        final Map<String, Object> site = new LinkedHashMap<>();
        site.put("name", settings.get(SettingKeys.SITE_NAME));
        site.put("subtitle", settings.get(SettingKeys.SITE_SUBTITLE));
        site.put("description", siteDescription(settings));
        site.put("url", base);
        site.put("rss", base + "/rss.xml");
        site.put("sitemap", base + "/sitemap.xml");
        return site;
    }

    private Map<String, String> endpoint(final String method, final String path,
                                         final String contentType, final String description) {
        final Map<String, String> item = new LinkedHashMap<>();
        item.put("method", method);
        item.put("path", path);
        item.put("contentType", contentType);
        item.put("description", description);
        return item;
    }

    /**
     * 站点绝对地址：优先使用「站点设置 → siteUrl」，未配置时按当前请求还原（Nginx 后依赖 X-Forwarded-* 头）
     */
    private String baseUrl(final HttpServletRequest request, final Map<String, String> settings) {
        final String configured = settings.get(SettingKeys.SITE_URL);
        if (StringUtils.hasText(configured)) {
            return trimTrailingSlash(configured.trim());
        }
        final String scheme = request.getScheme();
        final String host = request.getServerName();
        final int port = request.getServerPort();
        final boolean defaultPort = ("http".equals(scheme) && port == 80)
                || ("https".equals(scheme) && port == 443);
        return scheme + "://" + host + (defaultPort ? "" : ":" + port);
    }

    private String siteDescription(final Map<String, String> settings) {
        final String description = settings.get(SettingKeys.SITE_DESCRIPTION);
        if (StringUtils.hasText(description)) {
            return description;
        }
        final String subtitle = settings.get(SettingKeys.SITE_SUBTITLE);
        return StringUtils.hasText(subtitle) ? subtitle : nullToEmpty(settings.get(SettingKeys.SITE_NAME));
    }

    private String trimTrailingSlash(final String value) {
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }

    private String nullToEmpty(final String value) {
        return value == null ? "" : value;
    }

    private String firstChars(final String value, final int maxLength) {
        if (value == null) {
            return "";
        }
        return value.length() <= maxLength ? value : value.substring(0, maxLength) + "…";
    }

    private String escapeXml(final String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }

    /** 防止 HTML 正文中的 "]]>" 提前闭合 CDATA */
    private String safeCdata(final String value) {
        if (value == null) {
            return "";
        }
        return value.replace("]]>", "]]]]><![CDATA[>");
    }

    private String toJson(final Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new BusinessException(ResultCode.INTERNAL_ERROR, "序列化失败");
        }
    }
}
