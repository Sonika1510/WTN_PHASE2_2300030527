package com.example.studentmanagement.auth;

import com.example.studentmanagement.auth.service.AccountBootstrap;
import com.example.studentmanagement.security.SecurityConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import org.springframework.cloud.openfeign.EnableFeignClients;
import com.example.studentmanagement.security.JwtTokenService;
import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableFeignClients
@Import(SecurityConfiguration.class)
public class AuthServiceApplication {
    @Bean
    RequestInterceptor internalAdminToken(JwtTokenService tokens) {
        return template -> template.header(
                "Authorization", "Bearer " + tokens.issue("auth-service@internal", "ADMIN", null));
    }

    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }
}
