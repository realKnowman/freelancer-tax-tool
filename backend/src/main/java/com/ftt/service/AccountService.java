package com.ftt.service;

import com.ftt.domain.Account;
import com.ftt.domain.Category;
import com.ftt.domain.User;
import com.ftt.repo.AccountRepository;
import com.ftt.repo.CategoryRepository;
import com.ftt.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public List<Account> listMine(UUID userId) {
        return accountRepository.findByUserId(userId);
    }

    /**
     * This method resolves the AccountController compilation error
     */
    public Account create(UUID userId, String name) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return createAccount(user, name, null); // Call the main logic
    }

    /**
     * Main logic for creating an account with Finnish defaults
     */
    public Account createAccount(User user, String name, String yTunnus) {
        Account account = new Account();
        account.setUser(user);
        account.setBusinessName(name);
        account.setYTunnus(yTunnus);
        account.setCurrency("EUR");

        Account savedAccount = accountRepository.save(account);
        seedDefaultCategories(savedAccount);

        return savedAccount;
    }

    private void seedDefaultCategories(Account account) {
        saveCategory(account, "Sales (Services)", "INCOME", 25.5);
        saveCategory(account, "Software/SaaS", "EXPENSE", 25.5);
        saveCategory(account, "Office Supplies", "EXPENSE", 25.5);
        saveCategory(account, "Travel/Kilometer allowance", "EXPENSE", 0.0);
    }

    private void saveCategory(Account account, String name, String type, double vat) {
        Category cat = new Category();
        cat.setAccount(account);
        cat.setName(name);
        cat.setType(type);
        cat.setVatRate(BigDecimal.valueOf(vat));
        categoryRepository.save(cat);
    }
}