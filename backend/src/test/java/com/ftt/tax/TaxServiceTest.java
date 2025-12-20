package com.ftt.tax;

import com.ftt.domain.Transaction;
import com.ftt.repo.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaxServiceUnitTest {

    @Mock
    private TransactionRepository txRepo;

    @InjectMocks
    private TaxService taxService;

    private UUID accountId;
    private LocalDate start;
    private LocalDate end;

    @BeforeEach
    void setUp() {
        accountId = UUID.randomUUID();
        start = LocalDate.of(2025, 1, 1);
        end = LocalDate.of(2025, 1, 31);
    }

    @Test
    void testVatLogic_UnderThreshold_2025() {
        // Mocking turnover of €15,000 (Under the €20,000 threshold)
        Transaction tx = new Transaction();
        tx.setType("INCOME");
        tx.setAmountNet(new BigDecimal("15000.00"));
        tx.setAmountVat(new BigDecimal("3825.00")); // 25.5% of 15k

        when(txRepo.findByAccount_IdAndTxDateBetween(eq(accountId), any(), any()))
                .thenReturn(List.of(tx));

        TaxEstimate estimate = taxService.estimate(accountId, start, end);

        // Under €20,000 turnover, VAT due must be 0 in the 2025 system
        assertEquals(0, estimate.vatDue().signum(), "VAT Due should be 0 when turnover < €20,000");
        assertEquals(new BigDecimal("15000.00"), estimate.incomeNet());
    }

    @Test
    void testVatLogic_AboveThreshold_2025() {
        // Mocking turnover of €25,000 (Above the €20,000 threshold)
        Transaction income = new Transaction();
        income.setType("INCOME");
        income.setAmountNet(new BigDecimal("25000.00"));
        income.setAmountVat(new BigDecimal("6375.00")); // 25.5%

        Transaction expense = new Transaction();
        expense.setType("EXPENSE");
        expense.setAmountNet(new BigDecimal("1000.00"));
        expense.setAmountVat(new BigDecimal("255.00")); // 25.5%

        when(txRepo.findByAccount_IdAndTxDateBetween(eq(accountId), any(), any()))
                .thenReturn(List.of(income, expense));

        TaxEstimate estimate = taxService.estimate(accountId, start, end);

        // Above €20,000, VAT liability triggers (6375 - 255 = 6120)
        assertEquals(new BigDecimal("6120.00"), estimate.vatDue(), "VAT Due should be calculated above threshold");
    }

    @Test
    void testIncomeTaxBrackets_2025() {
        // Test a profit of €35,000 to verify progressive brackets
        // Bracket 1: 20k-30k @ 12.6% = 1260
        // Bracket 2: 30k-35k @ 19.0% = 950
        // Total expected: 2210.00
        Transaction tx = new Transaction();
        tx.setType("INCOME");
        tx.setAmountNet(new BigDecimal("35000.00"));
        tx.setAmountVat(BigDecimal.ZERO);

        when(txRepo.findByAccount_IdAndTxDateBetween(eq(accountId), any(), any()))
                .thenReturn(List.of(tx));

        TaxEstimate estimate = taxService.estimate(accountId, start, end);

        assertEquals(new BigDecimal("2210.00"), estimate.estIncomeTax(), "Income tax calculation mismatch for €35k profit");
    }
}