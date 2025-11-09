package com.ftt.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

@Component
public class JwtUtil {

    @Value("${jwt.secret}") private String secret;
    @Value("${jwt.issuer:ftt-app}") private String issuer;

    // Keep your existing config style (milliseconds):
    @Value("${jwt.expiration:3600000}")       // 1 hour default
    private long accessExpirationMs;

    @Value("${jwt.refreshExpiration:1209600000}") // 14 days default
    private long refreshExpirationMs;

    private String buildToken(String subject, Map<String,Object> extraClaims, long ttlMs) {
        Instant now = Instant.now();
        JwtBuilder builder = Jwts.builder()
                .setSubject(subject)
                .addClaims(extraClaims == null ? Map.of() : extraClaims)
                .setIssuer(issuer)
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(now.plusMillis(ttlMs)))
                .signWith(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)));
        return builder.compact();
    }

    public String generateAccessToken(String userId) {
        return buildToken(userId, Map.of("typ", "access"), accessExpirationMs);
    }

    public String generateRefreshToken(String userId) {
        return buildToken(userId, Map.of("typ", "refresh"), refreshExpirationMs);
    }

    public Jws<Claims> parse(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)))
                .build()
                .parseClaimsJws(token);
    }
}
