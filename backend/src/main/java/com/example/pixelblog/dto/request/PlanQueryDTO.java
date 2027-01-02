package com.example.pixelblog.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 计划分页查询（可按类型筛选）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PlanQueryDTO extends PageQueryDTO {

    /** 计划类型：YEAR / MONTH / WEEK / DAY，空表示全部 */
    @Size(max = 16, message = "计划类型长度不能超过 16")
    private String type;
}
