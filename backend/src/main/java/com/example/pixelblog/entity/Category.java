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
 * 文章分类实体（对应表 categories）
 */
@Data
@TableName("categories")
public class Category {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 分类名（唯一） */
    private String name;

    /** URL 标识（唯一） */
    private String slug;

    /** 描述（允许被清空 -> ALWAYS 策略保证 null 也会参与 update） */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String description;

    /** 排序（越小越靠前） */
    private Integer sort;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
