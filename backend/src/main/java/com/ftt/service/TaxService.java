package com.ftt.service;

import com.ftt.domain.Transaction;
import com.ftt.repo.TransactionRepository;
import com.ftt.web.dto.TaxSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

@Service @RequiredArgsConstructor
public class TaxService {
    private final TransactionRepository repo;

    public TaxSummary computeMonthly(UUID accountId, YearMonth ym) {
        var txs = repo.findByAccount_IdAndTxDateBetween(accountId, ym.atDay(1), ym.atEndOfMonth());
        return summarize(txs);
    }

    private TaxSummary summarize(List<Transaction> txs) {
        BigDecimal zero = BigDecimal.ZERO;

        BigDecimal incomeNet = txs.stream().filter(t -> "INCOME".equals(t.getType()))
                .map(Transaction::getAmountNet).reduce(zero, BigDecimal::add);
        BigDecimal expenseNet = txs.stream().filter(t -> "EXPENSE".equals(t.getType()))
                .map(Transaction::getAmountNet).reduce(zero, BigDecimal::add);

        BigDecimal vatSales = txs.stream().filter(t -> "INCOME".equals(t.getType()))
                .map(Transaction::getAmountVat).reduce(zero, BigDecimal::add);
        BigDecimal vatExp = txs.stream().filter(t -> "EXPENSE".equals(t.getType()))
                .map(Transaction::getAmountVat).reduce(zero, BigDecimal::add);

        BigDecimal vatDue = vatSales.subtract(vatExp);
        BigDecimal profit = incomeNet.subtract(expenseNet);

        // MVP naive estimate: 20% on positive profit (replace with bracket config later)
        BigDecimal incomeTax = profit.compareTo(zero) > 0 ? profit.multiply(new BigDecimal("0.20")) : zero;

        return new TaxSummary(incomeNet, expenseNet, vatSales, vatExp, vatDue.max(zero), profit, incomeTax);
    }
}
