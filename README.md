# 个人博客系统（Poetize 风格）

个人博客系统：前台阅读 + 后台管理。后端 Java 21 / Spring Boot 3.3，前端 Vue 3.4 / Vite 5 / TypeScript。

> 视觉风格：**浅色文艺风**，对齐 `poetize-ui` 的设计语言二次实现（透明吸顶导航、Hero 横幅 + 波浪、左右分栏首页、交替图文卡片、渐变页脚、文章详情封面头等）。
> 说明：poetize-ui 原项目为 Vue 2 + Element UI（AGPL 协议），无法直接移植代码，本项目在其配色 / 布局 / 组件形态基础上用 Vue 3 + TS 重新实现；早期像素风设计（`docs/IMPLEMENTATION_PLAN.md` 中的设计规范）已被本主题替换。

> 实施文档与分阶段计划见 [docs/IMPLEMENTATION_PLAN.md](docs/IMPLEMENTATION_PLAN.md)
>
> **当前进度：全部阶段已完成**（阶段 3 评论按需跳过；阶段 5 部署与收尾已完成）

## 技术栈

| 端 | 技术 |
|---|---|
| 后端 | Java 21、Spring Boot 3.3.5、MyBatis-Plus 3.5.7、MySQL 8、Flyway 10、Knife4j 4.5（固定 springdoc 2.3.0）、Lombok |
| 前端 | Vue 3.4、Vite 5、TypeScript（strict）、Pinia、Vue Router、Axios、Tailwind CSS 3.4、Vitest + jsdom、自研基础组件（Poetize 风格） |
| 部署 | Docker Compose（MySQL + 后端 + Nginx，Redis 为可选 profile）、Nginx、多阶段 Dockerfile |

## 目录结构

```
my-blog/
├── backend/            Spring Boot 后端（包名 com.example.pixelblog）+ Dockerfile
├── frontend/           Vue3 前端（pnpm）+ Dockerfile
├── deploy/nginx/       Nginx 配置（default.conf）
├── docs/               实施文档
├── docker-compose.yml  全栈编排（mysql + backend + nginx；redis 可选 profile）
├── .dockerignore
├── .env.example
└── README.md
```

## 快速开始（本地开发）

前置要求：JDK 21、Maven 3.9+、Node 20+、pnpm 9+、Docker（或本机 MySQL 8）。

### 1. 启动 MySQL

```bash
docker compose up -d mysql
```

默认库 `pixel_blog`，账号 `pixel / pixel123456`（可用根目录 `.env` 覆盖，见 `.env.example`）。

### 2. 启动后端

```bash
cd backend
mvn spring-boot:run
```

- 启动时 Flyway 自动执行 `V1__init_schema.sql`（8 张表）、`V2__seed_data.sql`（默认管理员、站点设置、示例分类/标签/文章）、`V3__create_photos.sql`（照片墙表）与 `V4__convert_photos_to_moments.sql`（照片墙迁移为朋友圈 `moments` 表）
- 健康检查：<http://localhost:8080/api/health>
- 接口文档（Knife4j）：<http://localhost:8080/doc.html>

### 3. 启动前端

```bash
cd frontend
pnpm install
pnpm dev
```

访问 <http://localhost:5173>（已配置代理：`/api`、`/uploads` → `localhost:8080`）。后台入口：<http://localhost:5173/admin/login>。

### 默认账号

| 用户名 | 密码 | 角色 | 说明 |
|---|---|---|---|
| `admin` | `admin123456` | ADMIN | 由 Flyway 种子数据创建，**首次部署后请在后台右上角「修改密码」** |

## Docker 部署（生产）

前置：安装 Docker 与 Docker Compose v2（无需本机安装 JDK / Node / MySQL）。

### 1. 准备环境变量

```bash
cp .env.example .env
```

至少修改 `.env` 中的：

| 变量 | 说明 |
|---|---|
| `JWT_SECRET` | JWT 签名密钥（≥32 字节，**务必改成随机长字符串**） |
| `MYSQL_PASSWORD` / `MYSQL_ROOT_PASSWORD` | 数据库密码 |
| `HTTP_PORT` | Nginx 对外端口，默认 `80` |
| `MAVEN_MIRROR_URL` / `NPM_REGISTRY` | 构建镜像用的依赖源（默认阿里云 + npmmirror；海外网络可改为官方源或传空） |

### 2. 构建并启动全部服务

```bash
docker compose up -d --build
```

启动顺序：`mysql`（健康检查通过后）→ `backend`（Flyway 自动建表 + 种子数据）→ `nginx`（静态站点 + `/api`、`/uploads` 反代）。

访问 <http://localhost>（或 `.env` 中的 `HTTP_PORT`）。

### 3. 首次登录

`admin / admin123456` → 登录后点击顶部 **修改密码**（修改成功后会自动退出，需用新密码重新登录）。

### 4. 常用运维命令

| 命令 | 说明 |
|---|---|
| `docker compose ps` | 查看服务状态 |
| `docker compose logs -f backend` | 跟踪后端日志 |
| `docker compose up -d --build` | 更新代码后重新构建并重启 |
| `docker compose down` | 停止并移除容器（**数据卷保留**） |
| `docker compose down -v` | 连同数据卷删除（⚠️ 清空数据库与上传文件） |

### 5. 数据持久化

两个命名卷：`mysql-data`（数据库数据）、`uploads`（上传图片，容器内 `/data/uploads`，经 `/uploads/**` 访问）。

### 6. 生产安全说明

- Docker 部署默认 `KNIFE4J_ENABLE=false`：`/doc.html` 与 `/v3/api-docs` 均关闭（需临时查看时在 `.env` 加 `KNIFE4J_ENABLE=true` 后重启 backend）
- `.env` 不入库（已在 `.gitignore`）；`JWT_SECRET` 必须替换
- 可选 Redis（为后续缓存 / 令牌黑名单预留，当前未接入业务）：`docker compose --profile redis up -d redis`

## 阶段 0 验证清单

以下项目已在本机验证通过（JDK 21.0.5、Maven 3.9.9、Node 24 / pnpm 10.12、MySQL 8.0.41 临时实例）：

- [x] `mvn test` 通过（5 个用例）
- [x] `mvn package` 通过（产出 `target/pixel-blog-backend-0.1.0.jar`）
- [x] `pnpm build` 通过（`vue-tsc` 严格类型检查 + Vite 构建）
- [x] 连接 MySQL 启动：Flyway V1/V2 执行成功，8 张业务表 + `flyway_schema_history`，种子数据就绪（示例文章 1 篇、admin 用户）
- [x] `GET /api/health` → `{"code":0,"message":"ok","data":{"status":"UP"}}`
- [x] `GET /doc.html`、`GET /v3/api-docs` 可访问（Knife4j + springdoc 2.3.0）
- [x] 统一错误结构：未知路径 40400、方法不支持 405、CORS 白名单预检通过 / 非白名单 403
- [ ] `pnpm dev` 浏览器视觉效果（构建与类型检查已通过，页面效果请在本机浏览器确认）

## 阶段 1 验证清单

已在本机验证通过（2026-12-26）：

- [x] `mvn test`：22 个用例全部通过（RestResult 5 / JwtService 5 / AuthService 5 / SecurityIntegration 7）
- [x] `pnpm build`（vue-tsc 严格检查 + Vite 构建）通过
- [x] `POST /api/auth/login`：正确凭据 → HS256 token + user（id 为字符串防精度丢失）；错误密码 → 401 / 40100「用户名或密码错误」；空密码 → 400 / 40000
- [x] `GET /api/auth/me`：带 token 返回当前用户；无 token → 401 / 40100
- [x] `GET /api/admin/ping`：ADMIN → 200；VISITOR → 403 / 40300；无 token / 伪造 token → 401 / 40100
- [x] Security 开启后 `/doc.html`、`/v3/api-docs` 仍可匿名访问；CORS 白名单预检 200 / 非白名单 403
- [ ] 浏览器体验：`/admin/login` 登录 → 控制台 → 刷新保持登录 → 点击"测试管理员接口" → 退出登录（请在本机确认，默认账号 admin / admin123456）

## 阶段 2 验证清单

已在本机验证通过（2026-12-26）：

- [x] `mvn test`：**57 个用例全部通过**（新增 MarkdownRenderer 8 / ArticleService 17 / CategoryService 7 / TagService 3）
- [x] `pnpm build`（vue-tsc 严格检查 + Vite 构建）通过
- [x] 前台列表 / 关键词搜索 / 分类 slug / 标签 slug 筛选 / 分页（无命中返回空页）
- [x] 文章详情：`contentHtml` 含标题与 `class="language-java"` 代码块；两次访问 `viewCount` 1 → 2
- [x] 归档按年分组（年与文章倒序）；分类、标签列表含已发布文章计数
- [x] 后台：创建含 `<script>` / `onerror` / `javascript:` 载荷的草稿 → 入库 HTML 全部剥离（保留 `/uploads/` 图片与代码块）；草稿前台 40400 且列表不可见
- [x] PUT 发布（不传 publishedAt 自动取当前时间）→ 前台可见；分类 / 标签筛选随之变化
- [x] slug 冲突（含已逻辑删除的记录）→ 409 / 40900；非法 slug / 无效标签 → 400 / 40000
- [x] 分类 CRUD + 删除保护（分类下有文章 → 409 / 40900）；标签 CRUD（删除时清理关联）
- [x] 逻辑删除文章后前台 / 后台详情均 40400，slug 不可复用
- [ ] 浏览器体验：首页列表 → 文章详情（代码高亮）→ 分类 / 标签 / 归档 → 后台文章 / 分类 / 标签管理（请在本机确认）

## 阶段 4 验证清单

已在本机验证通过（2026-12-26）：

- [x] `mvn test`：**74 个用例全部通过**（新增 SettingService 7 / LocalFileStorageService 10）
- [x] `pnpm build`（vue-tsc 严格检查 + Vite 构建）通过
- [x] `GET /api/settings` 匿名返回白名单 7 键；`PUT /api/admin/settings` 部分更新（其余键不变）；未知键 / 超长值 → 400 / 40000；未登录 → 401
- [x] 上传真实 png → 返回 `/uploads/yyyy/MM/<uuid>.png`，后端与 Vite 代理均可访问（`image/png`）
- [x] 伪 png 内容 / `.html` / `.exe` → 415 / 41500；6MB 文件 → 413 / 41300；缺 `file` 字段 → 400 / 40000；未登录 → 401
- [x] `GET /api/admin/media` 分页列表包含已上传记录
- [x] 文件存储抽象 `FileStorageService` + 本地实现（UUID 重命名、`yyyy/MM` 目录、路径越界保护），后续可替换 MinIO
- [ ] 浏览器体验：后台「站点设置」改站点名 / 备案号 → 前台页头页脚与关于页即时生效；文章编辑页上传封面（请在本机确认）

## 阶段 5（P0 收尾）验证清单

已在本机验证通过（2026-12-26）：

- [x] `mvn test`：**78 个用例全部通过**（新增改密 4 例；安全切片测试改用 `GET /api/admin/settings` 作为受保护端点）
- [x] `pnpm build`（vue-tsc 严格检查 + Vite 构建）通过
- [x] 修改密码 `PUT /api/auth/password`：未登录 401；原密码错误 400「原密码不正确」；新密码 <8 位 400「新密码长度需为 8-64 位」；新旧相同 400；成功后旧密码 401、新密码可登录（运行时实测后已改回 `admin123456`）
- [x] `KNIFE4J_ENABLE=false`：`/doc.html`、`/v3/api-docs`、`/webjars/**` 均 401，业务接口正常；默认（true）时文档 200
- [x] 临时接口 `/api/admin/ping` 已移除（404）；SecurityConfig 移除 comments 冗余白名单
- [x] 部署产物：`backend/Dockerfile`、`frontend/Dockerfile`、`docker-compose.yml`（mysql + backend + nginx，redis 为可选 profile）、`deploy/nginx/default.conf`、`.dockerignore`×2、`.env.example`、README 部署章节
- [x] 静态校验：`nginx -t` 通过（临时把上游 `backend` 替换为 127.0.0.1 后验证 `test is successful`）；`docker-compose.yml` 经 js-yaml 解析结构正确
- [ ] Docker 构建实测：本机未安装 Docker，`docker compose up -d --build` 需在有 Docker 的环境执行

## 迭代记录（P1 / P2）

阶段 5 之后按需补齐的体验优化（已实测）：

**P1**
- [x] 详情页：代码块「复制」按钮（非安全上下文有回退）；封面加载失败自动回退渐变；**上一篇 / 下一篇**（后端 `ArticleDetailVO.prev/next`）
- [x] 搜索纳入正文：`keyword` 同时匹配 标题 / 摘要 / 正文 Markdown 原文
- [x] 后台文章列表：新增**分类筛选**下拉
- [x] 编辑页**未保存离开提醒**：路由离开弹确认框 + 浏览器刷新/关闭 `beforeunload` 拦截；保存成功后正常离开

**P2**
- [x] 文章详情**目录 TOC**：自动抓取 h2/h3 生成锚点（大屏右侧吸顶目录、小屏可折叠）
- [x] **媒体库页面**（`/admin/media`：上传 / 复制地址 / 删除，删除同时移除磁盘文件）+ 上传组件支持「从媒体库选择」
- [x] 站点设置新增「外观」：**首页横幅背景图**、**登录页背景图**、**博主头像**（白名单扩为 11 键，留空用默认渐变 / 站点名首字）
- [x] 前端单测：Vitest + jsdom（`format` / `markdown` 共 12 个用例，`pnpm test`）

### P3（对标 tw93.fun：内容分发 / 机器可读 / 朋友圈）

**内容分发与机器可读端点**（全部只读公开、无需密钥；只读 GET 端点 CORS 对任意来源开放）：

| 端点 | 说明 |
|---|---|
| `GET /rss.xml` | RSS 2.0 全文订阅源 |
| `GET /sitemap.xml`、`GET /robots.txt` | 站点地图与爬虫规则（robots 内声明 Sitemap） |
| `GET /llms.txt`、`GET /llms-full.txt` | 面向 LLM 的站点导航索引 / 全站 Markdown 内容 |
| `GET /posts.md` | 文章列表的 Markdown 索引 |
| `GET /api/articles/{slug}.md` | 单篇文章 Markdown 原文 |
| `GET /api/posts.json` | 全部已发布文章元数据（含字数 / 阅读时长） |
| `GET /api/posts.jsonl` | 每行一篇文章（含 `contentMd`） |
| `GET /api/index.json` | 公开 API 自描述目录（端点表 + 数量统计） |
| `GET /openapi.json` | 公开内容 API 的 OpenAPI 3.0 描述（静态资源） |
| `GET /api/moments?page=&size=` | 朋友圈时间轴（分页，时间倒序） |

- 站点设置新增 `siteUrl`（可选）：配置后 RSS / Sitemap / llms 等使用其作为绝对链接前缀，留空按访问域名自动生成（Nginx 后依赖 `X-Forwarded-*`：已开启 `server.forward-headers-strategy: framework` 并在 Nginx 中透传）
- 部署配套：`deploy/nginx/default.conf` 增加上述根路径的反代；`vite.config.ts` 开发代理同步加入

**朋友圈（对标 tw93 weekly「存自己的照片」升级而来）**
- 新表 `moments`（Flyway `V4__convert_photos_to_moments.sql`，自动迁移旧照片数据并删除 `photos` 表）：文字内容（≤2000）、位置、图片地址数组（JSON，最多 9 张）；文字与图片至少一项
- 后台「朋友圈管理」（`/admin/moments`）：发布 / 编辑 / 删除动态（多图上传或从媒体库多选、文字、位置），列表分页
- 前台「朋友圈」页（`/moments`，旧 `/photos` 自动重定向）：垂直时间轴（圆点 + 连线，相对时间 + 绝对时间），支持纯文字 / 纯图片 / 图文动态；九宫格图片（1 张大图、2/4 张两列、其余三列），滚动到底自动加载下一页；图片点击放大（灯箱左右切换、ESC、计数）

**阅读体验**
- 文章详情显示「约 X 分钟 · Y 字」（中文字 / 英文词，300 字/分钟，前后端口径一致）
- 图片灯箱：文章正文图片与朋友圈图片点击放大（`ImageLightbox` 组件：键盘 ← / → / ESC、点击遮罩关闭、锁定页面滚动）

**P3 验证**：`mvn test` 93/93；`pnpm test` 15/15；`pnpm build` 通过；运行时 30 项检查全 PASS（rss / sitemap / robots / llms / posts.md / .md / posts.json(l) / index.json / openapi、公开只读端点 CORS `*` 且后台仍受限、siteUrl 生效与还原、朋友圈 CRUD 与校验）；Flyway V1→V4 全量迁移通过（含旧照片数据迁移）；Vite 代理与页面 / 模块检查通过。

**本期未做（保留为后续可选）**：深色模式（需先把散落的颜色统一成 CSS 变量）、Redis 缓存 / 令牌黑名单、友链页、邮件订阅、中英双语。

**验证**：`mvn test` 82/82 通过；`pnpm test` 12/12 通过；`pnpm build` 通过；运行时 17 项检查全 PASS（上下篇链路、正文深处关键词搜索、设置新键读写、媒体上传→删除后文件 404、测试数据已清理还原）。

## 常用命令

| 命令 | 说明 |
|---|---|
| `cd backend && mvn test` | 后端单元测试（不依赖 MySQL） |
| `cd backend && mvn package` | 后端打包 |
| `cd frontend && pnpm build` | 前端类型检查 + 生产构建 |
| `cd frontend && pnpm type-check` | 仅类型检查 |
| `cd frontend && pnpm test` | 前端单元测试（Vitest） |

## 常见问题

- **Maven 依赖下载失败（Connection reset / 超时）**：部分网络下 Maven Central 不可达，可临时改用阿里云镜像（不改全局配置，传入临时 settings 文件即可）：

  ```bash
  mvn -s settings-aliyun.xml test
  ```

  `settings-aliyun.xml` 最小内容：

  ```xml
  <settings>
    <mirrors>
      <mirror>
        <id>aliyun</id>
        <mirrorOf>*</mirrorOf>
        <url>https://maven.aliyun.com/repository/public</url>
      </mirror>
    </mirrors>
  </settings>
  ```

- **pnpm 安装慢**：`pnpm install --registry=https://registry.npmmirror.com`
- **接口文档版本组合**：Knife4j 4.5.0 依赖 `SpringDocConfigProperties.getGroupConfigs()` 返回 `List` 的方法签名，springdoc 2.4.0+ 改为 `Set` 会运行时 `NoSuchMethodError`，因此 `pom.xml` 中显式固定 `springdoc.version=2.3.0`（已在 Spring Boot 3.3.5 实测可用），请勿随意升级。
- **前端依赖版本**：`vue` 固定 `~3.4.38`；`vue-router ~4.4.5`、`pinia 2.2.4` 是与 Vue 3.4 兼容的版本（更新的版本要求 Vue ≥3.5）。

## 分阶段进度

| 阶段 | 内容 | 状态 |
|---|---|---|
| 0 | 脚手架与基础设施 | ✅ 已完成 |
| 1 | 鉴权（Security + JWT）与后台登录 | ✅ 已完成 |
| 2 | 内容核心（文章/分类/标签 + 前台展示） | ✅ 已完成 |
| 3 | 评论与审核 | ⏭️ 跳过（个人博客不需要评论） |
| 4 | 站点设置、媒体上传、关于页 | ✅ 已完成 |
| 5 | 测试、部署与打磨（Docker 全栈 + Nginx） | ✅ 已完成（改密、文档开关、部署产物） |
