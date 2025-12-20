package com.ftt.repo;

import com.ftt.domain.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {

    List<Transaction> findByAccount_IdAndTxDateBetween(UUID accountId, LocalDate from, LocalDate to);

    List<Transaction> findByAccount_Id(UUID accountId);

    /**
     * Calculates total net income for a specific account within a date range.
     * Used for monitoring the €20,000 VAT registration threshold.
     */
    @Query("SELECT SUM(t.amountNet) FROM Transaction t " +
            "WHERE t.account.id = :accountId " +
            "AND t.type = 'INCOME' " +
            "AND t.txDate BETWEEN :startDate AND :endDate")
    BigDecimal sumNetIncomeByPeriod(@Param("accountId") UUID accountId,
                                    @Param("startDate") LocalDate startDate,
                                    @Param("endDate") LocalDate endDate);
}