package com.example.pixelblog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.pixelblog.common.exception.BusinessException;
import com.example.pixelblog.common.result.ResultCode;
import com.example.pixelblog.dto.request.ChangePasswordRequest;
import com.example.pixelblog.dto.request.LoginRequest;
import com.example.pixelblog.dto.request.UpdateProfileRequest;
import com.example.pixelblog.dto.response.LoginResponse;
import com.example.pixelblog.dto.response.UserVO;
import com.example.pixelblog.entity.User;
import com.example.pixelblog.mapper.UserMapper;
import com.example.pixelblog.security.AuthUser;
import com.example.pixelblog.security.JwtService;
import com.example.pixelblog.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 认证服务实现
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    /** 登录失败统一提示，不区分"用户不存在 / 密码错误" */
    private static final String LOGIN_FAILED_MESSAGE = "用户名或密码错误";
    private static final String TOKEN_TYPE_BEARER = "Bearer";

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    public LoginResponse login(final LoginRequest request) {
        final User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername()));
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, LOGIN_FAILED_MESSAGE);
        }
        final String token = jwtService.generateToken(user.getId(), user.getUsername(), user.getRole());
        return LoginResponse.builder()
                .token(token)
                .tokenType(TOKEN_TYPE_BEARER)
                .expiresIn(jwtService.getExpirationSeconds())
                .user(toUserVO(user))
                .build();
    }

    @Override
    public UserVO getCurrentUser(final AuthUser authUser) {
        final User user = userMapper.selectById(authUser.id());
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return toUserVO(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(final AuthUser authUser, final ChangePasswordRequest request) {
        final User user = userMapper.selectById(authUser.id());
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "原密码不正确");
        }
        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "新密码不能与原密码相同");
        }
        // 只更新 password 字段（非 null 字段才参与 UPDATE），updatedAt 由自动填充维护
        final User update = new User();
        update.setId(user.getId());
        update.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVO updateProfile(final AuthUser authUser, final UpdateProfileRequest request) {
        final User user = userMapper.selectById(authUser.id());
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        // 昵称允许清空（空串归一为 null，展示时回退登录名）
        user.setNickname(normalizeBlank(request.getNickname()));
        userMapper.updateById(user);
        return toUserVO(user);
    }

    private String normalizeBlank(final String value) {
        return org.springframework.util.StringUtils.hasText(value) ? value.trim() : null;
    }

    private UserVO toUserVO(final User user) {
        return UserVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .role(user.getRole())
                .build();
    }
}
