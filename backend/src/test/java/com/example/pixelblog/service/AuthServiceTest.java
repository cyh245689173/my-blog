package com.example.pixelblog.service;

import com.example.pixelblog.common.constant.RoleConstants;
import com.example.pixelblog.common.exception.BusinessException;
import com.example.pixelblog.common.result.ResultCode;
import com.example.pixelblog.config.AppProperties;
import com.example.pixelblog.dto.request.ChangePasswordRequest;
import com.example.pixelblog.dto.request.LoginRequest;
import com.example.pixelblog.dto.request.UpdateProfileRequest;
import com.example.pixelblog.dto.response.LoginResponse;
import com.example.pixelblog.dto.response.UserVO;
import com.example.pixelblog.entity.User;
import com.example.pixelblog.mapper.UserMapper;
import com.example.pixelblog.security.AuthUser;
import com.example.pixelblog.security.JwtService;
import com.example.pixelblog.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private static final String RAW_PASSWORD = "admin123456";
    /** 与 V2__seed_data.sql 中 admin 账号相同的 BCrypt 哈希 */
    private static final String ENCODED_PASSWORD = "$2a$10$VYZd2UhPPFmW/hLMwLUmCeKYlg/FJPurCQR9CtafY8X1LaipLxq5K";

    @Mock
    private UserMapper userMapper;

    private JwtService jwtService;
    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        final AppProperties properties = new AppProperties();
        properties.getJwt().setSecret("unit-test-secret-key-with-at-least-32-bytes!!");
        jwtService = new JwtService(properties);
        authService = new AuthServiceImpl(userMapper, new BCryptPasswordEncoder(), jwtService);
    }

    @Test
    void login_whenCredentialsValid_shouldReturnTokenAndUser() {
        when(userMapper.selectOne(any())).thenReturn(buildAdmin());
        final LoginRequest request = buildRequest(RAW_PASSWORD);

        final LoginResponse response = authService.login(request);

        assertThat(response.getToken()).isNotBlank();
        assertThat(response.getTokenType()).isEqualTo("Bearer");
        assertThat(response.getExpiresIn()).isEqualTo(86400L);
        assertThat(response.getUser().getId()).isEqualTo(1L);
        assertThat(response.getUser().getUsername()).isEqualTo("admin");
        assertThat(response.getUser().getNickname()).isEqualTo("站长");
        assertThat(response.getUser().getRole()).isEqualTo(RoleConstants.ADMIN);
        // 签发的 token 可被同一 JwtService 正常解析
        assertThat(jwtService.parseToken(response.getToken())).isPresent();
    }

    @Test
    void login_whenPasswordWrong_shouldThrowUnauthorized() {
        when(userMapper.selectOne(any())).thenReturn(buildAdmin());
        final LoginRequest request = buildRequest("wrong-password");

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOfSatisfying(BusinessException.class, e -> {
                    assertThat(e.getCode()).isEqualTo(ResultCode.UNAUTHORIZED.getCode());
                    assertThat(e.getMessage()).isEqualTo("用户名或密码错误");
                });
    }

    @Test
    void login_whenUserNotFound_shouldThrowUnauthorized() {
        when(userMapper.selectOne(any())).thenReturn(null);
        final LoginRequest request = buildRequest(RAW_PASSWORD);

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOfSatisfying(BusinessException.class, e -> {
                    assertThat(e.getCode()).isEqualTo(ResultCode.UNAUTHORIZED.getCode());
                    assertThat(e.getMessage()).isEqualTo("用户名或密码错误");
                });
    }

    @Test
    void getCurrentUser_whenUserExists_shouldReturnUserVO() {
        when(userMapper.selectById(1L)).thenReturn(buildAdmin());

        final UserVO userVO = authService.getCurrentUser(new AuthUser(1L, "admin", RoleConstants.ADMIN));

        assertThat(userVO.getId()).isEqualTo(1L);
        assertThat(userVO.getUsername()).isEqualTo("admin");
        assertThat(userVO.getNickname()).isEqualTo("站长");
        assertThat(userVO.getRole()).isEqualTo(RoleConstants.ADMIN);
    }

    @Test
    void getCurrentUser_whenUserMissing_shouldThrowUnauthorized() {
        when(userMapper.selectById(99L)).thenReturn(null);

        assertThatThrownBy(() -> authService.getCurrentUser(new AuthUser(99L, "ghost", RoleConstants.VISITOR)))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getCode()).isEqualTo(ResultCode.UNAUTHORIZED.getCode()));
    }

    @Test
    void changePassword_whenOldPasswordWrong_shouldThrowBadRequest() {
        when(userMapper.selectById(1L)).thenReturn(buildAdmin());

        final ChangePasswordRequest request = changePwdRequest("wrong-password", "newPass123456");

        assertThatThrownBy(() -> authService.changePassword(new AuthUser(1L, "admin", RoleConstants.ADMIN), request))
                .isInstanceOfSatisfying(BusinessException.class, e -> {
                    assertThat(e.getCode()).isEqualTo(ResultCode.BAD_REQUEST.getCode());
                    assertThat(e.getMessage()).isEqualTo("原密码不正确");
                });
        verify(userMapper, never()).updateById(any(User.class));
    }

    @Test
    void changePassword_whenNewSameAsOld_shouldThrowBadRequest() {
        when(userMapper.selectById(1L)).thenReturn(buildAdmin());

        final ChangePasswordRequest request = changePwdRequest(RAW_PASSWORD, RAW_PASSWORD);

        assertThatThrownBy(() -> authService.changePassword(new AuthUser(1L, "admin", RoleConstants.ADMIN), request))
                .isInstanceOfSatisfying(BusinessException.class, e -> {
                    assertThat(e.getCode()).isEqualTo(ResultCode.BAD_REQUEST.getCode());
                    assertThat(e.getMessage()).isEqualTo("新密码不能与原密码相同");
                });
        verify(userMapper, never()).updateById(any(User.class));
    }

    @Test
    void changePassword_whenValid_shouldEncodeAndUpdatePassword() {
        when(userMapper.selectById(1L)).thenReturn(buildAdmin());
        when(userMapper.updateById(any(User.class))).thenReturn(1);

        authService.changePassword(new AuthUser(1L, "admin", RoleConstants.ADMIN),
                changePwdRequest(RAW_PASSWORD, "newPass123456"));

        final ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).updateById(captor.capture());
        final User updated = captor.getValue();
        assertThat(updated.getId()).isEqualTo(1L);
        assertThat(updated.getPassword()).startsWith("$2").isNotEqualTo("newPass123456");
        assertThat(new BCryptPasswordEncoder().matches("newPass123456", updated.getPassword())).isTrue();
    }

    @Test
    void changePassword_whenUserMissing_shouldThrowUnauthorized() {
        when(userMapper.selectById(99L)).thenReturn(null);

        assertThatThrownBy(() -> authService.changePassword(new AuthUser(99L, "ghost", RoleConstants.VISITOR),
                changePwdRequest("whatever123", "newPass123456")))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getCode()).isEqualTo(ResultCode.UNAUTHORIZED.getCode()));
    }

    @Test
    void updateProfile_whenValid_shouldTrimAndUpdateNickname() {
        when(userMapper.selectById(1L)).thenReturn(buildAdmin());
        when(userMapper.updateById(any(User.class))).thenReturn(1);

        final UserVO userVO = authService.updateProfile(
                new AuthUser(1L, "admin", RoleConstants.ADMIN), profileRequest("  新昵称  "));

        assertThat(userVO.getNickname()).isEqualTo("新昵称");
        assertThat(userVO.getUsername()).isEqualTo("admin");
        verify(userMapper).updateById(any(User.class));
    }

    @Test
    void updateProfile_whenBlank_shouldClearNickname() {
        when(userMapper.selectById(1L)).thenReturn(buildAdmin());
        when(userMapper.updateById(any(User.class))).thenReturn(1);

        final UserVO userVO = authService.updateProfile(
                new AuthUser(1L, "admin", RoleConstants.ADMIN), profileRequest("   "));

        assertThat(userVO.getNickname()).isNull();
        verify(userMapper).updateById(any(User.class));
    }

    @Test
    void updateProfile_whenUserMissing_shouldThrowUnauthorized() {
        when(userMapper.selectById(99L)).thenReturn(null);

        assertThatThrownBy(() -> authService.updateProfile(
                new AuthUser(99L, "ghost", RoleConstants.VISITOR), profileRequest("x")))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getCode()).isEqualTo(ResultCode.UNAUTHORIZED.getCode()));
        verify(userMapper, never()).updateById(any(User.class));
    }

    private UpdateProfileRequest profileRequest(final String nickname) {
        final UpdateProfileRequest request = new UpdateProfileRequest();
        request.setNickname(nickname);
        return request;
    }

    private ChangePasswordRequest changePwdRequest(final String oldPassword, final String newPassword) {
        final ChangePasswordRequest request = new ChangePasswordRequest();
        request.setOldPassword(oldPassword);
        request.setNewPassword(newPassword);
        return request;
    }

    private LoginRequest buildRequest(final String password) {
        final LoginRequest request = new LoginRequest();
        request.setUsername("admin");
        request.setPassword(password);
        return request;
    }

    private User buildAdmin() {
        final User user = new User();
        user.setId(1L);
        user.setUsername("admin");
        user.setPassword(ENCODED_PASSWORD);
        user.setNickname("站长");
        user.setEmail("admin@pixel.blog");
        user.setRole(RoleConstants.ADMIN);
        return user;
    }
}
