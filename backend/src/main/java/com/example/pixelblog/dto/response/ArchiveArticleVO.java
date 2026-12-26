package com.example.pixelblog.dto.response;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 归档文章项
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ArchiveArticleVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private String title;

    private String slug;

    private LocalDateTime publishedAt;
}
