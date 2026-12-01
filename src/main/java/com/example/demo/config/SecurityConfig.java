package com.example.demo.config;

import com.example.demo.security.AccountDetailsService;
import com.example.demo.security.SessionAccountFilter;
import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationEntryPoint;
import org.springframework.security.web.context.SecurityContextHolderFilter;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, AccountDetailsService accounts) throws Exception {
        var paths = PathPatternRequestMatcher.withDefaults();
        var register = paths.matcher(HttpMethod.POST, "/api/auth/register");
        var apiLogin = new BasicAuthenticationEntryPoint();
        apiLogin.setRealmName("Student Management");
        apiLogin.afterPropertiesSet();

        return http
            .csrf(csrf -> csrf.ignoringRequestMatchers(register))
            .authorizeHttpRequests(auth -> auth
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers("/", "/api/exception/divide").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/auth/csrf").permitAll()
                .requestMatchers(register).permitAll()
                .anyRequest().authenticated())
            .addFilterAfter(new SessionAccountFilter(accounts), SecurityContextHolderFilter.class)
            .httpBasic(basic -> basic.authenticationEntryPoint(apiLogin))
            .exceptionHandling(errors -> errors.defaultAuthenticationEntryPointFor(apiLogin, paths.matcher("/api/**")))
            .formLogin(Customizer.withDefaults())
            .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
}
