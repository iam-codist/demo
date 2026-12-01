package com.example.demo.config;

import com.example.demo.security.AccountDetailsService;
import com.example.demo.security.SessionAccountFilter;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.ObjectPostProcessor;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.www.BasicAuthenticationConverter;
import org.springframework.security.web.authentication.www.BasicAuthenticationEntryPoint;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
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
        var browserLogin = new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED);
        AuthenticationEntryPoint apiEntryPoint = (request, response, exception) -> {
            var entryPoint = usesBrowserSession(request) ? browserLogin : apiLogin;
            entryPoint.commence(request, response, exception);
        };

        return http
            .csrf(csrf -> csrf.ignoringRequestMatchers(register))
            .authorizeHttpRequests(auth -> auth
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers("/", "/api/exception/divide").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/auth/csrf").permitAll()
                .requestMatchers(register).permitAll()
                .anyRequest().authenticated())
            .addFilterAfter(new SessionAccountFilter(accounts), SecurityContextHolderFilter.class)
            .httpBasic(basic -> basic.authenticationEntryPoint(apiEntryPoint)
                .withObjectPostProcessor(new ObjectPostProcessor<BasicAuthenticationFilter>() {
                    @Override
                    public <T extends BasicAuthenticationFilter> T postProcess(T filter) {
                        var converter = new BasicAuthenticationConverter();
                        // Cached browser credentials must not reauthenticate a signed-out session.
                        filter.setAuthenticationConverter(request ->
                            usesBrowserSession(request) ? null : converter.convert(request));
                        return filter;
                    }
                }))
            .exceptionHandling(errors -> errors.defaultAuthenticationEntryPointFor(apiEntryPoint, paths.matcher("/api/**")))
            .formLogin(Customizer.withDefaults())
            .build();
    }

    private static boolean usesBrowserSession(HttpServletRequest request) {
        String accept = request.getHeader(HttpHeaders.ACCEPT);
        return "XMLHttpRequest".equals(request.getHeader("X-Requested-With"))
            || (accept != null && accept.contains(MediaType.TEXT_HTML_VALUE));
    }

    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
}
