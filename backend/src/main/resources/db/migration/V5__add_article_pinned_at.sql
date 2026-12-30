-- =============================================================
-- V5: 文章置顶
--     pinned_at 为 NULL 表示未置顶；多篇置顶按置顶时间倒序展示
-- =============================================================

ALTER TABLE `articles`
    ADD COLUMN `pinned_at` DATETIME DEFAULT NULL COMMENT '置顶时间（NULL=未置顶，多篇置顶按此时间倒序）' AFTER `published_at`;
