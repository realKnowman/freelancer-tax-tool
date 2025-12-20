package com.ftt.web;

import com.ftt.domain.Account;
import com.ftt.domain.Category;
import com.ftt.repo.AccountRepository;
import com.ftt.repo.CategoryRepository;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController @RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryRepository categories;
    private final AccountRepository accounts;

    @Data
    public static class CreateReq {
        public UUID accountId;
        @NotBlank public String type;
        @NotBlank public String name;
        // Updated for 2025 standard rate
        public BigDecimal vatRate = new BigDecimal("25.50");
    }

    @GetMapping
    public List<Category> list(@RequestParam UUID accountId, Principal principal){
        UUID userId = UUID.fromString(principal.getName());
        accounts.findByIdAndUserId(accountId, userId)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        return categories.findByAccountId(accountId);
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody CreateReq req, Principal principal){
        UUID userId = UUID.fromString(principal.getName());
        Account acc = accounts.findByIdAndUserId(req.accountId, userId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        Category c = new Category();
        c.setAccount(acc);
        c.setType(req.type);
        c.setName(req.name);
        c.setVatRate(req.vatRate != null ? req.vatRate : new BigDecimal("25.50"));

        categories.save(c);
        return ResponseEntity.ok(Map.of("id", c.getId()));
    }
}