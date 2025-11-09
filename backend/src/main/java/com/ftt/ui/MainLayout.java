package com.ftt.ui;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.HighlightConditions;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.auth.AccessAnnotationChecker;
import jakarta.annotation.security.PermitAll;

@PermitAll
public class MainLayout extends AppLayout {

    private final AccessAnnotationChecker accessChecker;

    public MainLayout(AccessAnnotationChecker accessChecker) {
        this.accessChecker = accessChecker;

        createHeader();
        createDrawer();
    }

    private void createHeader() {
        H1 logo = new H1("Freelancer Tax Tool");
        logo.getStyle()
                .set("font-size", "1.5em")
                .set("margin", "0");

        Button logout = new Button("Logout", e ->
                getUI().ifPresent(ui -> ui.getPage().setLocation("/logout"))
        );

        HorizontalLayout header = new HorizontalLayout(new DrawerToggle(), logo, new Span(), logout);
        header.setWidthFull();
        header.expand(new Span());
        header.setPadding(true);
        addToNavbar(header);
    }

    private void createDrawer() {
        RouterLink dashboard = new RouterLink("Dashboard", com.ftt.ui.dashboard.DashboardView.class);
        dashboard.setHighlightCondition(HighlightConditions.sameLocation());

        RouterLink transactions = new RouterLink("Transactions", com.ftt.ui.transactions.TransactionsView.class);
        RouterLink categories = new RouterLink("Categories", com.ftt.ui.categories.CategoriesView.class);
        RouterLink accounts = new RouterLink("Accounts", com.ftt.ui.accounts.AccountsView.class);
        RouterLink reports = new RouterLink("Reports", com.ftt.ui.reports.ReportsView.class);
        RouterLink settings = new RouterLink("Settings", com.ftt.ui.settings.SettingsView.class);

        VerticalLayout menu = new VerticalLayout(dashboard, transactions, categories, accounts, reports, settings);
        addToDrawer(menu);
    }
}
