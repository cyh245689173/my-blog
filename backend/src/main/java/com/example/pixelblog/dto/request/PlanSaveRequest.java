package com.example.pixelblog.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 计划创建 / 更新请求
 */
@Data
public class PlanSaveRequest {

    @NotBlank(message = "计划类型不能为空")
    @Size(max = 16, message = "计划类型长度不能超过 16")
    private String type;

    @NotBlank(message = "计划标题不能为空")
    @Size(max = 200, message = "计划标题长度不能超过 200")
    private String title;

    @Size(max = 2000, message = "计划详情长度不能超过 2000")
    private String detail;
}
