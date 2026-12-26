package com.example.pixelblog.dto.response;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 后台文章详情（编辑回显 / 保存响应）
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AdminArticleDetailVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private String title;

    private String slug;

    private String summary;

    /** Markdown 原文 */
    private String contentMd;

    private String cover;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long categoryId;

    @JsonSerialize(contentUsing = ToStringSerializer.class)
    private List<Long> tagIds;

    private String status;

    private LocalDateTime publishedAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
