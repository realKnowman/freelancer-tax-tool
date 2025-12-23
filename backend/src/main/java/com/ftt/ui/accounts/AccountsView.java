package com.ftt.ui.accounts;

import com.ftt.domain.Account;
import com.ftt.service.AccountService;
import com.ftt.ui.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.PermitAll;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.UUID;

@PageTitle("Accounts | FTT 2025")
@Route(value = "accounts", layout = MainLayout.class)
@PermitAll
public class AccountsView extends VerticalLayout {

    private final AccountService accountService;
    private final AuthenticationContext authContext;
    private final Grid<Account> grid = new Grid<>(Account.class, false);

    public AccountsView(AccountService accountService, AuthenticationContext authContext) {
        this.accountService = accountService;
        this.authContext = authContext;

        addClassNames(LumoUtility.Padding.LARGE);

        setupHeader();
        setupGrid();
        refreshGrid();
    }

    private void setupHeader() {
        HorizontalLayout header = new HorizontalLayout();
        header.setWidthFull();
        H2 title = new H2("My Business Accounts");
        title.addClassName(LumoUtility.Margin.Right.AUTO);

        Button addBtn = new Button("Add Business", VaadinIcon.PLUS.create());
        addBtn.addThemeName("primary");

        header.add(title, addBtn);
        add(header);
    }

    private void setupGrid() {
        grid.addColumn(Account::getBusinessName).setHeader("Company Name").setAutoWidth(true);
        grid.addColumn(Account::getYTunnus).setHeader("Y-Tunnus").setAutoWidth(true);
        grid.addColumn(Account::getCurrency).setHeader("Currency");
        grid.addClassNames(LumoUtility.Border.ALL, LumoUtility.BorderColor.CONTRAST_10);
        add(grid);
    }

    private void refreshGrid() {
        authContext.getAuthenticatedUser(UserDetails.class).ifPresent(user -> {
            grid.setItems(accountService.listMine(UUID.fromString(user.getUsername())));
        });
    }
}