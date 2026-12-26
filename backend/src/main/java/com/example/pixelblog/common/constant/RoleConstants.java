package com.example.pixelblog.common.constant;

/**
 * 用户角色常量（与 users.role 字段取值一致）
 */
public final class RoleConstants {

    /** 管理员：可访问 /api/admin/** 后台接口 */
    public static final String ADMIN = "ADMIN";

    /** 访客：普通登录用户（预留） */
    public static final String VISITOR = "VISITOR";

    private RoleConstants() {
    }
}
