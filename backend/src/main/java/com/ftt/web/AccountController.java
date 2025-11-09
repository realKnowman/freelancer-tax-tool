package com.ftt.web;

import com.ftt.domain.Account;
import com.ftt.service.AccountService;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController @RequestMapping("/accounts")
@RequiredArgsConstructor
public class AccountController {
    private final AccountService service;

    @PostMapping
    public ResponseEntity<?> create(@RequestBody CreateReq req, Principal principal) {
        UUID userId = UUID.fromString(principal.getName());
        var a = service.create(userId, req.businessName);
        return ResponseEntity.ok(Map.of("id", a.getId(), "businessName", a.getBusinessName()));
    }

    @GetMapping
    public List<Account> list(Principal principal) {
        System.out.println("👉 Principal = " + principal);
        if (principal != null) System.out.println("👉 Principal name = " + principal.getName());
        UUID userId = UUID.fromString(principal.getName());
        return service.listMine(userId);
    }

    @Data public static class CreateReq { @NotBlank public String businessName; }
}
