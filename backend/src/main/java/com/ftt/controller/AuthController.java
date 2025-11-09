package com.ftt.controller;

import com.ftt.domain.User;
import com.ftt.repo.UserRepository;
import com.ftt.security.JwtUtil;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtUtil jwt;

    @GetMapping("/ping")
    public String ping() {
        return "Backend is running securely 🚀";
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupReq req) {
        Optional<User> existing = users.findByEmail(req.email);
        if (existing.isPresent()) {
            return ResponseEntity.status(409).body(Map.of("error", "Email already in use"));
        }
        User u = new User();
        // id is assigned in entity default (UUID.randomUUID())
        u.setEmail(req.email.trim().toLowerCase());
        u.setPasswordHash(encoder.encode(req.password));
        u.setFullName(req.fullName == null ? "" : req.fullName.trim());
// ensure role is set
        if (u.getRole() == null) u.setRole("USER");
        users.save(u);
        String access = jwt.generateAccessToken(u.getId().toString());
        String refresh = jwt.generateRefreshToken(u.getId().toString());
        return ResponseEntity.ok(new TokenRes(access, refresh));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginReq req) {
        User u = users.findByEmail(req.email.trim().toLowerCase())
                .orElse(null);
        if (u == null || !encoder.matches(req.password, u.getPasswordHash())) {
            return ResponseEntity.status(401).body(Map.of("error","Invalid credentials"));
        }
        String access = jwt.generateAccessToken(u.getId().toString());
        String refresh = jwt.generateRefreshToken(u.getId().toString());
        return ResponseEntity.ok(new TokenRes(access, refresh));
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody RefreshReq req) {
        try {
            var claims = jwt.parse(req.refreshToken).getBody();
            if (!"refresh".equals(claims.get("typ"))) {
                return ResponseEntity.status(400).body(Map.of("error", "Not a refresh token"));
            }
            String userId = claims.getSubject();
            String newAccess = jwt.generateAccessToken(userId);
            String newRefresh = jwt.generateRefreshToken(userId);
            return ResponseEntity.ok(new TokenRes(newAccess, newRefresh));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(Map.of("error", "Invalid refresh token"));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(Principal principal) {
        UUID userId = UUID.fromString(principal.getName());
        return users.findById(userId)
                .map(u -> {
                    var m = new java.util.LinkedHashMap<String,Object>();
                    m.put("id", u.getId());
                    m.put("email", u.getEmail());
                    if (u.getFullName() != null) m.put("fullName", u.getFullName());
                    if (u.getRole() != null) m.put("role", u.getRole());
                    return ResponseEntity.ok(m);
                })
                .orElse(ResponseEntity.status(404).build());
    }


    @Data public static class SignupReq {
        @Email @NotBlank public String email;
        @NotBlank public String password;
        @NotBlank public String fullName; // ← enforce
    }

    @Data public static class LoginReq {
        @Email @NotBlank public String email;
        @NotBlank public String password;
    }
    @Data public static class RefreshReq { @NotBlank public String refreshToken; }
    public record TokenRes(String accessToken, String refreshToken) {}
}
