package com.example.pixelblog.dto.response;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 标签信息（含已发布文章数）
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TagVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private String name;

    private String slug;

    /** 已发布文章数 */
    private Long articleCount;
}
