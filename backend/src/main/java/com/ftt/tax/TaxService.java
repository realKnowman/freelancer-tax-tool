package com.ftt.tax;

import com.ftt.repo.TransactionRepository;
import com.ftt.domain.Transaction;
import com.ftt.domain.TaxConstants;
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

    /**
     * Comprehensive estimate including Income Tax and VAT Liability checks.
     */
    public TaxEstimate estimate(UUID accountId, LocalDate from, LocalDate to) {
        List<Transaction> txs = txRepo.findByAccount_IdAndTxDateBetween(accountId, from, to);

        BigDecimal incomeNet = sum(txs, "INCOME", Transaction::getAmountNet);
        BigDecimal expenseNet = sum(txs, "EXPENSE", Transaction::getAmountNet);
        BigDecimal profitNet = incomeNet.subtract(expenseNet);

        // Check if user is above the 2025 VAT threshold (€20,000)
        // If they are under, VAT Due is technically 0 unless they voluntarily registered.
        boolean isVatLiable = incomeNet.compareTo(BigDecimal.valueOf(TaxConstants.VAT_REGISTRATION_THRESHOLD)) >= 0;

        BigDecimal vatCollected = sum(txs, "INCOME", Transaction::getAmountVat);
        BigDecimal vatPaid      = sum(txs, "EXPENSE", Transaction::getAmountVat);
        BigDecimal vatDue       = isVatLiable ? vatCollected.subtract(vatPaid) : BigDecimal.ZERO;

        BigDecimal estIncomeTax = estimateIncomeTax(profitNet);

        return new TaxEstimate(from, to, incomeNet, expenseNet, profitNet, vatCollected, vatPaid, vatDue, estIncomeTax);
    }

    /**
     * Legacy support for monthly views, now using the unified estimate logic.
     */
    public TaxEstimate computeMonthly(UUID accountId, YearMonth ym) {
        return estimate(accountId, ym.atDay(1), ym.atEndOfMonth());
    }

    private BigDecimal sum(List<Transaction> txs, String type,
                           java.util.function.Function<Transaction, BigDecimal> getter) {
        return txs.stream()
                .filter(t -> type.equalsIgnoreCase(t.getType()))
                .map(getter)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Updated 2025 Finnish State Tax approximation.
     */
    private BigDecimal estimateIncomeTax(BigDecimal annualProfit) {
        if (annualProfit == null || annualProfit.signum() <= 0) return BigDecimal.ZERO;

        BigDecimal tax = BigDecimal.ZERO;
        BigDecimal remaining = annualProfit;

        // Finnish State Tax Brackets 2025 (Simplified Approximation)
        tax = tax.add(applyBand(remaining, bd(0), bd(20000), p(0)));      // 0%
        tax = tax.add(applyBand(remaining, bd(20000), bd(30000), p(12.6))); // Bracket 1
        tax = tax.add(applyBand(remaining, bd(30000), bd(50000), p(19.0))); // Bracket 2
        tax = tax.add(applyBand(remaining, bd(50000), null, p(34.0)));     // Top Bracket

        return tax.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal applyBand(BigDecimal base, BigDecimal start, BigDecimal end, BigDecimal ratePct) {
        if (base.compareTo(start) <= 0) return BigDecimal.ZERO;
        BigDecimal upper = (end == null) ? base : base.min(end);
        BigDecimal taxable = upper.subtract(start).max(BigDecimal.ZERO);
        return taxable.multiply(ratePct).divide(bd(100), 6, RoundingMode.HALF_UP);
    }

    private static BigDecimal bd(double v) { return BigDecimal.valueOf(v); }
    private static BigDecimal p(double v)  { return BigDecimal.valueOf(v); }
}