package com.example.pixelblog.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * MVC 配置：将 /uploads/** 映射到本地上传目录（app.upload.dir）
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final AppProperties appProperties;

    @Override
    public void addResourceHandlers(final ResourceHandlerRegistry registry) {
        final Path uploadDir = Paths.get(appProperties.getUpload().getDir()).toAbsolutePath().normalize();
        String location = uploadDir.toUri().toString();
        if (!location.endsWith("/")) {
            location = location + "/";
        }
        registry.addResourceHandler(appProperties.getUpload().getUrlPrefix() + "/**")
                .addResourceLocations(location);
    }
}
