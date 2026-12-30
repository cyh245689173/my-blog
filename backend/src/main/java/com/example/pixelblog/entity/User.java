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
 * 用户实体（对应表 users）
 */
@Data
@TableName("users")
public class User {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 登录名（唯一） */
    private String username;

    /** BCrypt 密码哈希，禁止对外输出 */
    private String password;

    /** 昵称（允许被清空 -> ALWAYS 策略） */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String nickname;

    private String email;

    /** 角色：ADMIN / VISITOR，见 RoleConstants */
    private String role;

    private String avatar;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
