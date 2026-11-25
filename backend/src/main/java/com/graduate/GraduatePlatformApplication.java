package com.graduate;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 宁大科院毕业生信息跟踪与服务平台 启动类
 */
@SpringBootApplication
@MapperScan("com.graduate.mapper")
public class GraduatePlatformApplication {
    public static void main(String[] args) {
        SpringApplication.run(GraduatePlatformApplication.class, args);
    }
}
