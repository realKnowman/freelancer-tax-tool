package com.ftt.service;

import com.ftt.domain.Account;
import com.ftt.domain.User;
import com.ftt.repo.AccountRepository;
import com.ftt.repo.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service @RequiredArgsConstructor
public class AccountService {
    private final AccountRepository accounts;
    private final UserRepository users;

    @Transactional
    public Account create(UUID userId, String businessName) {
        User user = users.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Account a = new Account();
        a.setUser(user);
        a.setBusinessName(businessName);
        return accounts.save(a);
    }

    // RLS ensures only the caller's rows are visible
    public List<Account> listMine(UUID userId) {
        return accounts.findByUserId(userId);
    }
}
