package com.example.pixelblog.controller;

import com.example.pixelblog.common.result.RestResult;
import com.example.pixelblog.dto.request.ChangePasswordRequest;
import com.example.pixelblog.dto.request.LoginRequest;
import com.example.pixelblog.dto.request.UpdateProfileRequest;
import com.example.pixelblog.dto.response.LoginResponse;
import com.example.pixelblog.dto.response.UserVO;
import com.example.pixelblog.security.AuthUser;
import com.example.pixelblog.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证接口
 */
@Tag(name = "认证")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "登录（用户名 + 密码，返回 JWT）")
    @PostMapping("/login")
    public RestResult<LoginResponse> login(@Valid @RequestBody final LoginRequest request) {
        return RestResult.success(authService.login(request));
    }

    @Operation(summary = "当前登录用户（需登录）")
    @GetMapping("/me")
    public RestResult<UserVO> me(@AuthenticationPrincipal final AuthUser authUser) {
        return RestResult.success(authService.getCurrentUser(authUser));
    }

    @Operation(summary = "修改当前用户密码（需登录；校验原密码，新密码 8-64 位）")
    @PutMapping("/password")
    public RestResult<Void> changePassword(@AuthenticationPrincipal final AuthUser authUser,
                                           @Valid @RequestBody final ChangePasswordRequest request) {
        authService.changePassword(authUser, request);
        return RestResult.success();
    }

    @Operation(summary = "修改当前用户昵称（需登录；允许清空，清空后展示登录名）")
    @PutMapping("/profile")
    public RestResult<UserVO> updateProfile(@AuthenticationPrincipal final AuthUser authUser,
                                            @Valid @RequestBody final UpdateProfileRequest request) {
        return RestResult.success(authService.updateProfile(authUser, request));
    }
}
