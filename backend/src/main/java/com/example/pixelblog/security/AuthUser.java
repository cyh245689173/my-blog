package com.example.pixelblog.security;

/**
 * 认证主体：JWT 校验通过后放入 SecurityContext 的当前登录用户信息
 */
public record AuthUser(Long id, String username, String role) {
}
