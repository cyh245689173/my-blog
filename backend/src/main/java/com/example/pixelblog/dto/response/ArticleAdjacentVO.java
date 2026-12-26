package com.example.pixelblog.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 相邻文章（上一篇 / 下一篇）简要信息
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ArticleAdjacentVO {

    private String slug;

    private String title;
}
