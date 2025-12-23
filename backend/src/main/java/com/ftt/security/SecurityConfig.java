package com.ftt.security;

import com.ftt.repo.UserRepository;
import com.ftt.ui.auth.LoginView;
import com.vaadin.flow.spring.security.VaadinWebSecurity;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig extends VaadinWebSecurity {

    private final UserRepository users;
    private final JwtAuthFilter jwtAuthFilter; // Add this to secure API endpoints

    @Bean
    public UserDetailsService userDetailsService() {
        return username -> users.findByEmail(username.trim().toLowerCase())
                .map(u -> org.springframework.security.core.userdetails.User
                        .withUsername(u.getId().toString())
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
        // --- 1. Content Security Policy (For PDF Reports) ---
        http.headers(headers -> headers
                .contentSecurityPolicy(csp -> csp.policyDirectives(
                        "default-src 'self'; " +
                                "script-src 'self' 'unsafe-inline' 'unsafe-eval'; " +
                                "style-src 'self' 'unsafe-inline'; " +
                                "img-src 'self' data:; " +
                                "font-src 'self' data:; " +
                                "connect-src 'self'; " +
                                "object-src 'self'; " + // Required to display PDF previews
                                "frame-ancestors 'self';"))
        );

        // --- 2. Public and Secured Routes ---
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers(
                        "/VAADIN/**", "/frontend/**", "/webjars/**",
                        "/signup", "/auth/**", "/error", "/favicon.ico"
                ).permitAll()
                .requestMatchers("/tax/**", "/reports/**").authenticated()
        );

        // --- 3. JWT Filter Integration ---
        // Ensures your external API calls work with the Bearer token
        http.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        // --- 4. Vaadin Login Config ---
        setLoginView(http, LoginView.class);
        super.configure(http);
    }
}