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
                        .withUsername(u.getEmail())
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

        // --- Relax CSP so Vaadin scripts can run ---
        http.headers(headers -> headers
                .contentSecurityPolicy(csp -> csp.policyDirectives(
                        "default-src 'self'; " +
                                "script-src 'self' 'unsafe-inline' 'unsafe-eval'; " +
                                "style-src 'self' 'unsafe-inline'; " +
                                "img-src 'self' data:; " +
                                "font-src 'self' data:; " +
                                "connect-src 'self'; " +
                                "frame-ancestors 'self'; " +
                                "base-uri 'self';"))
                .frameOptions(frame -> frame.sameOrigin())
        );

        // --- Whitelist ALL static and Vaadin resources ---
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers(
                        "/VAADIN/**",
                        "/frontend/**",
                        "/webjars/**",
                        "/images/**",
                        "/icons/**",
                        "/manifest.webmanifest",
                        "/sw.js",
                        "/offline.html",
                        "/favicon.ico",
                        "/signup",
                        "/auth/**",
                        "/error"
                ).permitAll()
        );

        // --- Configure Vaadin login view ---
        setLoginView(http, LoginView.class);

        // --- Let Vaadin secure everything else ---
        super.configure(http);
    }
}
