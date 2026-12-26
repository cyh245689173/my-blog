# 像素风个人博客系统 — 实施文档

> 版本：v1.0 ｜ 日期：2026-12-26 ｜ 状态：待确认
> 开发方式：**最小可用（MVP）优先、按阶段交付**。每个阶段完成后可独立验收，确认后再进入下一阶段。
> 工作目录：仓库根目录 `my-blog/`（当前为空，全新初始化）

---

## 1. 项目概述

### 1.1 目标

实现一个**可运行、可部署**的像素风个人博客，包含前台展示与后台管理，前后端分离，Docker 一键部署。

### 1.2 MVP 范围（本期做）

| 端 | 功能 |
|---|---|
| 前台 | 首页文章列表（分页/搜索）、文章详情（Markdown 渲染 + 代码高亮）、分类页、标签页、归档页、评论提交与展示（需审核）、关于页、响应式布局 |
| 后台 | 管理员登录（JWT）、文章 CRUD、分类 CRUD、标签 CRUD、评论审核（通过/拒绝/删除）、站点设置、图片上传 |

### 1.3 本期不做（预留扩展点）

- 嵌套评论回复（MVP 评论平铺展示）
- 友链页、文章目录 TOC（可选加分项，见阶段 5）
- Redis 缓存 / 令牌黑名单（阶段 5 可选，非 MVP 主链路依赖）
- MinIO 存储（上传已做接口抽象，后续仅新增实现类）
- 用户注册、多管理员、文章修订历史、RSS、定时发布

---

## 2. 技术选型

### 2.1 后端

| 项 | 选型 | 版本 | 说明 |
|---|---|---|---|
| 语言 | Java | 21 | Records、Pattern Matching、`final` 习惯、虚拟线程可配 |
| 框架 | Spring Boot | 3.3.x | Web / Security / Validation starters |
| 构建 | Maven | 3.9+ | |
| 认证 | JJWT | 0.12.x | HS256，`Authorization: Bearer` |
| ORM | MyBatis-Plus | 3.5.7+（Boot3 专用 starter：`mybatis-plus-spring-boot3-starter`） | Lambda Wrapper + 少量 XML 复杂查询 |
| 数据库 | MySQL | 8.0 | utf8mb4，`Asia/Shanghai` |
| 迁移 | Flyway | 10.x（`flyway-core` + `flyway-mysql`） | 版本化 SQL 管理表结构与种子数据 |
| 接口文档 | Knife4j 4.5.0 + springdoc（**固定 2.3.0**） | `knife4j-openapi3-jakarta-spring-boot-starter` | 显式固定 `springdoc.version=2.3.0`：Knife4j 4.5.0 按 `getGroupConfigs(): List` 编译，springdoc 2.4.0+ 改为 `Set` 会 `NoSuchMethodError`。该组合已在 Boot 3.3.5 实测通过（`/doc.html`、`/v3/api-docs` 正常），不要随意升级 |
| Markdown | flexmark-java | 0.64.x | 服务端 `content_md` → HTML |
| HTML 清洗 | jsoup | 1.17+ | 服务端白名单消毒 `content_html`、清洗评论 |
| 工具 | Lombok | 最新稳定 | 禁止 `@SneakyThrows` |
| 缓存（可选） | Redis + spring-boot-starter-data-redis | 7 / Boot 管理 | 仅阶段 5 可选接入，MVP 不依赖 |
| 测试 | JUnit 5 + Mockito | Boot 管理 | 纯单元测试，`mvn test` 不依赖 MySQL |

### 2.2 前端

| 项 | 选型 | 版本 | 说明 |
|---|---|---|---|
| 框架 | Vue 3.4 + Vite 5 + TypeScript (strict) | TS 5.x、vue-tsc 2.x | `pnpm` 包管理 |
| 状态/路由/请求 | Pinia 2、Vue Router 4、Axios 1 | | |
| 样式 | Tailwind CSS 3.4 + PostCSS | | CSS 变量 + Tailwind 扩展 Token |
| Markdown | markdown-it 14 + highlight.js 11 + DOMPurify 3 | | 编辑器预览与前台渲染 |
| 字体 | `@fontsource/press-start-2p`、`@fontsource/silkscreen`（本地打包） | | 中文像素字体 Zpix 可选自托管；正文保证可读性 |
| 组件库 | **不使用 Element Plus** | | 全部自研像素组件（6 个基础 + 应用级组件） |
| 图标 | 内联 16×16 像素 SVG（`shape-rendering="crispEdges"`） | | 自绘，不引入图标库 |

### 2.3 部署

Docker / Docker Compose（mysql + backend + nginx，redis 为可选 profile）、Nginx（静态托管 + 反向代理）。

### 2.4 关键技术决策（请确认）

1. **不用 Element Plus**：像素风视觉完全自研，避免"覆盖组件库样式"的成本与不一致。
2. **文章 HTML 双保险**：保存时后端用 flexmark 渲染 + jsoup 白名单清洗写入 `content_html`；前台展示前再经 DOMPurify 清洗；后台编辑器预览用 markdown-it + highlight.js + DOMPurify。
3. **评论防 XSS**：后端入库前用 jsoup 清空所有标签（存纯文本），前端只用文本插值展示，绝不 `v-html`。
4. **JWT 无状态**：MVP 不依赖 Redis，登出 = 前端丢弃 token；Redis（黑名单 + 缓存）放阶段 5 可选。
5. **评论平铺**：不做嵌套回复，保持 MVP 简洁。
6. **统一返回结构**：按本项目约定使用 `{ code, message, data }`（`code=0` 成功），HTTP 状态码与语义对齐；不使用全局模板中的 `status/content` 字段命名。
7. **Service 规范**：实体型 Service 继承 MyBatis-Plus `IService<T>` / `ServiceImpl<M, T>`，事务只加在 Service；Controller 查询参数统一封装为 `XxxQueryDTO`（带 `@Valid`）。
8. **默认管理员**：Flyway `V2__seed_data.sql` 写入 `admin / admin123456`（BCrypt），README 提示首次部署后修改（改密接口为可选扩展）。
9. **分页约定**：`page` 从 1 开始，`size` 默认 10、上限 50。
10. **开发期跨域**：Vite dev server 代理 `/api` 与 `/uploads` 到 `localhost:8080`（同源）；后端仍配置 CORS 供独立部署场景。

---

## 3. 总体架构

```
浏览器
  │
  ▼
Nginx（生产） / Vite Dev Proxy（开发）
  ├── /              → 前端静态资源（Vue3 SPA，history 路由 fallback）
  ├── /api/**        → Spring Boot :8080
  │                      Security 过滤器链（JWT 解析 / 鉴权）
  │                        → Controller（路由、@Valid、RestResult 包装）
  │                        → Service（业务逻辑、@Transactional）
  │                        → Mapper（MyBatis-Plus）→ MySQL 8（Flyway 管理表结构）
  │                      Service → FileStorageService（Local 实现，可替换 MinIO）→ uploads/
  └── /uploads/**    → Spring Boot 静态映射 / 本地磁盘文件
```

分层与权限规则：

- Controller → Service → Mapper 严格分层；实体不直接出参，使用 Request DTO / Response VO。
- 角色：`ADMIN`、`VISITOR`；`/api/admin/**` 仅 `ADMIN` 可访问（无状态 + `ROLE_ADMIN`）。
- 统一响应、全局异常处理、参数校验（`@Valid`）、CORS 全局配置。

---

## 4. 目录结构

```
my-blog/
├── backend/
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/
│       ├── main/
│       │   ├── java/com/example/pixelblog/
│       │   │   ├── PixelBlogApplication.java
│       │   │   ├── common/
│       │   │   │   ├── result/        RestResult, ResultCode, PageResult
│       │   │   │   ├── exception/     BusinessException, GlobalExceptionHandler
│       │   │   │   └── util/          MarkdownRenderer(flexmark+jsoup), JwtUtil
│       │   │   ├── config/            SecurityConfig, MybatisPlusConfig, MybatisMetaObjectHandler,
│       │   │   │                      WebMvcConfig, OpenApiConfig, AppProperties(上传/CORS/JWT)
│       │   │   ├── security/          JwtService, JwtAuthenticationFilter,
│       │   │   │                      RestAuthenticationEntryPoint, RestAccessDeniedHandler
│       │   │   ├── controller/
│       │   │   │   ├── AuthController, ArticleController, CategoryController,
│       │   │   │   │   TagController, CommentController, SettingController, HealthController
│       │   │   │   └── admin/         AdminArticleController, AdminCategoryController,
│       │   │   │                      AdminTagController, AdminCommentController,
│       │   │   │                      AdminSettingController, AdminUploadController
│       │   │   ├── service/
│       │   │   │   ├── AuthService, ArticleService, CategoryService, TagService,
│       │   │   │   │   CommentService, SettingService, MediaService
│       │   │   │   ├── FileStorageService（接口） + impl/LocalFileStorageService
│       │   │   │   └── impl/          各 ServiceImpl
│       │   │   ├── mapper/            UserMapper, ArticleMapper, CategoryMapper, TagMapper,
│       │   │   │                      ArticleTagMapper, CommentMapper, SettingMapper, MediaMapper
│       │   │   ├── entity/            User, Article, Category, Tag, ArticleTag, Comment, Setting, Media
│       │   │   └── dto/
│       │   │       ├── request/       LoginRequest, PageQueryDTO, ArticleQueryDTO,
│       │   │       │                  AdminArticleQueryDTO, AdminCommentQueryDTO,
│       │   │       │                  ArticleSaveRequest, CategorySaveRequest, TagSaveRequest,
│       │   │       │                  CommentCreateRequest, CommentStatusRequest
│       │   │       └── response/      LoginResponse, UserVO, ArticleListVO, ArticleDetailVO,
│       │   │                          AdminArticleVO, ArchiveVO, CategoryVO, TagVO,
│       │   │                          CommentVO, UploadVO, PageResult（复用 common/result）
│       │   └── resources/
│       │       ├── application.yml
│       │       ├── db/migration/      V1__init_schema.sql, V2__seed_data.sql
│       │       └── mapper/            ArticleMapper.xml（归档/联表等复杂查询）
│       └── test/java/com/example/pixelblog/...
│                                      AuthServiceTest, ArticleServiceTest, CommentServiceTest,
│                                      MarkdownRendererTest, LocalFileStorageServiceTest ...
├── frontend/
│   ├── index.html, package.json, vite.config.ts, tsconfig.json, tsconfig.node.json,
│   │   tailwind.config.js, postcss.config.js, .env.development, .env.production, Dockerfile
│   └── src/
│       ├── main.ts, App.vue, env.d.ts
│       ├── api/                http.ts（Axios 实例+拦截器）, types.ts,
│       │                       auth.ts, article.ts, category.ts, tag.ts, comment.ts,
│       │                       setting.ts, admin.ts
│       ├── components/
│       │   ├── pixel/          PixelButton, PixelCard, PixelInput, PixelModal,
│       │   │                   PixelTag, PixelPagination
│       │   └──               AppHeader, AppFooter, ArticleCard, MarkdownView,
│       │                       CommentSection, PixelToast, PixelIcon, CoverUploader
│       ├── views/
│       │   ├── front/          HomeView, ArticleDetailView, CategoriesView, CategoryView,
│       │   │                   TagsView, TagView, ArchivesView, AboutView, NotFoundView
│       │   └── admin/          LoginView, AdminLayout, ArticleListView, ArticleEditView,
│       │                       CategoryManageView, TagManageView, CommentManageView, SettingView
│       ├── stores/             auth.ts, settings.ts
│       ├── router/             index.ts（路由 + 守卫）
│       ├── utils/              markdown.ts（markdown-it+hljs+DOMPurify）, format.ts
│       └── styles/             pixel.css（CSS 变量 + 基础层）, main.css
├── deploy/
│   └── nginx/default.conf
├── docker-compose.yml
├── .env.example
├── docs/IMPLEMENTATION_PLAN.md   ← 本文档
└── README.md
```

---

## 5. 数据库设计

约定：snake_case；主键 `BIGINT`（MyBatis-Plus `ASSIGN_ID` 雪花）；`created_at` / `updated_at` 由 `MetaObjectHandler` 自动填充；逻辑删除 `deleted TINYINT DEFAULT 0`（`@TableLogic`）；InnoDB + utf8mb4。

### 5.1 `users`

| 字段 | 类型 | 说明 |
|---|---|---|
| id | BIGINT PK | |
| username | VARCHAR(64) NOT NULL，UNIQUE | 登录名 |
| password | VARCHAR(100) NOT NULL | BCrypt 哈希 |
| nickname | VARCHAR(64) | 昵称 |
| email | VARCHAR(128) | |
| role | VARCHAR(16) NOT NULL DEFAULT 'VISITOR' | `ADMIN` / `VISITOR` |
| avatar | VARCHAR(500) | 可空 |
| created_at / updated_at | DATETIME NOT NULL | |

> `VISITOR` 为未来注册体系预留，MVP 不开放注册接口。

### 5.2 `articles`

| 字段 | 类型 | 说明 |
|---|---|---|
| id | BIGINT PK | |
| title | VARCHAR(200) NOT NULL | |
| slug | VARCHAR(200) NOT NULL，UNIQUE | `^[a-z0-9]+(-[a-z0-9]+)*$` |
| summary | VARCHAR(500) | 为空时由正文自动截取前 160 字 |
| content_md | LONGTEXT NOT NULL | Markdown 原文 |
| content_html | LONGTEXT NOT NULL | flexmark 渲染 + jsoup 清洗后的 HTML |
| cover | VARCHAR(500) | 封面 URL（可为 `/uploads/...`） |
| category_id | BIGINT NULL | |
| status | VARCHAR(16) NOT NULL DEFAULT 'DRAFT' | `DRAFT` / `PUBLISHED` |
| published_at | DATETIME NULL | 发布时为空则取当前时间 |
| view_count | INT NOT NULL DEFAULT 0 | 访问详情自增 |
| created_at / updated_at | DATETIME NOT NULL | |
| deleted | TINYINT NOT NULL DEFAULT 0 | 逻辑删除 |

索引：`uk_slug(slug)`、`idx_status_published(status, published_at)`、`idx_category(category_id)`、`idx_deleted(deleted)`。

### 5.3 `categories`

`id`、`name VARCHAR(64) UNIQUE NOT NULL`、`slug VARCHAR(64) UNIQUE NOT NULL`、`description VARCHAR(255)`、`sort INT DEFAULT 0`、`created_at`、`updated_at`。

### 5.4 `tags`

`id`、`name VARCHAR(64) UNIQUE NOT NULL`、`slug VARCHAR(64) UNIQUE NOT NULL`、`created_at`、`updated_at`。

### 5.5 `article_tags`

`id BIGINT PK`、`article_id BIGINT NOT NULL`、`tag_id BIGINT NOT NULL`；`UNIQUE uk_article_tag(article_id, tag_id)`、`idx_tag(tag_id)`。
由 ArticleService 在事务内维护（先删后插）。

### 5.6 `comments`

| 字段 | 类型 | 说明 |
|---|---|---|
| id | BIGINT PK | |
| article_id | BIGINT NOT NULL | |
| nickname | VARCHAR(64) NOT NULL | ≤32 字符 |
| email | VARCHAR(128) NOT NULL | 不对外展示 |
| content | VARCHAR(1000) NOT NULL | **纯文本**（入库前 jsoup 清空所有标签） |
| status | VARCHAR(16) NOT NULL DEFAULT 'PENDING' | `PENDING` / `APPROVED` / `REJECTED` |
| created_at | DATETIME NOT NULL | |
| deleted | TINYINT NOT NULL DEFAULT 0 | 逻辑删除 |

索引：`idx_article_status(article_id, status, created_at)`、`idx_status_created(status, created_at)`。

### 5.7 `settings`（键值表）

`setting_key VARCHAR(64) PK`、`setting_value TEXT`、`description VARCHAR(255)`、`updated_at DATETIME`。

白名单键（API 与库中一致使用 camelCase 字符串）：
`siteName`、`siteSubtitle`、`siteDescription`（SEO 描述）、`siteKeywords`、`icp`、`footerText`、`aboutMd`（关于页 Markdown）。

### 5.8 `media`

`id`、`original_name VARCHAR(255)`、`file_name VARCHAR(255)`（UUID 存储名）、`url VARCHAR(500)`、`size BIGINT`、`mime_type VARCHAR(100)`、`created_at`；`idx_created(created_at)`。

### 5.9 Flyway 迁移规划

| 文件 | 内容 |
|---|---|
| `V1__init_schema.sql` | 上述 8 张表 + 索引 |
| `V2__seed_data.sql` | 默认管理员（admin / admin123456 的 BCrypt）、默认站点设置、示例分类/标签、1 篇欢迎示例文章（保证全新部署即有内容可看） |

Flyway 配置：`locations=classpath:db/migration`，`clean` 禁用。

---

## 6. API 设计

### 6.1 通用约定

- 前缀 `/api`；JSON（上传为 `multipart/form-data`）；UTF-8。
- 认证：`Authorization: Bearer <token>`。
- 统一响应：`{ "code": 0, "message": "ok", "data": ... }`。
- 分页响应：`data: { list: [], total, page, size }`。
- 时间：ISO-8601（`yyyy-MM-dd'T'HH:mm:ss`，GMT+8）。
- 分页参数：`page`（默认 1）、`size`（默认 10，最大 50）。
- 查询参数统一用 QueryDTO 接收并 `@Valid` 校验。

### 6.2 错误码

| code | HTTP | 含义 |
|---|---|---|
| 0 | 200 | 成功 |
| 40000 | 400 | 参数校验失败（message 含字段错误） |
| 40100 | 401 | 未登录 / token 缺失、无效或过期 |
| 40300 | 403 | 无权限（非 ADMIN 访问后台） |
| 40400 | 404 | 资源不存在（含草稿文章按 slug 访问） |
| 40900 | 409 | 资源冲突（slug / 分类名 / 标签名重复、分类下仍有文章等） |
| 41300 | 413 | 上传文件超出大小限制（5MB） |
| 41500 | 415 | 不支持的上传文件类型 |
| 50000 | 500 | 服务器内部错误 |

### 6.3 公开接口

| Method | Path | 说明 |
|---|---|---|
| POST | `/api/auth/login` | 入参 `{username, password}` → `{token, tokenType, expiresIn, user:{id,username,nickname,role}}` |
| GET | `/api/auth/me` | 需登录；返回当前用户 |
| GET | `/api/articles` | 仅 `PUBLISHED`；查询 `page,size,keyword,category(分类slug),tag(标签slug)`；返回分页列表项 `{id,title,slug,summary,cover,category,tags,publishedAt,viewCount}` |
| GET | `/api/articles/{slug}` | 详情：含 `contentHtml,contentMd?`（只出 `contentHtml`）、`category`、`tags`、`publishedAt`、`viewCount`（访问时自增）；草稿/不存在 → 40400 |
| GET | `/api/articles/archives` | `[{year, count, articles:[{id,title,slug,publishedAt}]}]`，年与文章均倒序 |
| GET | `/api/categories` | `[{id,name,slug,description,articleCount}]` |
| GET | `/api/tags` | `[{id,name,slug,articleCount}]` |
| GET | `/api/comments` | 查询 `articleId,page,size`；仅 `APPROVED`，`created_at DESC`，返回 `{id,nickname,content,createdAt}`（不回传 email） |
| POST | `/api/comments` | 入参 `{articleId,nickname,email,content}`；校验文章已发布；清洗为纯文本入库，状态 `PENDING`；返回成功 + message "评论已提交，待审核通过后展示" |
| GET | `/api/settings` | 公开设置（白名单 7 个键） |
| GET | `/api/health` | 探活 `{status:"UP"}` |
| GET | `/uploads/**` | 上传文件静态访问（Spring 静态映射；生产由 Nginx 反代到后端） |
| GET | `/doc.html`、`/v3/api-docs` | Knife4j 接口文档（生产可通过配置关闭） |

评论提交示例：

```json
// POST /api/comments
{ "articleId": 1001, "nickname": "玩家一号", "email": "a@b.com", "content": "写得好！" }

// 成功响应
{ "code": 0, "message": "评论已提交，待审核通过后展示", "data": null }
```

### 6.4 后台接口（`/api/admin/**`，仅 ADMIN）

文章：

| Method | Path | 说明 |
|---|---|---|
| GET | `/api/admin/articles` | 查询 `page,size,keyword,status,categoryId`；含草稿；列表项 `{id,title,slug,status,cover,category,tags,publishedAt,viewCount,createdAt,updatedAt}` |
| GET | `/api/admin/articles/{id}` | 编辑回显：`{id,title,slug,summary,contentMd,cover,categoryId,tagIds,status,publishedAt,createdAt,updatedAt}` |
| POST | `/api/admin/articles` | 入参 `ArticleSaveRequest {title*, slug*, summary, contentMd*, cover, categoryId, tagIds[], status, publishedAt}`；校验 slug 正则与唯一；`PUBLISHED` 且 `publishedAt` 为空则取当前时间；渲染并清洗 `content_html`；事务内维护 `article_tags` |
| PUT | `/api/admin/articles/{id}` | 同上；已发布文章未传 `publishedAt` 时保留原值 |
| DELETE | `/api/admin/articles/{id}` | 逻辑删除 |

分类 / 标签：

| Method | Path | 说明 |
|---|---|---|
| GET | `/api/admin/categories` | 全部（含 articleCount） |
| POST | `/api/admin/categories` | `{name*, slug*, description, sort}` |
| PUT | `/api/admin/categories/{id}` | |
| DELETE | `/api/admin/categories/{id}` | 分类下仍有文章 → 40900，提示先移动文章 |
| GET | `/api/admin/tags` | 全部（含 articleCount） |
| POST | `/api/admin/tags` | `{name*, slug*}` |
| PUT | `/api/admin/tags/{id}` | |
| DELETE | `/api/admin/tags/{id}` | 同时清理 `article_tags` 关联 |

评论：

| Method | Path | 说明 |
|---|---|---|
| GET | `/api/admin/comments` | 查询 `page,size,status,articleId`；列表项含 `articleTitle` |
| PUT | `/api/admin/comments/{id}/status` | 入参 `{status: "APPROVED"\|"REJECTED"}`；状态流转校验（PENDING → 通过/拒绝；通过 ↔ 拒绝可互转） |
| DELETE | `/api/admin/comments/{id}` | 逻辑删除 |

设置与上传：

| Method | Path | 说明 |
|---|---|---|
| GET | `/api/admin/settings` | 返回全部白名单键值 `{siteName: "...", ...}` |
| PUT | `/api/admin/settings` | 部分更新（仅提交的键 upsert；未知键 → 40000） |
| POST | `/api/admin/upload` | `multipart` 字段 `file`；限制：png/jpg/jpeg/webp/gif、≤5MB、图片可解码校验；UUID 重命名、按 `yyyy/MM` 目录存储；写 `media` 表；返回 `{url, fileName, originalName, size, mimeType}` |
| GET | `/api/admin/media` | 已上传文件分页列表（便于选图，轻量实现） |

### 6.5 权限矩阵

| 路径 | 匿名 | VISITOR | ADMIN |
|---|---|---|---|
| `POST /api/auth/login`、`GET /api/articles/**`、`GET /api/categories`、`GET /api/tags`、`GET/POST /api/comments`、`GET /api/settings`、`GET /uploads/**`、`/api/health`、文档 | ✅ | ✅ | ✅ |
| `GET /api/auth/me` | ❌ 401 | ✅ | ✅ |
| `/api/admin/**` | ❌ 401 | ❌ 403 | ✅ |

### 6.6 响应示例

```json
// 成功（文章详情，节选）
{
  "code": 0, "message": "ok",
  "data": {
    "id": 1001, "title": "Hello Pixel World", "slug": "hello-pixel-world",
    "summary": "第一篇文章", "cover": "/uploads/2026/12/xxx.png",
    "contentHtml": "<h2>标题</h2><p>...</p>",
    "category": { "id": 1, "name": "随笔", "slug": "essay" },
    "tags": [{ "id": 1, "name": "Java", "slug": "java" }],
    "publishedAt": "2026-12-26T10:00:00", "viewCount": 42
  }
}

// 失败（未登录）
{ "code": 40100, "message": "未登录或登录已过期", "data": null }

// 失败（参数校验）
{ "code": 40000, "message": "title: 标题不能为空; slug: 格式不合法", "data": null }
```

---

## 7. 安全设计

| 风险 | 措施 |
|---|---|
| 密码泄露 | BCrypt（cost 10）；password 字段永不进任何 VO；登录失败统一提示"用户名或密码错误" |
| 伪造令牌 | HS256，secret 由环境变量 `JWT_SECRET` 注入（≥32 字节）；claims：`sub=userId`、`username`、`role`、`exp`（默认 24h 可配）；过滤器解析 → 查用户 → 注入 `ROLE_*`；非法/过期统一 401 JSON |
| 越权 | `/api/admin/**` → `hasRole('ADMIN')`；匿名/访客分别由 `AuthenticationEntryPoint` / `AccessDeniedHandler` 输出 40100 / 40300 |
| CSRF | 无状态 Bearer API，Security 关闭 CSRF 与 Session |
| XSS（文章） | 后端：flexmark 渲染 + jsoup 白名单（保留标题/段落/列表/表格/引用/代码块 `class="language-*"`/链接/图片；剥离 script、事件属性、`javascript:` 协议；链接补 `rel="noopener noreferrer"`）；前端：DOMPurify 二次清洗后才 `v-html` |
| XSS（评论） | 后端 jsoup 清空全部标签存纯文本；前端文本插值展示 |
| SQL 注入 | Lambda Wrapper + `#{}`；禁止 `${}`（仅动态表名等特殊场景才允许） |
| 上传攻击 | 扩展名白名单 + Content-Type 校验 + 图片解码校验；UUID 重命名（不信任原始文件名，防路径穿越）；≤5MB；存储目录位于应用外部（`app.upload.dir`），不映射执行；随机名无脚本执行面 |
| CORS | `app.cors.allowed-origins` 白名单（默认 `http://localhost:5173`），允许 `Authorization` 头，方法限定 GET/POST/PUT/DELETE/OPTIONS |
| 敏感暴露 | email 不出现在公开接口；生产可关闭 Knife4j（`knife4j.enable=false`）；日志不打印密码与 token |
| 输入校验 | 所有 DTO `@Valid` + Bean Validation；slug 正则；长度上限；文件大小上限 |

---

## 8. 像素风设计规范

### 8.1 设计 Token（`styles/pixel.css`）

```css
:root {
  /* 需求指定 Token */
  --pixel-bg: #0f0f1a;
  --pixel-surface: #1f1f2e;
  --pixel-text: #f8f8f2;
  --pixel-primary: #ffcc00;
  --pixel-accent: #ff4d6d;
  --pixel-border: #ffffff;

  /* 扩展 Token */
  --pixel-muted: #b8b8c8;        /* 次级文字，与 --pixel-bg 对比度 ≈ 9.7:1 */
  --pixel-success: #4fd67a;
  --pixel-shadow: #000000;
  --pixel-font-display: 'Press Start 2P', 'Silkscreen', 'Zpix', monospace;
  --pixel-font-body: 'Zpix', 'Microsoft YaHei', ui-monospace, 'Courier New', monospace;
  --pixel-grid: 8px;
}
```

**对比度规则**：`primary`/`accent` 等亮色填充上使用深色文字 `#0f0f1a`（黄底对比度 > 12:1，红底 ≈ 5.4:1，均达标）；深色底上使用 `--pixel-text` / `--pixel-muted`。

### 8.2 硬性视觉规则

- 边框：2px（常规）/ 4px（弹窗、强调容器）实线；**圆角一律为 0**（全局 reset `border-radius: 0`）。
- 阴影：仅硬阴影 `box-shadow: 4px 4px 0 var(--pixel-shadow)`（小元素 2px 2px 0）。
- **禁用**：渐变、模糊（含 backdrop-filter 模糊）、柔和阴影、大圆角。
- 按钮按压：`:active { transform: translate(2px, 2px); box-shadow: 2px 2px 0 var(--pixel-shadow); }`。
- 图片：`image-rendering: pixelated`。
- 动效：只允许 `steps()`（如 `transition: transform 120ms steps(2, end)`，时长 ≤160ms）；禁用长缓动过渡。
- 网格：间距只用 8 的倍数（8/16/24/32/48/64px）；正文列宽 720px，容器最大 1200px。
- 焦点：`:focus-visible { outline: 2px solid var(--pixel-primary); outline-offset: 2px; }`。
- 字体：标题/品牌/按钮/标签用像素字体；**中文长正文用可读等宽栈**（16px / 行高 1.8），避免大段像素中文字体影响可读性（Zpix 为可选自托管字体，带授权说明）。
- 图标：16×16 / 32×32 内联 SVG，`shape-rendering="crispEdges"`，配色只用 Token 色。

### 8.3 像素基础组件（`src/components/pixel/`）

| 组件 | 关键 Props / Emits | 要点 |
|---|---|---|
| PixelButton | `variant(primary\|accent\|ghost\|danger)`、`size`、`loading`、`disabled`、`block`；`@click` | 2px 边框 + 硬阴影；active 位移 2px |
| PixelCard | `title?`、`hoverable`；slots: `default/header/footer` | 2px 边框 + 4px 硬阴影；hover 时位移反馈 |
| PixelInput | `v-model`、`label?`、`error?`、`as(text\|textarea)`、`rows`、`placeholder`、`maxlength` | 2px 边框；focus 黄色边框；错误信息红色 |
| PixelModal | `v-model:open`、`title?`、`width?`、`closable`；slots: `default/footer` | 4px 边框；遮罩用半透明纯色（无模糊）；ESC 与遮罩点击关闭；基础焦点管理 + `aria-modal` |
| PixelTag | `active`、`clickable`、`removable`、`variant`；`@click`、`@remove` | 2px 边框标签；可点击态反色 |
| PixelPagination | `v-model:page`、`total`、`size`；`@change` | 上一页/页码/下一页，禁用态清晰 |

应用级组件（非 pixel 目录）：`AppHeader`、`AppFooter`、`ArticleCard`、`MarkdownView`、`CommentSection`、`PixelToast`（轻提示）、`PixelIcon`、`CoverUploader`。

### 8.4 布局与响应式

- 断点：`sm 640 / md 768 / lg 1024 / xl 1280`，移动优先。
- 前台：顶部导航（像素 Logo + 菜单 + 搜索入口）→ 内容区 max-w 1200px → 页脚（站点信息 + 备案号）。
- 文章详情：正文 720px；移动端单列。
- 后台：左侧固定侧边栏 240px + 内容区；窄屏侧边栏折叠为顶部抽屉；表格窄屏横向滚动。
- 路由清单：
  - 前台：`/`、`/article/:slug`、`/categories`、`/category/:slug`、`/tags`、`/tag/:slug`、`/archives`、`/about`、`404`
  - 后台：`/admin/login`、`/admin`（重定向文章管理）、`/admin/articles`、`/admin/articles/new`、`/admin/articles/:id/edit`、`/admin/categories`、`/admin/tags`、`/admin/comments`、`/admin/settings`
  - `/category/:slug` 与 `/tag/:slug` 复用同一文章列表组件（按筛选条件复用）。

---

## 9. 分阶段实施计划（MVP）

| 阶段 | 主题 | 交付概要 | 完成标志 |
|---|---|---|---|
| 0 | 脚手架与基础设施 | 前后端骨架、数据库 8 表、统一返回/异常/CORS、像素样式基线与 4 个基础组件、docker-compose(mysql) | 前后端可启动、Flyway 成功、`/api/health` 通 |
| 1 | 鉴权与后台登录 | Spring Security + JWT、登录/me 接口、登录页、Pinia auth store、Axios 拦截器、路由守卫、AdminLayout 骨架 | 登录 → 访问后台接口 → 401/403/200 链路全通 |
| 2 | 内容核心（最大阶段） | 分类/标签/文章 后台 CRUD + 前台列表/详情/分类/标签/归档 + Markdown 安全渲染 + 剩余像素组件 | 发文 → 前台可见；筛选/分页/搜索/归档正确；XSS 被清洗 |
| 3 | 评论与审核 | 评论提交/公开列表/后台审核（通过/拒绝/删除） | 提交 → 审核 → 展示闭环；恶意脚本无效 |
| 4 | 设置、上传、关于页 | 站点设置读写与全局注入、文件上传（存储抽象）、关于页、封面接入 | 设置生效；非法上传被拒；关于页渲染正确 |
| 5 | 测试、部署与打磨 | Service 单测补齐、`mvn test/package`、`pnpm build`、Docker 全栈 + Nginx、README、响应式与可访问性走查 | 全新环境 `docker compose up -d --build` 全站可用 |

### 阶段 0：项目脚手架与基础设施

**范围**
- 后端：`pom.xml`、启动类、`application.yml`（数据源走环境变量、MyBatis-Plus、Flyway、multipart 5MB、Jackson 时区、Knife4j、`app.*` 自定义配置）；`RestResult / ResultCode / PageResult / BusinessException / GlobalExceptionHandler / MetaObjectHandler`；`MybatisPlusConfig`（分页插件、逻辑删除）、`WebMvcConfig`（`/uploads/**` 静态映射）、`CorsConfig`、`OpenApiConfig`；`HealthController`；Flyway `V1__init_schema.sql` + `V2__seed_data.sql`。
- 前端：Vite + Vue3 + TS strict 初始化；Tailwind + `pixel.css`（Token、reset、字体、硬阴影/焦点工具类）；`App.vue` 布局骨架 + 占位路由；`api/http.ts`（Axios 实例）；像素组件 `PixelButton / PixelCard / PixelInput / PixelTag`；Vite dev 代理 `/api`、`/uploads`。
- 部署：`docker-compose.yml`（mysql 8 + healthcheck + 数据卷）、`.env.example`、README 初稿。

**验收**
- `docker compose up -d mysql` 后 `mvn spring-boot:run` 启动成功，Flyway 执行 V1/V2 无报错，8 张表与种子数据存在。
- `GET /api/health` 返回 `{code:0,...}`；`/doc.html`（Knife4j）可访问。
- `pnpm dev` 打开可见像素风骨架页面；`mvn -q compile`、`pnpm build` 通过。

### 阶段 1：鉴权（Security + JWT）与后台登录

**范围**
- 后端：`User` 实体/Mapper；`SecurityConfig`（无状态、白名单、`/api/admin/**` hasRole ADMIN、401/403 统一 JSON、BCrypt）；`JwtService`、`JwtAuthenticationFilter`、`RestAuthenticationEntryPoint`、`RestAccessDeniedHandler`；`AuthController`（`POST /api/auth/login`、`GET /api/auth/me`）；临时 `GET /api/admin/ping` 用于验证链路。
- 前端：`PixelModal`；`LoginView`；`stores/auth.ts`（token + user，localStorage 持久化）；Axios 请求拦截器（附带 Bearer）与响应拦截器（401 → 清理并跳登录；统一错误 toast）；路由守卫（`meta.requiresAdmin`）；`AdminLayout` 侧边栏骨架 + 占位页。
- 测试：`AuthServiceTest`、`JwtServiceTest`（密码错误、token 过期/篡改）。

**验收**
- `admin / admin123456` 登录成功返回 token；错误密码返回 `40100`（统一结构）。
- 无 token 访问 `/api/admin/ping` → `40100`；带有效 token → 200；伪造/过期 token → `40100`。
- 非 ADMIN 角色访问后台 → `40300`（单测覆盖）。
- 刷新页面登录态保持；登出后跳转登录页。

### 阶段 2：内容核心（分类/标签/文章 + 前台展示 + 像素组件）

**范围**
- 后端：`Category / Tag / Article / ArticleTag` 实体与 Mapper（含 `ArticleMapper.xml` 归档/联表查询）；`MarkdownRenderer`（flexmark 渲染 + jsoup 白名单清洗）；`CategoryService`、`TagService`（CRUD、唯一校验、删除保护）；`ArticleService`（创建/更新事务内维护标签、slug 校验、状态与发布时间、摘要截断、内容渲染、逻辑删除、前台筛选分页、slug 详情 + view_count 自增、归档聚合）；对应公开与后台 Controller。
- 前端：`PixelPagination`、`PixelToast`、`PixelIcon`；`ArticleCard`、`MarkdownView`（展示 `contentHtml` 前 DOMPurify）、`utils/markdown.ts`（markdown-it + highlight.js + DOMPurify，预览用）；前台 `HomeView`（列表+搜索+分页）、`ArticleDetailView`、`CategoriesView`、`CategoryView`、`TagsView`、`TagView`、`ArchivesView`、`NotFoundView`；后台 `ArticleListView`、`ArticleEditView`（表单 + Markdown 预览；封面上传先用 URL 输入占位，阶段 4 接入上传）、`CategoryManageView`、`TagManageView`。
- 测试：`ArticleServiceTest`（slug 冲突、发布/草稿、发布时间逻辑、摘要截断、标签绑定）、`CategoryServiceTest`、`MarkdownRendererTest`（XSS 用例）。

**验收**
- 后台新建并发布文章 → 前台首页可见；草稿不出现且按 slug 访问返回 `40400`。
- 关键词搜索、分类/标签筛选、分页、归档页结果正确。
- XSS 用例（`<script>alert(1)</script>`、`<img onerror=...>`、`javascript:` 链接）→ 返回的 `contentHtml` 无脚本、无事件属性；代码块高亮正常。
- slug 重复 → `40900`；详情页 `view_count` 递增。

### 阶段 3：评论与审核

**范围**
- 后端：`Comment` 实体/Mapper；`CommentService`（创建：文章必须已发布、字段校验、jsoup 清空标签、默认 PENDING；公开查询仅 APPROVED；后台分页筛选、状态流转校验、逻辑删除）；公开与后台 Controller。
- 前端：文章详情内 `CommentSection`（列表 + 提交表单：昵称/邮箱/内容，提交成功提示"待审核"）；后台 `CommentManageView`（状态筛选、通过/拒绝/删除、分页、`PixelModal` 确认删除）。
- 测试：`CommentServiceTest`（XSS 清洗、状态流转、仅展示已通过）。

**验收**
- 提交评论 → 前台不显示 → 后台审核通过 → 前台显示；拒绝/删除后不显示。
- 含 HTML/script 的评论入库为纯文本，前台无任何脚本执行；分页筛选正常。

### 阶段 4：站点设置、媒体上传、关于页

**范围**
- 后端：`SettingService`（白名单读取、批量 upsert）、`/api/settings` 与 `/api/admin/settings`；`FileStorageService` 接口 + `LocalFileStorageService`（UUID 命名、`yyyy/MM` 子目录、返回 `/uploads/...` URL、越界与类型校验）；`Media` 实体/Mapper；`/api/admin/upload`、`/api/admin/media`。
- 前端：`stores/settings.ts`（站点信息注入 header/footer/`document.title`）；`SettingView`（7 个键的表单，关于页用 Markdown 预览）；`CoverUploader`（上传→回填 URL→预览）接入文章编辑页；`AboutView`（渲染 `aboutMd` 经 DOMPurify）。
- 测试：`SettingServiceTest`、`LocalFileStorageServiceTest`（重命名、扩展名拒绝、大小拒绝）。

**验收**
- 修改站点名/备案号 → 前台 header/footer 刷新后生效；关于页正确渲染。
- 上传 png 成功并可在编辑器与前台使用；`.exe/.jsp/.html` → `41500`；>5MB → `41300`；返回 URL 可在 `/uploads/**` 访问。

### 阶段 5：测试补全、部署与打磨

**范围**
- 后端：补齐 Service 单测；`mvn test`、`mvn package` 通过；dev/prod 配置分离（生产可关 Knife4j）；日志规范检查。
- 前端：`pnpm build`（含 `vue-tsc` 严格检查）通过；375 / 768 / 1280 响应式走查；可访问性（键盘可达、focus-visible、对比度、modal aria）；动效 steps 检查。
- 部署：`backend/Dockerfile`、`frontend/Dockerfile`（node 构建 → nginx:alpine）、`docker-compose.yml` 全栈（mysql + backend + nginx，redis 为 profile 可选）、`deploy/nginx/default.conf`（SPA fallback、`/api` 与 `/uploads` 反代、gzip、静态缓存、`client_max_body_size 6m`、安全响应头）、`.env.example`、README（本地开发 / Docker 部署 / 默认账号 / 常见问题）。
- 可选加分项（视时间）：Redis（登出黑名单 + settings/categories 缓存，profile 启用）、文章 TOC、友链页。

**验收**
- 全新环境 `docker compose up -d --build` 后访问 `http://localhost` 全站可用；重启后数据（MySQL 卷、uploads 卷）保留。
- `mvn test`、`mvn package`、`pnpm build` 全部通过；README 步骤可复现。

---

## 10. 部署与配置

### 10.1 环境变量（`.env.example`）

| 变量 | 说明 |
|---|---|
| `MYSQL_DATABASE` / `MYSQL_USER` / `MYSQL_PASSWORD` / `MYSQL_ROOT_PASSWORD` | MySQL 容器初始化 |
| `JWT_SECRET` | JWT 签名密钥（≥32 字节，必改） |
| `APP_UPLOAD_DIR` | 上传目录（容器内 `/data/uploads`，挂载卷） |
| `APP_CORS_ALLOWED_ORIGINS` | 允许的跨域来源（逗号分隔） |
| `REDIS_*`（可选） | 仅启用 redis profile 时使用 |

### 10.2 `application.yml` 关键配置（概要）

- `server.port: 8080`
- 数据源：`${SPRING_DATASOURCE_URL}` 等环境变量注入，JDBC `serverTimezone=Asia/Shanghai`
- `spring.servlet.multipart`：`max-file-size: 5MB`、`max-request-size: 6MB`
- `spring.flyway`：`enabled: true`、`locations: classpath:db/migration`
- `mybatis-plus`：`logic-delete-field: deleted`、`map-underscore-to-camel-case: true`、`id-type: assign_id`、分页插件
- `jackson`：`date-format: yyyy-MM-dd'T'HH:mm:ss`、`time-zone: GMT+8`
- `knife4j.enable` + `springdoc` 路径配置
- 自定义：`app.jwt.secret`、`app.jwt.expiration`（默认 86400s）、`app.upload.dir`、`app.upload.url-prefix: /uploads`、`app.cors.allowed-origins`、`app.redis.enabled`（默认 false）

### 10.3 Docker Compose 服务

| 服务 | 镜像/构建 | 说明 |
|---|---|---|
| `mysql` | mysql:8.0 | 环境变量初始化库与账号；healthcheck；卷 `mysql-data` |
| `backend` | build `./backend`（多阶段，eclipse-temurin:21-jre） | `depends_on: mysql (healthy)`；卷 `uploads:/data/uploads`；环境变量注入 |
| `nginx` | build `./frontend`（node:20 构建 → nginx:alpine + `deploy/nginx/default.conf`） | `ports 80:80`；`depends_on: backend` |
| `redis`（可选） | redis:7-alpine，`profiles: ["redis"]` | 默认不启动 |

### 10.4 Nginx 要点（`deploy/nginx/default.conf`）

- `location /` → `try_files $uri $uri/ /index.html;`（SPA 路由 fallback）
- `location /api/`、`location /uploads/` → `proxy_pass http://backend:8080;`（保留原始 URI，不重写）
- `gzip on`（js/css/json/svg）；`assets` 带 hash 长缓存
- `client_max_body_size 6m`
- 安全响应头：`X-Content-Type-Options: nosniff`、`X-Frame-Options: SAMEORIGIN`、`Referrer-Policy: strict-origin-when-cross-origin`

### 10.5 本地开发启动（README 摘要）

1. `docker compose up -d mysql`（起数据库）
2. `cd backend && mvn spring-boot:run`（8080，Flyway 自动建表）
3. `cd frontend && pnpm install && pnpm dev`（5173，代理 `/api`、`/uploads` 到 8080）
4. 访问 `http://localhost:5173`；后台 `/admin/login`（`admin / admin123456`）
5. 接口文档 `http://localhost:8080/doc.html`

---

## 11. 测试策略

- **后端**：JUnit 5 + Mockito 纯单元测试（Mock Mapper，不加载 Spring 上下文、不依赖 MySQL），保证 `mvn test` 在任何环境通过。重点覆盖：鉴权、文章业务规则、Markdown/评论清洗、上传校验、设置白名单。可选 `@WebMvcTest` 切片验证 401/403 安全规则。
- **前端**：`vue-tsc --noEmit`（strict）+ `pnpm build`；可选 Vitest 测 `utils/markdown.ts`。
- **手工验收**：各阶段验收清单逐项勾选；另加 XSS 冒烟、越权冒烟、响应式走查。

---

## 12. 后续可选扩展

Redis（令牌黑名单 + 缓存）、MinIO 存储实现、嵌套评论与邮件通知、文章 TOC/阅读进度、友链页、RSS/sitemap、管理员改密与多用户、图片压缩与缩略图。
