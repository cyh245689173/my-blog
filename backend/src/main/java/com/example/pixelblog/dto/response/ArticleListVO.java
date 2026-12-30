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
 * 前台文章列表项
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ArticleListVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private String title;

    private String slug;

    private String summary;

    private String cover;

    private CategoryBriefVO category;

    private List<TagBriefVO> tags;

    private LocalDateTime publishedAt;

    /** 是否置顶 */
    private Boolean pinned;

    private Integer viewCount;
}
