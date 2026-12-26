package com.example.pixelblog.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * 跨域配置
 * <ul>
 *   <li>公开只读内容接口（文章 / 分类 / 标签 / 设置 / 朋友圈 / 机器可读 API）：对任意来源开放 GET（便于第三方聚合与 AI Agent 读取）</li>
 *   <li>其余 /api/**（含后台管理接口）：仅允许 app.cors.allowed-origins 白名单</li>
 *   <li>注册 CorsConfigurationSource Bean 供 Spring Security 的 cors(withDefaults()) 使用，同时保留 MVC 配置</li>
 * </ul>
 */
@Configuration
@RequiredArgsConstructor
public class CorsConfig implements WebMvcConfigurer {

    private static final List<String> ALLOWED_METHODS = List.of("GET", "POST", "PUT", "DELETE", "OPTIONS");
    private static final List<String> PUBLIC_METHODS = List.of("GET", "OPTIONS");
    private static final String API_PATTERN = "/api/**";
    private static final long MAX_AGE_SECONDS = 3600L;

    /** 对任意来源开放的只读公开端点 */
    private static final List<String> PUBLIC_PATTERNS = List.of(
            "/api/articles/**", "/api/categories", "/api/tags", "/api/settings", "/api/moments",
            "/api/posts.json", "/api/posts.jsonl", "/api/index.json");

    private final AppProperties appProperties;

    @Override
    public void addCorsMappings(final CorsRegistry registry) {
        // 注意：URL 规则按注册顺序取第一个匹配项，公开只读规则必须先于 /api/** 注册
        for (final String pattern : PUBLIC_PATTERNS) {
            registry.addMapping(pattern)
                    .allowedOrigins("*")
                    .allowedMethods(PUBLIC_METHODS.toArray(String[]::new))
                    .allowedHeaders("*")
                    .maxAge(MAX_AGE_SECONDS);
        }
        registry.addMapping(API_PATTERN)
                .allowedOrigins(appProperties.getCors().getAllowedOrigins().toArray(String[]::new))
                .allowedMethods(ALLOWED_METHODS.toArray(String[]::new))
                .allowedHeaders("*")
                .maxAge(MAX_AGE_SECONDS);
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        final CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(appProperties.getCors().getAllowedOrigins());
        configuration.setAllowedMethods(ALLOWED_METHODS);
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setMaxAge(MAX_AGE_SECONDS);

        final CorsConfiguration publicConfiguration = new CorsConfiguration();
        publicConfiguration.setAllowedOrigins(List.of("*"));
        publicConfiguration.setAllowedMethods(PUBLIC_METHODS);
        publicConfiguration.setAllowedHeaders(List.of("*"));
        publicConfiguration.setMaxAge(MAX_AGE_SECONDS);

        final UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // 注意：URL 规则按注册顺序取第一个匹配项，公开只读规则必须先于 /api/** 注册
        for (final String pattern : PUBLIC_PATTERNS) {
            source.registerCorsConfiguration(pattern, publicConfiguration);
        }
        source.registerCorsConfiguration(API_PATTERN, configuration);
        return source;
    }
}
