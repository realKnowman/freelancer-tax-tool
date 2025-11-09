package com.ftt.ui.categories;

import com.ftt.domain.Account;
import com.ftt.domain.Category;
import com.ftt.repo.CategoryRepository;
import com.ftt.service.AccountService;
import com.ftt.ui.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.security.PermitAll;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@PageTitle("Categories")
@Route(value = "categories", layout = MainLayout.class)
@PermitAll
@RequiredArgsConstructor
public class CategoriesView extends VerticalLayout {

    private final AccountService accountService;
    private final CategoryRepository categoryRepository;
    private final AuthenticationContext authContext;

    private final ComboBox<Account> accountSelector = new ComboBox<>("Account");
    private final Grid<Category> grid = new Grid<>(Category.class, false);
    private final Button addButton = new Button("+ Add Category", e -> openCategoryDialog(null));

    private UUID currentUserId;

    // ✅ Use @PostConstruct instead of a manual constructor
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
        H2 title = new H2("Categories");

        accountSelector.setItemLabelGenerator(account ->
                account.getBusinessName() != null
                        ? account.getBusinessName()
                        : "Account " + account.getId().toString().substring(0, 8));
        accountSelector.addValueChangeListener(e -> refreshCategories());
        accountSelector.setWidthFull();

        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout toolbar = new HorizontalLayout(accountSelector, addButton);
        toolbar.setWidthFull();
        toolbar.expand(accountSelector);
        toolbar.setAlignItems(Alignment.END);

        add(title, toolbar);
    }

    private void setupGrid() {
        grid.addColumn(Category::getType).setHeader("Type").setAutoWidth(true);
        grid.addColumn(Category::getName).setHeader("Name").setAutoWidth(true);
        grid.addColumn(category -> category.getVatRate() + "%").setHeader("VAT Rate").setAutoWidth(true);
        grid.addColumn(category -> category.getIsActive() ? "Active" : "Inactive").setHeader("Status").setAutoWidth(true);

        grid.addComponentColumn(category -> {
            Button editBtn = new Button("Edit", e -> openCategoryDialog(category));
            editBtn.addThemeVariants(ButtonVariant.LUMO_SMALL);

            Button toggleBtn = new Button(
                    category.getIsActive() ? "Deactivate" : "Activate",
                    e -> toggleCategory(category)
            );
            toggleBtn.addThemeVariants(ButtonVariant.LUMO_SMALL,
                    category.getIsActive() ? ButtonVariant.LUMO_ERROR : ButtonVariant.LUMO_SUCCESS);

            HorizontalLayout actions = new HorizontalLayout(editBtn, toggleBtn);
            actions.setSpacing(true);
            return actions;
        }).setHeader("Actions").setAutoWidth(true);

        grid.setWidthFull();
        add(grid);
    }

    private void loadUserAccounts() {
        if (currentUserId == null) return;

        try {
            List<Account> accounts = accountService.listMine(currentUserId);
            accountSelector.setItems(accounts);
            if (!accounts.isEmpty()) accountSelector.setValue(accounts.get(0));
        } catch (Exception e) {
            Notification.show("Error loading accounts: " + e.getMessage());
        }
    }

    private void refreshCategories() {
        Account selectedAccount = accountSelector.getValue();
        if (selectedAccount == null) {
            grid.setItems();
            return;
        }
        try {
            List<Category> categories = categoryRepository.findByAccountId(selectedAccount.getId());
            grid.setItems(categories);
        } catch (Exception e) {
            Notification.show("Error loading categories: " + e.getMessage());
            grid.setItems();
        }
    }

    private void toggleCategory(Category category) {
        try {
            category.setIsActive(!category.getIsActive());
            categoryRepository.save(category);
            refreshCategories();
            Notification.show("Category " + (category.getIsActive() ? "activated" : "deactivated"));
        } catch (Exception e) {
            Notification.show("Error updating category: " + e.getMessage());
        }
    }

    private void openCategoryDialog(Category category) {
        Account selectedAccount = accountSelector.getValue();
        if (selectedAccount == null) {
            Notification.show("Please select an account first");
            return;
        }

        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(category == null ? "Add Category" : "Edit Category");
        dialog.setModal(true);
        dialog.setWidth("400px");

        FormLayout form = createCategoryForm(category, selectedAccount, dialog);
        dialog.add(form);
        dialog.open();
    }

    private FormLayout createCategoryForm(Category category, Account account, Dialog dialog) {
        FormLayout form = new FormLayout();

        ComboBox<String> typeField = new ComboBox<>("Type");
        typeField.setItems("INCOME", "EXPENSE");
        typeField.setValue(category != null ? category.getType() : "INCOME");
        typeField.setRequiredIndicatorVisible(true);

        TextField nameField = new TextField("Name");
        nameField.setValue(category != null ? category.getName() : "");
        nameField.setRequiredIndicatorVisible(true);

        NumberField vatRateField = new NumberField("VAT Rate (%)");
        vatRateField.setValue(category != null ? category.getVatRate().doubleValue() : 24.0);
        vatRateField.setRequiredIndicatorVisible(true);
        vatRateField.setMin(0);
        vatRateField.setMax(100);

        Button saveButton = new Button("Save", e -> {
            if (nameField.isEmpty() || typeField.isEmpty()) {
                Notification.show("Please fill all required fields");
                return;
            }

            try {
                Category cat = category != null ? category : new Category();
                cat.setAccount(account);
                cat.setType(typeField.getValue());
                cat.setName(nameField.getValue().trim());
                cat.setVatRate(BigDecimal.valueOf(vatRateField.getValue()));

                categoryRepository.save(cat);

                Notification.show("Category saved successfully!");
                dialog.close();
                refreshCategories();
            } catch (Exception ex) {
                Notification.show("Error saving category: " + ex.getMessage());
            }
        });
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancelButton = new Button("Cancel", e -> dialog.close());
        HorizontalLayout buttonLayout = new HorizontalLayout(saveButton, cancelButton);

        form.add(typeField, nameField, vatRateField, buttonLayout);
        return form;
    }
}
