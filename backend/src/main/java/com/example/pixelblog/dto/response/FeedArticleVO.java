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
 * 内容分发用文章视图（RSS / sitemap / llms.txt / posts.jsonl 等机器可读端点）
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FeedArticleVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private String title;

    private String slug;

    private String summary;

    private String cover;

    /** Markdown 原文 */
    private String contentMd;

    /** 清洗后的 HTML（RSS content:encoded 用） */
    private String contentHtml;

    private CategoryBriefVO category;

    private List<TagBriefVO> tags;

    private LocalDateTime publishedAt;

    private LocalDateTime updatedAt;

    private Integer viewCount;

    /** 正文字数（中文按字、英文按词） */
    private int wordCount;

    /** 预计阅读时长（分钟） */
    private int readingMinutes;
}
