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
 * 前台文章详情
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ArticleDetailVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private String title;

    private String slug;

    private String summary;

    private String cover;

    /** 服务端渲染并清洗后的 HTML（前端仍需 DOMPurify 二次清洗） */
    private String contentHtml;

    private CategoryBriefVO category;

    private List<TagBriefVO> tags;

    private LocalDateTime publishedAt;

    /** 含本次访问的浏览次数 */
    private Integer viewCount;

    /** 上一篇（更早发布，可为空） */
    private ArticleAdjacentVO prev;

    /** 下一篇（更晚发布，可为空） */
    private ArticleAdjacentVO next;
}
