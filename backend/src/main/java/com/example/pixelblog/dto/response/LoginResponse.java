package com.example.pixelblog.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录响应
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponse {

    /** JWT 访问令牌 */
    private String token;

    /** 令牌类型，固定为 Bearer */
    private String tokenType;

    /** 有效期（秒） */
    private long expiresIn;

    /** 当前用户信息 */
    private UserVO user;
}
