package com.example.pixelblog.dto.response;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 分类信息（含已发布文章数）
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CategoryVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private String name;

    private String slug;

    private String description;

    private Integer sort;

    /** 已发布文章数 */
    private Long articleCount;
}
