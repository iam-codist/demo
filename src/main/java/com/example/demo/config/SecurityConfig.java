package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;

import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {


    // Configure endpoint security
    @Bean
    public SecurityFilterChain securityFilterChain(
        HttpSecurity http) throws Exception {

        http

            // Exclude public registration from CSRF checks
            // for our local REST API exercise
            .csrf(csrf -> csrf
                .ignoringRequestMatchers(
                    "/api/auth/register"
                )
            )

            // Configure authorization rules
            .authorizeHttpRequests(auth -> auth

                // Public endpoints
                .requestMatchers(
                    "/",
                    "/api/exception/divide"
                ).permitAll()

                // Public user registration
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/auth/register"
                ).permitAll()

                // Protect remaining endpoints
                .anyRequest().authenticated()
            )

            // Enable Basic Authentication
            .httpBasic(Customizer.withDefaults())

            // Enable browser login
            .formLogin(Customizer.withDefaults());

        return http.build();
    }


    // Configure BCrypt password hashing
    @Bean
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder();
    }
}
