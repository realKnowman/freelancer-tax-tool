package com.ftt.ui;

import com.ftt.service.AccountService;
import com.ftt.ui.dashboard.DashboardView;
import com.ftt.ui.onboarding.OnboardingView;
import com.ftt.ui.reports.ReportsView;
import com.ftt.ui.transactions.TransactionsView;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Header;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.spring.security.AuthenticationContext;
import com.vaadin.flow.theme.lumo.LumoUtility;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.UUID;

public class MainLayout extends AppLayout {

    private final AuthenticationContext authContext;
    private final AccountService accountService; // WAS MISSING
    private H1 viewTitle;

    public MainLayout(AuthenticationContext authContext, AccountService accountService) {
        this.authContext = authContext;
        this.accountService = accountService;

        setPrimarySection(Section.DRAWER);
        addDrawerContent();
        addNavbarContent();
    }

    @Override
    protected void onAttach(com.vaadin.flow.component.AttachEvent attachEvent) {
        super.onAttach(attachEvent);

        authContext.getAuthenticatedUser(UserDetails.class).ifPresent(user -> {
            // Check if the user has any businesses set up
            var accounts = accountService.listMine(UUID.fromString(user.getUsername()));

            // If no accounts exist and we aren't already on the onboarding page, redirect
            String path = attachEvent.getUI().getInternals().getActiveViewLocation().getPath();
            if (accounts.isEmpty() && !path.equals("onboarding")) {
                attachEvent.getUI().navigate(OnboardingView.class);
            }
        });
    }

    private void addNavbarContent() {
        var toggle = new DrawerToggle();
        viewTitle = new H1();
        viewTitle.addClassNames(LumoUtility.FontSize.LARGE, LumoUtility.Margin.NONE, LumoUtility.Margin.Right.AUTO);

        var header = new Header(toggle, viewTitle);
        header.addClassNames(LumoUtility.Display.FLEX, LumoUtility.AlignItems.CENTER, LumoUtility.Width.FULL);

        addToNavbar(true, header);
    }

    private void addDrawerContent() {
        Span appName = new Span("FTT 2025");
        appName.addClassNames(LumoUtility.FontWeight.BOLD, LumoUtility.Padding.MEDIUM);
        addToDrawer(appName, new Scroller(createNavigation()));
    }

    private SideNav createNavigation() {
        SideNav nav = new SideNav();
        nav.addItem(new SideNavItem("Dashboard", DashboardView.class, VaadinIcon.DASHBOARD.create()));
        nav.addItem(new SideNavItem("Transactions", TransactionsView.class, VaadinIcon.EXCHANGE.create()));
        nav.addItem(new SideNavItem("Reports", ReportsView.class, VaadinIcon.CHART.create()));
        return nav;
    }

    @Override
    protected void afterNavigation() {
        super.afterNavigation();
        viewTitle.setText(getCurrentPageTitle());
    }

    private String getCurrentPageTitle() {
        PageTitle title = getContent().getClass().getAnnotation(PageTitle.class);
        return title == null ? "" : title.value();
    }
}