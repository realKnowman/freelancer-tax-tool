package com.ftt.security;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Component
@Profile("dev") // <-- only active if you run with --spring.profiles.active=dev
public class DevUserFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        var req = (HttpServletRequest) request;
        var hdr = req.getHeader("X-User-Id");
        if (hdr != null) {
            try {
                UUID.fromString(hdr);
                var auth = new UsernamePasswordAuthenticationToken(hdr, null, List.of());
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (IllegalArgumentException ignored) {}
        }
        chain.doFilter(request, response);
    }
}
