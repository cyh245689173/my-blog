-- =============================================================
-- V4: 照片墙 -> 朋友圈（moments 时间轴）
--     支持纯文字 / 纯图片 / 图文动态，最多 9 张图
-- =============================================================

CREATE TABLE `moments` (
    `id`         BIGINT        NOT NULL COMMENT '主键（雪花ID）',
    `content`    VARCHAR(2000)          DEFAULT NULL COMMENT '文字内容（与图片至少一项非空，允许被清空）',
    `location`   VARCHAR(100)           DEFAULT NULL COMMENT '位置（允许被清空）',
    `images`     JSON                   DEFAULT NULL COMMENT '图片地址数组（最多 9 张，允许被清空）',
    `created_at` DATETIME      NOT NULL COMMENT '创建时间',
    `updated_at` DATETIME      NOT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_moments_created` (`created_at`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '朋友圈动态';

-- 迁移旧照片墙数据：title（+ description）-> content，url -> 单图 images
INSERT INTO `moments` (`id`, `content`, `location`, `images`, `created_at`, `updated_at`)
SELECT `id`,
       CASE
           WHEN `description` IS NOT NULL AND `description` <> ''
               THEN CONCAT(`title`, CHAR(10), `description`)
           ELSE `title`
       END,
       NULLIF(`location`, ''),
       JSON_ARRAY(`url`),
       `created_at`,
       `updated_at`
FROM `photos`;

DROP TABLE `photos`;
