package com.example.pixelblog.dto.request;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 后台文章列表查询（含草稿）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AdminArticleQueryDTO extends PageQueryDTO {

    /** 关键词：匹配标题 */
    @Size(max = 100, message = "keyword 长度不能超过 100")
    private String keyword;

    /** 状态：DRAFT / PUBLISHED，空串或 null 表示全部 */
    @Pattern(regexp = "^(DRAFT|PUBLISHED)?$", message = "status 只能是 DRAFT 或 PUBLISHED")
    private String status;

    /** 分类 ID */
    private Long categoryId;
}
