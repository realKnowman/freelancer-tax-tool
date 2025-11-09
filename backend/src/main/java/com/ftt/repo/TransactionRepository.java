package com.ftt.repo;

import com.ftt.domain.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {

    // ✅ Corrected version
    List<Transaction> findByAccount_IdAndTxDateBetween(UUID accountId, LocalDate from, LocalDate to);

    // ✅ (optional) simpler version for all account transactions
    List<Transaction> findByAccount_Id(UUID accountId);
}
