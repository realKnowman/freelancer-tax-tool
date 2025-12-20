package com.ftt.security;

import com.ftt.repo.UserRepository;
import com.ftt.ui.auth.LoginView;
import com.vaadin.flow.spring.security.VaadinWebSecurity;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig extends VaadinWebSecurity {

    private final UserRepository users;

    @Bean
    public UserDetailsService userDetailsService() {
        return username -> users.findByEmail(username.trim().toLowerCase())
                .map(u -> org.springframework.security.core.userdetails.User
                        .withUsername(u.getId().toString()) // Use UUID string as principal name
                        .password(u.getPasswordHash())
                        .roles(u.getRole() == null ? "USER" : u.getRole())
                        .build())
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        // --- Enhanced CSP for Reports and PDF Previews ---
        http.headers(headers -> headers
                .contentSecurityPolicy(csp -> csp.policyDirectives(
                        "default-src 'self'; " +
                                "script-src 'self' 'unsafe-inline' 'unsafe-eval'; " +
                                "style-src 'self' 'unsafe-inline'; " +
                                "img-src 'self' data:; " +
                                "font-src 'self' data:; " +
                                "connect-src 'self'; " +
                                "frame-ancestors 'self'; " +
                                "object-src 'self'; " + // Allow PDF objects
                                "base-uri 'self';"))
                .frameOptions(frame -> frame.sameOrigin())
        );

        // --- Endpoint Whitelisting ---
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers(
                        "/VAADIN/**", "/frontend/**", "/webjars/**",
                        "/signup", "/auth/**", "/error", "/favicon.ico"
                ).permitAll()
                .requestMatchers("/tax/**").authenticated() // Secure 2025 tax logic
                .requestMatchers("/reports/**").authenticated() // Secure report generation
        );

        setLoginView(http, LoginView.class);
        super.configure(http);
    }
}