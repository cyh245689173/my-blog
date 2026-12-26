package com.example.pixelblog.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 文章创建 / 更新请求
 */
@Data
public class ArticleSaveRequest {

    @NotBlank(message = "标题不能为空")
    @Size(max = 200, message = "标题长度不能超过 200")
    private String title;

    @NotBlank(message = "slug 不能为空")
    @Size(max = 200, message = "slug 长度不能超过 200")
    @Pattern(regexp = "^[a-z0-9]+(-[a-z0-9]+)*$", message = "slug 仅允许小写字母、数字与连字符（如 hello-pixel-world）")
    private String slug;

    /** 摘要：为空时由正文自动截取前 160 字 */
    @Size(max = 500, message = "摘要长度不能超过 500")
    private String summary;

    @NotBlank(message = "正文不能为空")
    private String contentMd;

    @Size(max = 500, message = "封面 URL 长度不能超过 500")
    private String cover;

    private Long categoryId;

    private List<Long> tagIds;

    @NotBlank(message = "状态不能为空")
    @Pattern(regexp = "DRAFT|PUBLISHED", message = "状态只能是 DRAFT 或 PUBLISHED")
    private String status;

    /** 发布时间：发布且为空时自动取当前时间 */
    private LocalDateTime publishedAt;
}
