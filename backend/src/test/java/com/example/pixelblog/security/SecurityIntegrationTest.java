package com.example.pixelblog.security;

import com.example.pixelblog.common.constant.RoleConstants;
import com.example.pixelblog.common.exception.GlobalExceptionHandler;
import com.example.pixelblog.config.AppProperties;
import com.example.pixelblog.config.SecurityConfig;
import com.example.pixelblog.controller.AuthController;
import com.example.pixelblog.controller.admin.AdminSettingController;
import com.example.pixelblog.dto.request.LoginRequest;
import com.example.pixelblog.dto.response.LoginResponse;
import com.example.pixelblog.dto.response.UserVO;
import com.example.pixelblog.entity.User;
import com.example.pixelblog.mapper.UserMapper;
import com.example.pixelblog.service.AuthService;
import com.example.pixelblog.service.SettingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 安全规则切片测试：登录、JWT 校验、401 / 403 统一结构（不依赖数据库）
 * <p>后台接口以 GET /api/admin/settings 作为受保护端点代表</p>
 */
@WebMvcTest(controllers = {AdminSettingController.class, AuthController.class})
@Import({SecurityConfig.class, RestAuthenticationEntryPoint.class,
        RestAccessDeniedHandler.class, GlobalExceptionHandler.class,
        /* CorsConfig / WebMvcConfig 会被 WebMvcTest 自动纳入，这里补上它们依赖的配置类 */ AppProperties.class})
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private UserMapper userMapper;

    @MockBean
    private AuthService authService;

    @MockBean
    private SettingService settingService;

    @Test
    void adminEndpoint_withoutToken_shouldReturn401WithCode40100() throws Exception {
        mockMvc.perform(get("/api/admin/settings"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(40100))
                .andExpect(jsonPath("$.message").value("未登录或登录已过期"));
    }

    @Test
    void adminEndpoint_withAdminToken_shouldReturn200() throws Exception {
        when(jwtService.parseToken("admin-token")).thenReturn(Optional.of(claims("1", "admin", RoleConstants.ADMIN)));
        when(userMapper.selectById(1L)).thenReturn(user(1L, "admin", RoleConstants.ADMIN));
        when(settingService.getSettings()).thenReturn(Map.of("siteName", "像素博客"));

        mockMvc.perform(get("/api/admin/settings").header("Authorization", "Bearer admin-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.siteName").value("像素博客"));
    }

    @Test
    void adminEndpoint_withVisitorToken_shouldReturn403WithCode40300() throws Exception {
        when(jwtService.parseToken("visitor-token")).thenReturn(Optional.of(claims("2", "visitor", RoleConstants.VISITOR)));
        when(userMapper.selectById(2L)).thenReturn(user(2L, "visitor", RoleConstants.VISITOR));

        mockMvc.perform(get("/api/admin/settings").header("Authorization", "Bearer visitor-token"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(40300));
    }

    @Test
    void adminEndpoint_withInvalidToken_shouldReturn401WithCode40100() throws Exception {
        when(jwtService.parseToken("bad-token")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/admin/settings").header("Authorization", "Bearer bad-token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(40100));
    }

    @Test
    void authMe_withoutToken_shouldReturn401WithCode40100() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(40100));
    }

    @Test
    void login_withValidBody_shouldReturnTokenAndUser() throws Exception {
        when(authService.login(any(LoginRequest.class))).thenReturn(LoginResponse.builder()
                .token("jwt-token")
                .tokenType("Bearer")
                .expiresIn(86400)
                .user(UserVO.builder().id(1L).username("admin").nickname("站长").role(RoleConstants.ADMIN).build())
                .build());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("username", "admin", "password", "admin123456"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.token").value("jwt-token"))
                .andExpect(jsonPath("$.data.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.data.user.username").value("admin"))
                .andExpect(jsonPath("$.data.user.role").value(RoleConstants.ADMIN))
                .andExpect(jsonPath("$.data.user.id").value("1"));
    }

    @Test
    void login_withBlankPassword_shouldReturn400WithCode40000() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("username", "admin", "password", ""))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(40000));
    }

    private Claims claims(final String userId, final String username, final String role) {
        return Jwts.claims()
                .subject(userId)
                .add("username", username)
                .add("role", role)
                .build();
    }

    private User user(final Long id, final String username, final String role) {
        final User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setRole(role);
        return user;
    }
}
