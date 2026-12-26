package com.example.pixelblog.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 标签创建 / 更新请求
 */
@Data
public class TagSaveRequest {

    @NotBlank(message = "标签名不能为空")
    @Size(max = 64, message = "标签名长度不能超过 64")
    private String name;

    @NotBlank(message = "slug 不能为空")
    @Size(max = 64, message = "slug 长度不能超过 64")
    @Pattern(regexp = "^[a-z0-9]+(-[a-z0-9]+)*$", message = "slug 仅允许小写字母、数字与连字符")
    private String slug;
}
