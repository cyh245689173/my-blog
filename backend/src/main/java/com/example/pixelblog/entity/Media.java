package com.example.pixelblog.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 媒体文件实体（对应表 media）
 */
@Data
@TableName("media")
public class Media {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 原始文件名（仅记录展示用，不参与路径） */
    private String originalName;

    /** 存储文件名（UUID 重命名） */
    private String fileName;

    /** 访问 URL（如 /uploads/2026/12/xxx.png） */
    private String url;

    /** 字节大小 */
    private Long size;

    /** MIME 类型（按扩展名推导，不信任客户端） */
    private String mimeType;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
