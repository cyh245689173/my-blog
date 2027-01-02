package com.example.pixelblog.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理端计划实体（对应表 plans）
 * <p>类型：年 / 月 / 周 / 日计划，见 PlanTypeConstants；completedAt 为 NULL 表示未完成</p>
 */
@Data
@TableName("plans")
public class Plan {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 计划类型：YEAR / MONTH / WEEK / DAY */
    private String type;

    /** 计划标题 */
    private String title;

    /** 计划详情（可被清空 -> ALWAYS 策略） */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String detail;

    /** 完成时间（NULL=未完成；可被清空 -> ALWAYS 策略） */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private LocalDateTime completedAt;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
