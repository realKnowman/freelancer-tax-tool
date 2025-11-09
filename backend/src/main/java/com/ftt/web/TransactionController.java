package com.ftt.web;

import com.ftt.domain.Transaction;
import com.ftt.service.TransactionService;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController @RequestMapping("/transactions")
@RequiredArgsConstructor
public class TransactionController {
    private final TransactionService service;

    @Data
    public static class CreateReq {
        public UUID accountId;
        @Pattern(regexp="INCOME|EXPENSE") public String type;
        public LocalDate date;
        public BigDecimal amountGross;
        public BigDecimal vatRate;
        public UUID categoryId;
        public String note;
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody CreateReq req, Principal principal){
        UUID userId = UUID.fromString(principal.getName());
        // Let the service enforce account ownership internally (recommended),
        // or check here similarly to TaxController/CategoryController.
        Transaction t = service.create(
                userId, req.accountId, req.type, req.date, req.amountGross, req.vatRate, req.categoryId, req.note
        );
        return ResponseEntity.ok(Map.of("id", t.getId()));
    }

    @GetMapping
    public List<Transaction> list(@RequestParam UUID accountId,
                                  @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                  @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                                  Principal principal) {
        UUID userId = UUID.fromString(principal.getName());
        // Optional ownership check here (or inside service.list)
        return service.list(accountId, from, to);
    }

}
