package com.example.pixelblog.dto.response;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 图片上传结果
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UploadVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /** 可访问 URL（如 /uploads/2026/12/xxx.png） */
    private String url;

    /** 存储文件名（UUID 重命名） */
    private String fileName;

    /** 原始文件名 */
    private String originalName;

    /** 字节大小 */
    private Long size;

    /** MIME 类型 */
    private String mimeType;
}
