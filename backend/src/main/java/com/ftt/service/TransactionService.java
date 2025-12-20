package com.ftt.service;

import com.ftt.domain.*;
import com.ftt.repo.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service @RequiredArgsConstructor
public class TransactionService {
    private final TransactionRepository txRepo;
    private final AccountRepository accountRepo;
    private final CategoryRepository categoryRepo;

    @Transactional
    public Transaction create(UUID userId, UUID accountId, String type, LocalDate date,
                              BigDecimal amountGross, BigDecimal vatRate, UUID categoryId, String note) {
        Account acc = accountRepo.findByIdAndUserId(accountId, userId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        // Use 2025 Standard Rate as default (25.5%)
        BigDecimal rate = Optional.ofNullable(vatRate).orElse(new BigDecimal("25.50"));

        // Correct VAT Extraction formula for Finnish receipts: Gross * (rate / (100 + rate))
        BigDecimal divisor = new BigDecimal("100.00").add(rate);
        BigDecimal vat = amountGross.multiply(rate).divide(divisor, 2, RoundingMode.HALF_UP);
        BigDecimal net = amountGross.subtract(vat);

        Transaction tx = new Transaction();
        tx.setAccount(acc);
        tx.setType(type);
        tx.setTxDate(date);
        tx.setAmountGross(amountGross);
        tx.setVatRate(rate);
        tx.setAmountVat(vat);
        tx.setAmountNet(net);
        if (categoryId != null) {
            tx.setCategory(categoryRepo.findById(categoryId).orElse(null));
        }
        tx.setNote(note);
        return txRepo.save(tx);
    }

    public List<Transaction> list(UUID accountId, LocalDate from, LocalDate to) {
        return txRepo.findByAccount_IdAndTxDateBetween(accountId, from, to);
    }
}