package com.ftt.tax;

import com.ftt.domain.Transaction;
import com.ftt.repo.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TaxService {

    private final TransactionRepository txRepo;

    // The core logic used by Reports and Dashboard
    public TaxEstimate estimate(UUID accountId, LocalDate from, LocalDate to) {
        List<Transaction> txs = txRepo.findByAccount_IdAndTxDateBetween(accountId, from, to);

        BigDecimal incomeNet = sum(txs, "INCOME", Transaction::getAmountNet);
        BigDecimal expenseNet = sum(txs, "EXPENSE", Transaction::getAmountNet);
        BigDecimal profitNet = incomeNet.subtract(expenseNet);

        BigDecimal vatCollected = sum(txs, "INCOME", Transaction::getAmountVat);
        BigDecimal vatPaid     = sum(txs, "EXPENSE", Transaction::getAmountVat);
        BigDecimal vatDue      = vatCollected.subtract(vatPaid);

        BigDecimal estIncomeTax = estimateIncomeTax(profitNet);

        return new TaxEstimate(from, to, incomeNet, expenseNet, profitNet,
                vatCollected, vatPaid, vatDue, estIncomeTax);
    }

    // The method the Controller was looking for
    public TaxEstimate computeMonthly(UUID accountId, YearMonth month) {
        return estimate(accountId, month.atDay(1), month.atEndOfMonth());
    }

    // Used for the Dashboard progress bar (€20,000 limit)
    public BigDecimal getYearlyTurnover(UUID accountId, int year) {
        LocalDate start = LocalDate.of(year, 1, 1);
        LocalDate end = LocalDate.of(year, 12, 31);
        return sum(txRepo.findByAccount_IdAndTxDateBetween(accountId, start, end),
                "INCOME", Transaction::getAmountNet);
    }

    private BigDecimal sum(List<Transaction> txs, String type,
                           java.util.function.Function<Transaction, BigDecimal> getter) {
        return txs.stream()
                .filter(t -> type.equalsIgnoreCase(t.getType()))
                .map(getter)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal estimateIncomeTax(BigDecimal annualProfit) {
        if (annualProfit == null || annualProfit.signum() <= 0) return BigDecimal.ZERO;

        // Simple progressive approximation for Finnish 2025 brackets
        BigDecimal tax = BigDecimal.ZERO;
        if (annualProfit.compareTo(new BigDecimal("20000")) > 0) {
            tax = annualProfit.subtract(new BigDecimal("20000")).multiply(new BigDecimal("0.126"));
        }
        return tax.setScale(2, RoundingMode.HALF_UP);
    }
}