package com.example.mobileapp.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import jakarta.annotation.PostConstruct;

/**
 * 数据库配置类
 * 处理不同环境下的数据库连接配置
 */
@Configuration
public class DatabaseConfig {

    /**
     * 开发环境配置 - H2内存数据库
     */
    @Configuration
    @Profile("dev")
    public static class H2DatabaseConfig {
        
        @PostConstruct
        public void init() {
            System.out.println("=================================");
            System.out.println("开发环境启动 - 使用H2内存数据库");
            System.out.println("H2控制台访问地址: http://localhost:8081/h2-console");
            System.out.println("JDBC URL: jdbc:h2:mem:testdb");
            System.out.println("用户名: sa");
            System.out.println("密码: password");
            System.out.println("=================================");
        }
    }

    /**
     * 生产环境配置 - MySQL数据库
     */
    @Configuration
    @Profile({"default", "prod"})
    public static class MySQLDatabaseConfig {
        
        @PostConstruct
        public void init() {
            System.out.println("=================================");
            System.out.println("生产环境启动 - 使用MySQL数据库");
            System.out.println("请确保MySQL服务已启动并创建了mobile_app数据库");
            System.out.println("=================================");
        }
    }
}