package com.example.pixelblog.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 前台文章列表查询（GET /api/articles?page=&size=&keyword=&category=&tag=）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ArticleQueryDTO extends PageQueryDTO {

    /** 关键词：匹配标题或摘要 */
    @Size(max = 100, message = "keyword 长度不能超过 100")
    private String keyword;

    /** 分类 slug */
    @Size(max = 64, message = "category 长度不能超过 64")
    private String category;

    /** 标签 slug */
    @Size(max = 64, message = "tag 长度不能超过 64")
    private String tag;
}
