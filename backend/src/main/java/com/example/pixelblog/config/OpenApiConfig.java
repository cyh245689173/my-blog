package com.example.pixelblog.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI 文档元信息（Knife4j 访问路径：/doc.html）
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI pixelBlogOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Pixel Blog API")
                .description("像素风个人博客系统接口文档。公开接口无需登录；/api/admin/** 需 ADMIN 角色的 Bearer Token。"
                        + "统一返回结构：{ code, message, data }，code=0 表示成功。")
                .version("v0.1.0"));
    }
}
