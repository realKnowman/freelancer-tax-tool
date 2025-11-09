package com.ftt.tax;

import com.ftt.repo.TransactionRepository;
import com.ftt.domain.Transaction;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TaxService {

    private final TransactionRepository txRepo;

    public TaxEstimate estimate(UUID accountId, LocalDate from, LocalDate to) {
        List<Transaction> txs = txRepo.findByAccount_IdAndTxDateBetween(accountId, from, to);

        BigDecimal incomeNet = sum(txs, "INCOME", Transaction::getAmountNet);
        BigDecimal expenseNet = sum(txs, "EXPENSE", Transaction::getAmountNet);

        BigDecimal profitNet = incomeNet.subtract(expenseNet);

        BigDecimal vatCollected = sum(txs, "INCOME", Transaction::getAmountVat);   // output VAT
        BigDecimal vatPaid     = sum(txs, "EXPENSE", Transaction::getAmountVat);  // input VAT
        BigDecimal vatDue      = vatCollected.subtract(vatPaid);

        BigDecimal estIncomeTax = estimateIncomeTax(profitNet);

        return new TaxEstimate(from, to, incomeNet, expenseNet, profitNet, vatCollected, vatPaid, vatDue, estIncomeTax);
    }

    private BigDecimal sum(List<Transaction> txs, String type,
                           java.util.function.Function<Transaction, BigDecimal> getter) {
        return txs.stream()
                .filter(t -> type.equalsIgnoreCase(t.getType()))
                .map(getter)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Simplified progressive brackets (MVP placeholder):
     *  - 0%     : 0 – 12,000
     *  - 12%    : 12,000 – 20,000
     *  - 19%    : 20,000 – 40,000
     *  - 30%    : 40,000 – 80,000
     *  - 34%    : 80,000+
     */
    private BigDecimal estimateIncomeTax(BigDecimal annualProfit) {
        if (annualProfit == null || annualProfit.signum() <= 0) return BigDecimal.ZERO;

        BigDecimal tax = BigDecimal.ZERO;
        BigDecimal remaining = annualProfit;

        tax = tax.add(applyBand(remaining, bd(0), bd(12000), p(0)));
        tax = tax.add(applyBand(remaining, bd(12000), bd(20000), p(12)));
        tax = tax.add(applyBand(remaining, bd(20000), bd(40000), p(19)));
        tax = tax.add(applyBand(remaining, bd(40000), bd(80000), p(30)));
        tax = tax.add(applyBand(remaining, bd(80000), null, p(34)));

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
