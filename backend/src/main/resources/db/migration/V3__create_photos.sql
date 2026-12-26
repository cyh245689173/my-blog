-- =============================================================
-- V3: 照片墙表（个人照片收纳与展示）
-- =============================================================

CREATE TABLE `photos` (
    `id`          BIGINT       NOT NULL COMMENT '主键（雪花ID）',
    `title`       VARCHAR(100) NOT NULL COMMENT '照片标题',
    `description` VARCHAR(255)          DEFAULT NULL COMMENT '描述',
    `location`    VARCHAR(100)          DEFAULT NULL COMMENT '拍摄地点',
    `shot_at`     DATE                  DEFAULT NULL COMMENT '拍摄日期',
    `url`         VARCHAR(500) NOT NULL COMMENT '图片地址',
    `sort`        INT          NOT NULL DEFAULT 0 COMMENT '排序（越小越靠前）',
    `created_at`  DATETIME     NOT NULL COMMENT '创建时间',
    `updated_at`  DATETIME     NOT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_photos_sort` (`sort`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '照片墙';
