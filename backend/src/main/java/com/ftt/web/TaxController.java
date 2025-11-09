

package com.ftt.web;

import com.ftt.repo.AccountRepository;
import com.ftt.service.TaxService;
import com.ftt.web.dto.TaxSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.YearMonth;
import java.util.UUID;

@RestController @RequestMapping("/tax")
@RequiredArgsConstructor
public class TaxController {
    private final TaxService tax;
    private final AccountRepository accounts;

    @GetMapping("/summary")
    public TaxSummary summary(@RequestParam UUID accountId,
                              @RequestParam String month, // "YYYY-MM"
                              Principal principal) {
        UUID userId = UUID.fromString(principal.getName());
        accounts.findByIdAndUserId(accountId, userId)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        return tax.computeMonthly(accountId, YearMonth.parse(month));
    }
}
