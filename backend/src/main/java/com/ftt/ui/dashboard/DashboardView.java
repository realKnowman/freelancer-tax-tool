package com.ftt.ui.dashboard;

import com.ftt.domain.Account;
import com.ftt.domain.Transaction;
import com.ftt.repo.TransactionRepository;
import com.ftt.service.AccountService;
import com.ftt.ui.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.PermitAll;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@PageTitle("Dashboard | Freelancer Tax Tool")
@Route(value = "", layout = MainLayout.class)
@PermitAll
public class DashboardView extends VerticalLayout {

    private final TransactionRepository transactions;
    private final AccountService accountService;
    private final AuthenticationContext authContext;
    
    private final ComboBox<Account> accountSelector = new ComboBox<>("Select Account");
    private final VerticalLayout summaryLayout = new VerticalLayout();
    
    public DashboardView(TransactionRepository transactions, AccountService accountService, AuthenticationContext authContext) {
        this.transactions = transactions;
        this.accountService = accountService;
        this.authContext = authContext;
        
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        
        createHeader();
        createAccountSelector();
        createSummarySection();
        
        loadUserAccounts();
    }

    private void createHeader() {
        H2 title = new H2("Dashboard");
        add(title);
    }

    private void createAccountSelector() {
        accountSelector.setItemLabelGenerator(account ->
                account.getBusinessName() != null
                        ? account.getBusinessName()
                        : "Account " + account.getId().toString().substring(0, 8));
        accountSelector.addValueChangeListener(e -> refreshData());
        accountSelector.setWidthFull();

        Button createAccountBtn = new Button("+ Create Account", e -> createAccount());

        HorizontalLayout accountSection = new HorizontalLayout(accountSelector, createAccountBtn);
        accountSection.setWidthFull();
        accountSection.expand(accountSelector);

        add(accountSection);
    }

    private void createSummarySection() {
        summaryLayout.setPadding(false);
        add(summaryLayout);
    }

    private void loadUserAccounts() {
        authContext.getAuthenticatedUser(UserDetails.class).ifPresent(user -> {
            try {
                UUID userId = UUID.fromString(user.getUsername());
                List<Account> accounts = accountService.listMine(userId);

                accountSelector.setItems(accounts);
                if (!accounts.isEmpty()) {
                    accountSelector.setValue(accounts.get(0));
                } else {
                    showNoAccountsMessage();
                }
            } catch (Exception e) {
                add(new Span("Error loading accounts: " + e.getMessage()));
            }
        });
    }

    private void refreshData() {
        Account selectedAccount = accountSelector.getValue();
        if (selectedAccount == null) {
            summaryLayout.removeAll();
            return;
        }
        
        LocalDate from = LocalDate.now().withDayOfMonth(1);
        LocalDate to = LocalDate.now();
        
        List<Transaction> txs = transactions.findByAccount_IdAndTxDateBetween(
            selectedAccount.getId(), from, to);
            
        displaySummary(txs);
    }
    
    private void displaySummary(List<Transaction> txs) {
        summaryLayout.removeAll();
        
        BigDecimal income = txs.stream()
                .filter(t -> "INCOME".equalsIgnoreCase(t.getType()))
                .map(Transaction::getAmountNet)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
                
        BigDecimal expense = txs.stream()
                .filter(t -> "EXPENSE".equalsIgnoreCase(t.getType()))
                .map(Transaction::getAmountNet)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
                
        BigDecimal profit = income.subtract(expense);
        
        // Summary cards
        H3 summaryTitle = new H3("This Month Summary");
        HorizontalLayout summaryCards = new HorizontalLayout();
        
        summaryCards.add(createSummaryCard("Income", "€" + income, "success"));
        summaryCards.add(createSummaryCard("Expenses", "€" + expense, "error"));
        summaryCards.add(createSummaryCard("Profit", "€" + profit, profit.compareTo(BigDecimal.ZERO) >= 0 ? "success" : "error"));
        
        summaryLayout.add(summaryTitle, summaryCards);
    }

    private VerticalLayout createSummaryCard(String title, String value, String theme) {
        VerticalLayout card = new VerticalLayout();
        card.getStyle()
                .set("border", "1px solid #e0e0e0")
                .set("border-radius", "8px")
                .set("padding", "16px")
                .set("background", "white");

        Span titleSpan = new Span(title);
        titleSpan.getStyle().set("font-size", "14px").set("color", "#666");

        Span valueSpan = new Span(value);
        valueSpan.getStyle().set("font-size", "24px").set("font-weight", "bold");
        if ("success".equals(theme)) {
            valueSpan.getStyle().set("color", "#10b981");
        } else if ("error".equals(theme)) {
            valueSpan.getStyle().set("color", "#ef4444");
        }

        card.add(titleSpan, valueSpan);
        card.setPadding(false);
        card.setSpacing(false);

        return card;
    }

    private void showNoAccountsMessage() {
        summaryLayout.removeAll();
        Span message = new Span("No accounts found. Create an account to get started.");
        Button createBtn = new Button("Create First Account", e -> createAccount());
        summaryLayout.add(message, createBtn);
    }

    private void createAccount() {
        authContext.getAuthenticatedUser(UserDetails.class).ifPresent(user -> {
            try {
                UUID userId = UUID.fromString(user.getUsername());
                Account account = accountService.create(userId, "My Business");
                loadUserAccounts();
                accountSelector.setValue(account);
            } catch (Exception e) {
                add(new Span("Error creating account: " + e.getMessage()));
            }
        });
    }
}
