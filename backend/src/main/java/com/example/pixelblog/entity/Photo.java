package com.example.pixelblog.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 照片墙实体（对应表 photos）
 */
@Data
@TableName("photos")
public class Photo {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 照片标题 */
    private String title;

    /** 描述（允许被清空 -> ALWAYS 策略） */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String description;

    /** 拍摄地点（允许被清空 -> ALWAYS 策略） */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String location;

    /** 拍摄日期（允许被清空 -> ALWAYS 策略） */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private LocalDate shotAt;

    /** 图片地址（/uploads/... 或外链） */
    private String url;

    /** 排序（越小越靠前） */
    private Integer sort;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
