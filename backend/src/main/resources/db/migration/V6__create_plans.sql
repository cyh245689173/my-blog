-- =============================================================
-- V6: 管理端计划（年 / 月 / 周 / 日计划，支持完成与删除）
-- =============================================================

CREATE TABLE `plans` (
    `id`           BIGINT        NOT NULL COMMENT '主键（雪花ID）',
    `type`         VARCHAR(16)   NOT NULL COMMENT '计划类型：YEAR / MONTH / WEEK / DAY',
    `title`        VARCHAR(200)  NOT NULL COMMENT '计划标题',
    `detail`       VARCHAR(2000)          DEFAULT NULL COMMENT '计划详情（可空）',
    `completed_at` DATETIME               DEFAULT NULL COMMENT '完成时间（NULL=未完成）',
    `created_at`   DATETIME      NOT NULL COMMENT '创建时间',
    `updated_at`   DATETIME      NOT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_plans_type_completed` (`type`, `completed_at`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '管理端计划';
