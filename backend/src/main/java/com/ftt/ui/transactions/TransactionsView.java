package com.ftt.ui.transactions;

import com.ftt.domain.Account;
import com.ftt.domain.Category;
import com.ftt.domain.Transaction;
import com.ftt.service.AccountService;
import com.ftt.service.TransactionService;
import com.ftt.repo.CategoryRepository;
import com.ftt.ui.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.security.PermitAll;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@PageTitle("Transactions")
@Route(value = "transactions", layout = MainLayout.class)
@PermitAll
@RequiredArgsConstructor
public class TransactionsView extends VerticalLayout {

    private final TransactionService txService;
    private final AccountService accountService;
    private final CategoryRepository categoryRepository;
    private final AuthenticationContext authContext;

    private final ComboBox<Account> accountSelector = new ComboBox<>("Account");
    private final Grid<Transaction> grid = new Grid<>(Transaction.class, false);
    private final DatePicker fromDate = new DatePicker("From", LocalDate.now().withDayOfMonth(1));
    private final DatePicker toDate = new DatePicker("To", LocalDate.now());
    private final Button refreshButton = new Button("Refresh", e -> refreshTransactions());
    private final Button addButton = new Button("+ Add Transaction", e -> openTransactionDialog(null));

    private UUID currentUserId;

    @PostConstruct
    private void init() {
        setSizeFull();
        setPadding(true);

        getCurrentUserId();
        setupComponents();
        setupGrid();
        loadUserAccounts();
    }

    private void getCurrentUserId() {
        authContext.getAuthenticatedUser(UserDetails.class).ifPresent(user -> {
            try {
                currentUserId = UUID.fromString(user.getUsername());
            } catch (Exception e) {
                Notification.show("Authentication error: " + e.getMessage());
            }
        });
    }

    private void setupComponents() {
        H2 title = new H2("Transactions");

        accountSelector.setItemLabelGenerator(account ->
                account.getBusinessName() != null
                        ? account.getBusinessName()
                        : "Account " + account.getId().toString().substring(0, 8));
        accountSelector.addValueChangeListener(e -> refreshTransactions());
        accountSelector.setWidthFull();

        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.add(accountSelector, fromDate, toDate, refreshButton, addButton);
        toolbar.setWidthFull();
        toolbar.expand(accountSelector);
        toolbar.setAlignItems(Alignment.END);

        add(title, toolbar);
    }

    private void setupGrid() {
        grid.addColumn(Transaction::getType).setHeader("Type").setAutoWidth(true);
        grid.addColumn(Transaction::getTxDate).setHeader("Date").setAutoWidth(true);
        grid.addColumn(t -> "€" + t.getAmountGross().toPlainString()).setHeader("Gross").setAutoWidth(true);
        grid.addColumn(t -> "€" + t.getAmountVat().toPlainString()).setHeader("VAT").setAutoWidth(true);
        grid.addColumn(t -> "€" + t.getAmountNet().toPlainString()).setHeader("Net").setAutoWidth(true);
        grid.addColumn(Transaction::getNote).setHeader("Note").setFlexGrow(1);

        grid.addComponentColumn(transaction -> {
            Button editBtn = new Button("Edit", e -> openTransactionDialog(transaction));
            editBtn.addThemeVariants(ButtonVariant.LUMO_SMALL);
            return editBtn;
        }).setHeader("Actions").setAutoWidth(true);

        grid.setWidthFull();
        add(grid);
    }

    private void loadUserAccounts() {
        if (currentUserId == null) return;

        try {
            List<Account> accounts = accountService.listMine(currentUserId);
            accountSelector.setItems(accounts);

            if (!accounts.isEmpty()) {
                accountSelector.setValue(accounts.get(0));
            }
        } catch (Exception e) {
            Notification.show("Error loading accounts: " + e.getMessage());
        }
    }

    private void refreshTransactions() {
        Account selectedAccount = accountSelector.getValue();
        if (selectedAccount == null) {
            grid.setItems();
            return;
        }

        try {
            List<Transaction> transactions = txService.list(
                    selectedAccount.getId(),
                    fromDate.getValue(),
                    toDate.getValue()
            );
            grid.setItems(transactions);
        } catch (Exception e) {
            Notification.show("Error loading transactions: " + e.getMessage());
            grid.setItems();
        }
    }

    private void openTransactionDialog(Transaction transaction) {
        Account selectedAccount = accountSelector.getValue();
        if (selectedAccount == null) {
            Notification.show("Please select an account first");
            return;
        }

        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(transaction == null ? "Add Transaction" : "Edit Transaction");
        dialog.setModal(true);
        dialog.setResizable(true);
        dialog.setWidth("500px");

        FormLayout formLayout = createTransactionForm(transaction, selectedAccount, dialog);
        dialog.add(formLayout);
        dialog.open();
    }

    private FormLayout createTransactionForm(Transaction transaction, Account account, Dialog dialog) {
        FormLayout form = new FormLayout();

        ComboBox<String> typeField = new ComboBox<>("Type");
        typeField.setItems("INCOME", "EXPENSE");
        typeField.setValue(transaction != null ? transaction.getType() : "INCOME");
        typeField.setRequiredIndicatorVisible(true);

        DatePicker dateField = new DatePicker("Date");
        dateField.setValue(transaction != null ? transaction.getTxDate() : LocalDate.now());
        dateField.setRequiredIndicatorVisible(true);

        NumberField grossAmountField = new NumberField("Gross Amount (€)");
        grossAmountField.setValue(transaction != null ? transaction.getAmountGross().doubleValue() : 0.0);
        grossAmountField.setRequiredIndicatorVisible(true);
        grossAmountField.setMin(0);

        NumberField vatRateField = new NumberField("VAT Rate (%)");
        vatRateField.setValue(transaction != null ? transaction.getVatRate().doubleValue() : 24.0);
        vatRateField.setRequiredIndicatorVisible(true);
        vatRateField.setMin(0);
        vatRateField.setMax(100);

        ComboBox<Category> categoryField = new ComboBox<>("Category");
        List<Category> categories = categoryRepository.findByAccount_IdAndType(account.getId(),
                typeField.getValue());
        categoryField.setItems(categories);
        categoryField.setItemLabelGenerator(Category::getName);
        if (transaction != null) {
            categoryField.setValue(transaction.getCategory());
        }

        typeField.addValueChangeListener(e -> {
            List<Category> newCategories = categoryRepository.findByAccount_IdAndType(
                    account.getId(), e.getValue());
            categoryField.setItems(newCategories);
            categoryField.setValue(null);
        });

        TextArea noteField = new TextArea("Note");
        noteField.setValue(transaction != null
                ? (transaction.getNote() != null ? transaction.getNote() : "")
                : "");

        Button saveButton = new Button("Save", e -> {
            try {
                txService.create(
                        currentUserId,
                        account.getId(),
                        typeField.getValue(),
                        dateField.getValue(),
                        BigDecimal.valueOf(grossAmountField.getValue()),
                        BigDecimal.valueOf(vatRateField.getValue()),
                        categoryField.getValue() != null ? categoryField.getValue().getId() : null,
                        noteField.getValue()
                );

                Notification.show("Transaction saved successfully!");
                dialog.close();
                refreshTransactions();
            } catch (Exception ex) {
                Notification.show("Error saving transaction: " + ex.getMessage());
            }
        });
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancelButton = new Button("Cancel", e -> dialog.close());

        form.add(typeField, dateField, grossAmountField, vatRateField,
                categoryField, noteField, new HorizontalLayout(saveButton, cancelButton));

        return form;
    }
}
