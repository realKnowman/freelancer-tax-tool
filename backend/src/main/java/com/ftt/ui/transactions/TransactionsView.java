package com.ftt.ui.transactions;

import com.ftt.domain.Account;
import com.ftt.domain.Category;
import com.ftt.domain.Transaction;
import com.ftt.repo.CategoryRepository;
import com.ftt.service.AccountService;
import com.ftt.service.TransactionService;
import com.ftt.ui.MainLayout;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.PermitAll;
import org.springframework.security.core.userdetails.UserDetails;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import com.vaadin.flow.component.button.Button;

@PageTitle("Transactions | 2025 Tax Tool")
@Route(value = "transactions", layout = MainLayout.class)
@PermitAll
public class TransactionsView extends VerticalLayout {

    private final TransactionService transactionService;
    private final AccountService accountService;
    private final CategoryRepository categoryRepo;
    private final AuthenticationContext authContext;

    private final Grid<Transaction> grid = new Grid<>(Transaction.class, false);
    private final ComboBox<Account> accountSelector = new ComboBox<>("Select Account");

    public TransactionsView(TransactionService transactionService, AccountService accountService,
                            CategoryRepository categoryRepo, AuthenticationContext authContext) {
        this.transactionService = transactionService;
        this.accountService = accountService;
        this.categoryRepo = categoryRepo;
        this.authContext = authContext;

        addClassNames(LumoUtility.Padding.LARGE);
        setSizeFull();

        setupHeader();
        setupGrid();

        add(grid);
        loadAccounts();
    }

    private void setupHeader() {
        HorizontalLayout header = new HorizontalLayout();
        header.setWidthFull();
        header.setAlignItems(Alignment.BASELINE);

        H2 title = new H2("Transactions");
        title.addClassNames(LumoUtility.Margin.Right.AUTO, LumoUtility.TextColor.PRIMARY);

        accountSelector.setItemLabelGenerator(Account::getBusinessName);
        accountSelector.addValueChangeListener(e -> refreshGrid());

        Button addBtn = new Button("Add Transaction", VaadinIcon.PLUS.create());
        addBtn.addThemeName("primary");
        addBtn.addClickListener(e -> openTransactionDialog());

        header.add(title, accountSelector, addBtn);
        add(header);
    }

    private void setupGrid() {
        grid.addThemeVariants(GridVariant.LUMO_NO_BORDER, GridVariant.LUMO_ROW_STRIPES);

        grid.addColumn(Transaction::getTxDate).setHeader("Date").setAutoWidth(true);

        grid.addColumn(new ComponentRenderer<>(tx -> {
            Span type = new Span(tx.getType());
            if ("INCOME".equals(tx.getType())) {
                type.getElement().getThemeList().add("badge success");
            } else {
                type.getElement().getThemeList().add("badge error");
            }
            return type;
        })).setHeader("Type").setAutoWidth(true);

        grid.addColumn(tx -> tx.getCategory() != null ? tx.getCategory().getName() : "-").setHeader("Category");
        grid.addColumn(tx -> "€" + tx.getAmountGross()).setHeader("Gross").setTextAlign(com.vaadin.flow.component.grid.ColumnTextAlign.END);
        grid.addColumn(tx -> "€" + tx.getAmountVat()).setHeader("VAT (25.5%)").setTextAlign(com.vaadin.flow.component.grid.ColumnTextAlign.END);
        grid.addColumn(tx -> "€" + tx.getAmountNet()).setHeader("Net").setTextAlign(com.vaadin.flow.component.grid.ColumnTextAlign.END);
        grid.addColumn(Transaction::getNote).setHeader("Note");
    }

    private void openTransactionDialog() {
        if (accountSelector.getValue() == null) {
            Notification.show("Please select an account first");
            return;
        }

        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("New Transaction (2025 Rules)");

        VerticalLayout form = new VerticalLayout();

        ComboBox<String> type = new ComboBox<>("Type", "INCOME", "EXPENSE");
        type.setValue("INCOME");

        DatePicker date = new DatePicker("Date", LocalDate.now());

        BigDecimalField gross = new BigDecimalField("Gross Amount (€)");

        // Defaulting to the new 2025 Finnish rate
        BigDecimalField vatRate = new BigDecimalField("VAT Rate (%)");
        vatRate.setValue(new BigDecimal("25.5"));

        ComboBox<Category> catCombo = new ComboBox<>("Category");
        catCombo.setItems(categoryRepo.findByAccountId(accountSelector.getValue().getId()));
        catCombo.setItemLabelGenerator(Category::getName);

        TextField note = new TextField("Note/Reference");

        form.add(type, date, gross, vatRate, catCombo, note);
        dialog.add(form);

        Button save = new Button("Save", e -> {
            authContext.getAuthenticatedUser(UserDetails.class).ifPresent(user -> {
                transactionService.create(
                        UUID.fromString(user.getUsername()),
                        accountSelector.getValue().getId(),
                        type.getValue(),
                        date.getValue(),
                        gross.getValue(),
                        vatRate.getValue(),
                        catCombo.getValue() != null ? catCombo.getValue().getId() : null,
                        note.getValue()
                );
                refreshGrid();
                dialog.close();
                Notification.show("Transaction Saved");
            });
        });
        save.addThemeName("primary");

        dialog.getFooter().add(new Button("Cancel", e -> dialog.close()), save);
        dialog.open();
    }

    private void refreshGrid() {
        if (accountSelector.getValue() != null) {
            grid.setItems(transactionService.list(accountSelector.getValue().getId(),
                    LocalDate.now().minusYears(1), LocalDate.now().plusDays(1)));
        }
    }

    private void loadAccounts() {
        authContext.getAuthenticatedUser(UserDetails.class).ifPresent(user -> {
            var accounts = accountService.listMine(UUID.fromString(user.getUsername()));
            accountSelector.setItems(accounts);
            if (!accounts.isEmpty()) accountSelector.setValue(accounts.get(0));
        });
    }
}