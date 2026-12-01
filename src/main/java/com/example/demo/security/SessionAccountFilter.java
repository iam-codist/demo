package com.example.demo.security;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

// Basic authentication checks the database on login. Form login also needs to
// notice changes to an account while the browser holds an authenticated session.
public class SessionAccountFilter extends OncePerRequestFilter {
    private final AccountDetailsService accounts;
    private final SecurityContextLogoutHandler logout = new SecurityContextLogoutHandler();

    public SessionAccountFilter(AccountDetailsService accounts) { this.accounts = accounts; }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserDetails previous) {
            try {
                UserDetails current = accounts.loadUserByUsername(previous.getUsername());
                if (!current.isEnabled() || !current.getAuthorities().equals(previous.getAuthorities())) {
                    logout.logout(request, response, authentication);
                }
            } catch (UsernameNotFoundException removedAccount) {
                logout.logout(request, response, authentication);
            }
        }
        chain.doFilter(request, response);
    }
}
