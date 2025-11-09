package com.ftt.ui.accounts;

import com.ftt.domain.Account;
import com.ftt.service.AccountService;
import com.ftt.ui.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import lombok.RequiredArgsConstructor;

import java.security.Principal;
import java.util.UUID;

@PageTitle("Accounts")
@Route(value = "accounts", layout = MainLayout.class)
@RequiredArgsConstructor
public class AccountsView extends com.vaadin.flow.component.orderedlayout.VerticalLayout {

    private final AccountService accountService;
    private final Principal principal;

    private final Grid<Account> grid = new Grid<>(Account.class, false);

    {
        add(new H2("Accounts"));

        grid.addColumn(Account::getBusinessName).setHeader("Business");
        grid.addColumn(Account::getCountry).setHeader("Country");
        grid.addColumn(Account::getCurrency).setHeader("Currency");
        grid.setWidthFull();

        var createBtn = new Button("New Account", e -> openCreateDialog());
        add(createBtn, grid);

        refresh();
    }

    private void refresh() {
        UUID userId = UUID.fromString(principal.getName());
        grid.setItems(accountService.listMine(userId));
    }

    private void openCreateDialog() {
        Dialog d = new Dialog();
        TextField name = new TextField("Business Name");
        name.setRequired(true);

        var form = new FormLayout(name);
        var save = new Button("Create", e -> {
            if (name.isEmpty()) { Notification.show("Name required"); return; }
            UUID userId = UUID.fromString(principal.getName());
            accountService.create(userId, name.getValue().trim());
            d.close();
            refresh();
            Notification.show("Account created");
        });

        d.add(form, save);
        d.open();
    }
}
