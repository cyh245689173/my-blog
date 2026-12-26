package com.example.pixelblog.config;

import com.example.pixelblog.common.constant.RoleConstants;
import com.example.pixelblog.mapper.UserMapper;
import com.example.pixelblog.security.JwtAuthenticationFilter;
import com.example.pixelblog.security.JwtService;
import com.example.pixelblog.security.RestAccessDeniedHandler;
import com.example.pixelblog.security.RestAuthenticationEntryPoint;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security 配置：无状态 JWT 鉴权
 * <ul>
 *   <li>白名单接口匿名放行（登录、探活、接口文档、上传文件、前台公开接口）</li>
 *   <li>/api/admin/** 仅 ADMIN 角色可访问</li>
 *   <li>其余接口需登录（如 /api/auth/me）</li>
 *   <li>401 / 403 统一返回 JSON：{ code, message, data }</li>
 * </ul>
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final RestAuthenticationEntryPoint restAuthenticationEntryPoint;
    private final RestAccessDeniedHandler restAccessDeniedHandler;

    /** 接口文档开关（与 springdoc / knife4j 共用 KNIFE4J_ENABLE）；关闭时文档路径一律拒绝匿名访问 */
    @Value("${knife4j.enable:true}")
    private boolean docsEnabled;

    @Bean
    public SecurityFilterChain securityFilterChain(final HttpSecurity http,
                                                   final JwtService jwtService,
                                                   final UserMapper userMapper) throws Exception {
        // 直接实例化而非注册为 Bean，避免被 Servlet 容器重复注册
        final JwtAuthenticationFilter jwtAuthenticationFilter =
                new JwtAuthenticationFilter(jwtService, userMapper);

        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .requestCache(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(handling -> handling
                        .authenticationEntryPoint(restAuthenticationEntryPoint)
                        .accessDeniedHandler(restAccessDeniedHandler))
                .authorizeHttpRequests(auth -> {
                    auth.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                            // 认证与探活
                            .requestMatchers("/api/auth/login", "/api/health").permitAll()
                            .requestMatchers("/favicon.ico", "/error").permitAll()
                            // 内容分发 / 机器可读端点（供订阅器、搜索引擎与 AI Agent 读取）
                            .requestMatchers("/rss.xml", "/sitemap.xml", "/robots.txt",
                                    "/llms.txt", "/llms-full.txt", "/posts.md", "/openapi.json").permitAll();
                    if (docsEnabled) {
                        // 接口文档（本地 / 非生产环境开放）
                        auth.requestMatchers("/doc.html", "/webjars/**", "/v3/api-docs/**",
                                "/swagger-ui/**", "/swagger-ui.html").permitAll();
                    } else {
                        // 生产关闭接口文档（KNIFE4J_ENABLE=false）：文档路径一律拒绝匿名访问
                        auth.requestMatchers("/doc.html", "/webjars/**", "/v3/api-docs/**",
                                "/swagger-ui/**", "/swagger-ui.html").denyAll();
                    }
                    auth
                            // 上传文件静态访问
                            .requestMatchers(HttpMethod.GET, "/uploads/**").permitAll()
                            // 前台公开接口
                            .requestMatchers(HttpMethod.GET, "/api/articles/**", "/api/categories", "/api/tags",
                                    "/api/settings", "/api/moments",
                                    "/api/posts.json", "/api/posts.jsonl", "/api/index.json").permitAll()
                            // 后台接口仅 ADMIN
                            .requestMatchers("/api/admin/**").hasRole(RoleConstants.ADMIN)
                            // 其余（如 /api/auth/me、PUT /api/auth/password）需登录
                            .anyRequest().authenticated();
                })
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
