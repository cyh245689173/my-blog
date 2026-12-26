package com.example.pixelblog.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 朋友圈动态实体（对应表 moments）
 * <p>文字内容与图片列表至少一项非空；图片以 JSON 数组存储，最多 9 张</p>
 */
@Data
@TableName(value = "moments", autoResultMap = true)
public class Moment {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 文字内容（允许被清空 -> ALWAYS 策略） */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String content;

    /** 位置（允许被清空 -> ALWAYS 策略） */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String location;

    /** 图片地址数组（允许被清空 -> ALWAYS 策略；JSON 列） */
    @TableField(typeHandler = JacksonTypeHandler.class, updateStrategy = FieldStrategy.ALWAYS)
    private List<String> images;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
