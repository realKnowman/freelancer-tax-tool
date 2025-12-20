package com.ftt.web;

import com.ftt.repo.AccountRepository;
import com.ftt.tax.TaxService;
import com.ftt.tax.TaxEstimate;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.YearMonth;
import java.util.UUID;

@RestController
@RequestMapping("/tax")
@RequiredArgsConstructor
public class TaxController {

    // Using the unified service from the tax package
    private final TaxService taxService;
    private final AccountRepository accounts;

    /**
     * Returns a full tax estimate for the requested month.
     */
    @GetMapping("/summary")
    public TaxEstimate summary(@RequestParam UUID accountId,
                               @RequestParam String month, // "YYYY-MM"
                               Principal principal) {

        UUID userId = UUID.fromString(principal.getName());

        // Ownership check
        accounts.findByIdAndUserId(accountId, userId)
                .orElseThrow(() -> new RuntimeException("Account not found or access denied"));

        return taxService.computeMonthly(accountId, YearMonth.parse(month));
    }
}