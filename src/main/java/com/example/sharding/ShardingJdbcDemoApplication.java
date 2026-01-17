package com.example.sharding;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * ShardingJDBC Demo 应用启动类
 */
@SpringBootApplication
public class ShardingJdbcDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShardingJdbcDemoApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("ShardingJDBC Demo 应用启动成功！");
        System.out.println("访问地址: http://localhost:8080");
        System.out.println("API 文档: http://localhost:8080/api/users");
        System.out.println("========================================\n");
    }
}
