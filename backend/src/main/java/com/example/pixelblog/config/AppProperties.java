package com.example.pixelblog.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 应用自定义配置（application.yml 中 app.* 前缀）
 */
@Data
@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    /** 文件上传 */
    private Upload upload = new Upload();

    /** 跨域 */
    private Cors cors = new Cors();

    /** JWT 认证 */
    private Jwt jwt = new Jwt();

    @Data
    public static class Upload {

        /** 本地存储根目录（相对路径以进程工作目录为基准） */
        private String dir = "./uploads";

        /** 对外访问 URL 前缀 */
        private String urlPrefix = "/uploads";
    }

    @Data
    public static class Cors {

        /** 允许的跨域来源（逗号分隔） */
        private List<String> allowedOrigins = List.of("http://localhost:5173");
    }

    @Data
    public static class Jwt {

        /** HMAC-SHA256 签名密钥（至少 32 字节） */
        private String secret = "please-change-me-to-a-long-random-secret-string-0123456789";

        /** Token 有效期（秒），默认 24 小时 */
        private long expirationSeconds = 86400;
    }
}
