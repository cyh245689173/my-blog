-- =============================================================
-- V1: 初始化数据库表结构（MySQL 8，utf8mb4）
-- 约定：主键 BIGINT（应用层雪花 ID）；created_at / updated_at 由应用层自动填充；
--       deleted TINYINT 为逻辑删除标记（0 否 / 1 是）
-- =============================================================

CREATE TABLE `users` (
    `id`         BIGINT       NOT NULL COMMENT '主键（雪花ID）',
    `username`   VARCHAR(64)  NOT NULL COMMENT '登录名',
    `password`   VARCHAR(100) NOT NULL COMMENT 'BCrypt 密码哈希',
    `nickname`   VARCHAR(64)           DEFAULT NULL COMMENT '昵称',
    `email`      VARCHAR(128)          DEFAULT NULL COMMENT '邮箱',
    `role`       VARCHAR(16)  NOT NULL DEFAULT 'VISITOR' COMMENT '角色：ADMIN / VISITOR',
    `avatar`     VARCHAR(500)          DEFAULT NULL COMMENT '头像 URL',
    `created_at` DATETIME     NOT NULL COMMENT '创建时间',
    `updated_at` DATETIME     NOT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_users_username` (`username`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户表';

CREATE TABLE `categories` (
    `id`          BIGINT       NOT NULL COMMENT '主键（雪花ID）',
    `name`        VARCHAR(64)  NOT NULL COMMENT '分类名',
    `slug`        VARCHAR(64)  NOT NULL COMMENT 'URL 标识（唯一）',
    `description` VARCHAR(255)          DEFAULT NULL COMMENT '描述',
    `sort`        INT          NOT NULL DEFAULT 0 COMMENT '排序（越小越靠前）',
    `created_at`  DATETIME     NOT NULL COMMENT '创建时间',
    `updated_at`  DATETIME     NOT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_categories_name` (`name`),
    UNIQUE KEY `uk_categories_slug` (`slug`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '文章分类表';

CREATE TABLE `tags` (
    `id`         BIGINT      NOT NULL COMMENT '主键（雪花ID）',
    `name`       VARCHAR(64) NOT NULL COMMENT '标签名',
    `slug`       VARCHAR(64) NOT NULL COMMENT 'URL 标识（唯一）',
    `created_at` DATETIME    NOT NULL COMMENT '创建时间',
    `updated_at` DATETIME    NOT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_tags_name` (`name`),
    UNIQUE KEY `uk_tags_slug` (`slug`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '标签表';

CREATE TABLE `articles` (
    `id`           BIGINT       NOT NULL COMMENT '主键（雪花ID）',
    `title`        VARCHAR(200) NOT NULL COMMENT '标题',
    `slug`         VARCHAR(200) NOT NULL COMMENT 'URL 标识（唯一）',
    `summary`      VARCHAR(500)          DEFAULT NULL COMMENT '摘要（为空时由正文自动截取）',
    `content_md`   LONGTEXT     NOT NULL COMMENT 'Markdown 原文',
    `content_html` LONGTEXT     NOT NULL COMMENT '渲染并清洗后的 HTML',
    `cover`        VARCHAR(500)          DEFAULT NULL COMMENT '封面图 URL',
    `category_id`  BIGINT                DEFAULT NULL COMMENT '分类 ID',
    `status`       VARCHAR(16)  NOT NULL DEFAULT 'DRAFT' COMMENT '状态：DRAFT / PUBLISHED',
    `published_at` DATETIME              DEFAULT NULL COMMENT '发布时间',
    `view_count`   INT          NOT NULL DEFAULT 0 COMMENT '浏览次数',
    `created_at`   DATETIME     NOT NULL COMMENT '创建时间',
    `updated_at`   DATETIME     NOT NULL COMMENT '更新时间',
    `deleted`      TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0 否 / 1 是',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_articles_slug` (`slug`),
    KEY `idx_articles_status_published` (`status`, `published_at`),
    KEY `idx_articles_category` (`category_id`),
    KEY `idx_articles_deleted` (`deleted`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '文章表';

CREATE TABLE `article_tags` (
    `id`         BIGINT NOT NULL COMMENT '主键（雪花ID）',
    `article_id` BIGINT NOT NULL COMMENT '文章 ID',
    `tag_id`     BIGINT NOT NULL COMMENT '标签 ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_article_tags` (`article_id`, `tag_id`),
    KEY `idx_article_tags_tag` (`tag_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '文章-标签关联表';

CREATE TABLE `comments` (
    `id`         BIGINT        NOT NULL COMMENT '主键（雪花ID）',
    `article_id` BIGINT        NOT NULL COMMENT '文章 ID',
    `nickname`   VARCHAR(64)   NOT NULL COMMENT '昵称（最长 32 字符）',
    `email`      VARCHAR(128)  NOT NULL COMMENT '邮箱（不公开展示）',
    `content`    VARCHAR(1000) NOT NULL COMMENT '评论内容（纯文本，入库前已清洗）',
    `status`     VARCHAR(16)   NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING / APPROVED / REJECTED',
    `created_at` DATETIME      NOT NULL COMMENT '创建时间',
    `deleted`    TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除：0 否 / 1 是',
    PRIMARY KEY (`id`),
    KEY `idx_comments_article_status` (`article_id`, `status`, `created_at`),
    KEY `idx_comments_status_created` (`status`, `created_at`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '评论表';

CREATE TABLE `settings` (
    `setting_key`   VARCHAR(64) NOT NULL COMMENT '设置键（白名单 camelCase）',
    `setting_value` TEXT        NULL COMMENT '设置值',
    `description`   VARCHAR(255)         DEFAULT NULL COMMENT '说明',
    `updated_at`    DATETIME    NOT NULL COMMENT '更新时间',
    PRIMARY KEY (`setting_key`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '站点设置表（键值）';

CREATE TABLE `media` (
    `id`            BIGINT       NOT NULL COMMENT '主键（雪花ID）',
    `original_name` VARCHAR(255) NOT NULL COMMENT '原始文件名',
    `file_name`     VARCHAR(255) NOT NULL COMMENT '存储文件名（UUID 重命名）',
    `url`           VARCHAR(500) NOT NULL COMMENT '访问 URL',
    `size`          BIGINT       NOT NULL COMMENT '字节大小',
    `mime_type`     VARCHAR(100) NOT NULL COMMENT 'MIME 类型',
    `created_at`    DATETIME     NOT NULL COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_media_created` (`created_at`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '媒体文件表';
