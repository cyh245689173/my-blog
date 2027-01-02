package com.example.pixelblog.dto.response;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 计划信息
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PlanVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /** 计划类型：YEAR / MONTH / WEEK / DAY */
    private String type;

    private String title;

    /** 详情（可空） */
    private String detail;

    /** 完成时间（NULL=未完成） */
    private LocalDateTime completedAt;

    private LocalDateTime createdAt;
}
