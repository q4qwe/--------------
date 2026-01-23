// 项目启动类（必须有）
package com.canteen;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;

/**
 * 项目启动类（排除Spring Security自动配置，避免默认登录）
 */
@SpringBootApplication(exclude = {SecurityAutoConfiguration.class})
public class CampusCanteenApplication {

    public static void main(String[] args) {
        SpringApplication.run(CampusCanteenApplication.class, args);
    }
}