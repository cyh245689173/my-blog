package com.example.pixelblog;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 像素风个人博客系统 - 启动类
 * <p>Mapper 扫描见 {@link com.example.pixelblog.config.MybatisMapperConfig}</p>
 */
@SpringBootApplication
public class PixelBlogApplication {

    public static void main(String[] args) {
        SpringApplication.run(PixelBlogApplication.class, args);
    }
}
