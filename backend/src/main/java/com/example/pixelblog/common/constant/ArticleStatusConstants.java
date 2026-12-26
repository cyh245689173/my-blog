package com.example.pixelblog.common.constant;

/**
 * 文章状态常量（与 articles.status 字段取值一致）
 */
public final class ArticleStatusConstants {

    /** 草稿：前台不可见 */
    public static final String DRAFT = "DRAFT";

    /** 已发布：前台可见 */
    public static final String PUBLISHED = "PUBLISHED";

    private ArticleStatusConstants() {
    }
}
