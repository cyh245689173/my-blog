package com.example.pixelblog.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

/**
 * Mapper 扫描配置
 * <p>单独放在 @Configuration 中而不是启动类上：@WebMvcTest 切片不会加载普通 @Configuration，
 * 避免切片测试被迫实例化所有 Mapper（它们依赖 SqlSessionFactory）</p>
 */
@Configuration
@MapperScan("com.example.pixelblog.mapper")
public class MybatisMapperConfig {
}
