package com.example.pixelblog.dto.response;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 分类简要信息（内嵌于文章 VO）
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CategoryBriefVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private String name;

    private String slug;
}
