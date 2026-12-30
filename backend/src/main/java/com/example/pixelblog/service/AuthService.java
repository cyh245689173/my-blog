package com.example.pixelblog.service;

import com.example.pixelblog.dto.request.ChangePasswordRequest;
import com.example.pixelblog.dto.request.LoginRequest;
import com.example.pixelblog.dto.request.UpdateProfileRequest;
import com.example.pixelblog.dto.response.LoginResponse;
import com.example.pixelblog.dto.response.UserVO;
import com.example.pixelblog.security.AuthUser;

/**
 * 认证服务
 */
public interface AuthService {

    /**
     * 用户名密码登录，成功返回 JWT 与用户信息
     */
    LoginResponse login(LoginRequest request);

    /**
     * 查询当前登录用户信息
     */
    UserVO getCurrentUser(AuthUser authUser);

    /**
     * 修改当前登录用户的密码（需校验原密码；新密码 BCrypt 加密后落库）
     */
    void changePassword(AuthUser authUser, ChangePasswordRequest request);

    /**
     * 修改当前登录用户的昵称（允许清空），返回更新后的用户信息
     */
    UserVO updateProfile(AuthUser authUser, UpdateProfileRequest request);
}
