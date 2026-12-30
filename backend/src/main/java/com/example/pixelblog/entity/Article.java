package com.example.pixelblog.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文章实体（对应表 articles）
 */
@Data
@TableName("articles")
public class Article {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String title;

    /** URL 标识（唯一，含逻辑删除记录检查） */
    private String slug;

    /** 摘要（可被清空后自动重新生成 -> ALWAYS 策略） */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String summary;

    /** Markdown 原文 */
    private String contentMd;

    /** 渲染并清洗后的 HTML */
    private String contentHtml;

    /** 封面 URL（可被清空 -> ALWAYS 策略） */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String cover;

    /** 分类 ID（可被清空 -> ALWAYS 策略） */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Long categoryId;

    /** 状态：DRAFT / PUBLISHED，见 ArticleStatusConstants */
    private String status;

    /** 发布时间（可被清空 -> ALWAYS 策略） */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private LocalDateTime publishedAt;

    /** 置顶时间（NULL=未置顶，多篇置顶按此时间倒序展示；可被清空 -> ALWAYS 策略） */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private LocalDateTime pinnedAt;

    /** 浏览次数 */
    private Integer viewCount;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    /** 逻辑删除标记：0 否 / 1 是 */
    @TableLogic
    private Integer deleted;
}
