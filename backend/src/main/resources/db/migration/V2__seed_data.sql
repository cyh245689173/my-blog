-- =============================================================
-- V2: 种子数据（默认管理员、站点设置、示例分类/标签/文章）
-- 默认管理员账号：admin / admin123456（BCrypt 哈希），首次部署后请尽快修改密码
-- =============================================================

INSERT INTO `users` (`id`, `username`, `password`, `nickname`, `email`, `role`, `avatar`, `created_at`, `updated_at`)
VALUES (1, 'admin', '$2a$10$VYZd2UhPPFmW/hLMwLUmCeKYlg/FJPurCQR9CtafY8X1LaipLxq5K', '站长', 'admin@pixel.blog', 'ADMIN', NULL, NOW(), NOW());

INSERT INTO `settings` (`setting_key`, `setting_value`, `description`, `updated_at`) VALUES
('siteName', '像素博客', '站点名称', NOW()),
('siteSubtitle', '用 8-bit 记录世界', '站点副标题', NOW()),
('siteDescription', '一个像素风个人博客，记录技术、生活与游戏', 'SEO 描述', NOW()),
('siteKeywords', '博客,像素风,Java,Vue', 'SEO 关键词（逗号分隔）', NOW()),
('icp', '', 'ICP 备案号（留空则前台不展示）', NOW()),
('footerText', 'Powered by Pixel Blog', '页脚文案', NOW()),
('aboutMd', '# 关于本站\n\n这是一个运行在 8-bit 世界里的个人博客。\n\n- 技术栈：Java 21 + Spring Boot 3 + Vue 3\n- 视觉：8-bit 像素风，硬边、网格与硬阴影\n', '关于页 Markdown 内容', NOW());

INSERT INTO `categories` (`id`, `name`, `slug`, `description`, `sort`, `created_at`, `updated_at`) VALUES
(1, '随笔', 'essay', '日常随笔与思考', 1, NOW(), NOW()),
(2, '技术', 'tech', '技术笔记与折腾记录', 2, NOW(), NOW());

INSERT INTO `tags` (`id`, `name`, `slug`, `created_at`, `updated_at`) VALUES
(1, 'Java', 'java', NOW(), NOW()),
(2, 'Vue', 'vue', NOW(), NOW()),
(3, '像素风', 'pixel-art', NOW(), NOW());

INSERT INTO `articles` (`id`, `title`, `slug`, `summary`, `content_md`, `content_html`, `cover`, `category_id`, `status`, `published_at`, `view_count`, `created_at`, `updated_at`, `deleted`) VALUES
(1001, 'Hello Pixel World', 'hello-pixel-world', '欢迎来到像素博客：第一篇文章，介绍本站的技术栈与像素风设计。', '## 欢迎来到像素博客

这是一篇由数据库迁移自动生成的示例文章，用于验证前台展示流程。

- 后端：Java 21 + Spring Boot 3 + MyBatis-Plus + MySQL 8
- 前端：Vue 3 + Vite + TypeScript + Tailwind CSS
- 风格：8-bit 像素风

```java
public class HelloPixel {
    public static void main(String[] args) {
        System.out.println("Hello, Pixel World!");
    }
}
```

> 在后台编辑或删除这篇示例文章，开始你的像素博客之旅吧。', '<h2>欢迎来到像素博客</h2>
<p>这是一篇由数据库迁移自动生成的示例文章，用于验证前台展示流程。</p>
<ul>
<li>后端：Java 21 + Spring Boot 3 + MyBatis-Plus + MySQL 8</li>
<li>前端：Vue 3 + Vite + TypeScript + Tailwind CSS</li>
<li>风格：8-bit 像素风</li>
</ul>
<pre><code class="language-java">public class HelloPixel {
    public static void main(String[] args) {
        System.out.println("Hello, Pixel World!");
    }
}
</code></pre>
<blockquote>
<p>在后台编辑或删除这篇示例文章，开始你的像素博客之旅吧。</p>
</blockquote>', NULL, 1, 'PUBLISHED', NOW(), 0, NOW(), NOW(), 0);

INSERT INTO `article_tags` (`id`, `article_id`, `tag_id`) VALUES
(1, 1001, 1),
(2, 1001, 2),
(3, 1001, 3);
