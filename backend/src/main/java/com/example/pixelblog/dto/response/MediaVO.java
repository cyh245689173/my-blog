package com.example.pixelblog.dto.response;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 媒体文件列表项
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MediaVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private String url;

    private String fileName;

    private String originalName;

    private Long size;

    private String mimeType;

    private LocalDateTime createdAt;
}
