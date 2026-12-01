package com.example.demo.config;

import com.example.demo.dto.request.RegisterRequest;
import com.example.demo.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "demo.classroom-admin.enabled", havingValue = "true")
class ClassroomAdminSeeder {
    @Bean
    ApplicationRunner seedClassroomAdmin(
        UserService users,
        @Value("${CLASSROOM_ADMIN_USERNAME}") String username,
        @Value("${CLASSROOM_ADMIN_EMAIL}") String email,
        @Value("${CLASSROOM_ADMIN_PASSWORD}") String password
    ) {
        return args -> users.seedFirstAdmin(new RegisterRequest(username, email, password));
    }
}
