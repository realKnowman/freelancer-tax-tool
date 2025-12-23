package com.ftt.ui.dashboard;

import com.ftt.domain.Account;
import com.ftt.service.AccountService;
import com.ftt.tax.TaxEstimate;
import com.ftt.tax.TaxService;
import com.ftt.ui.MainLayout;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.PermitAll;
import org.springframework.security.core.userdetails.UserDetails;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@PageTitle("Dashboard | 2025 Tax Tool")
@Route(value = "", layout = MainLayout.class)
@PermitAll
public class DashboardView extends VerticalLayout {

    private final TaxService taxService;
    private final AccountService accountService;
    private final AuthenticationContext authContext;

    private final ComboBox<Account> accountSelector = new ComboBox<>("Active Business");
    private final VerticalLayout contentArea = new VerticalLayout();

    public DashboardView(TaxService taxService, AccountService accountService, AuthenticationContext authContext) {
        this.taxService = taxService;
        this.accountService = accountService;
        this.authContext = authContext;

        addClassNames(LumoUtility.Padding.LARGE, LumoUtility.Background.CONTRAST_5);
        setSizeFull();

        setupHeader();
        add(contentArea);
        contentArea.setPadding(false);
        loadUserAccounts();
    }

    private void setupHeader() {
        HorizontalLayout header = new HorizontalLayout();
        header.setWidthFull();
        header.setAlignItems(FlexComponent.Alignment.BASELINE);

        H2 title = new H2("Overview");
        title.addClassNames(LumoUtility.Margin.Right.AUTO, LumoUtility.TextColor.PRIMARY);

        accountSelector.setItemLabelGenerator(Account::getBusinessName);
        accountSelector.addValueChangeListener(e -> refreshDashboard());

        header.add(title, accountSelector);
        add(header);
    }

    private void refreshDashboard() {
        contentArea.removeAll();
        Account selected = accountSelector.getValue();
        if (selected == null) return;

        LocalDate now = LocalDate.now();
        TaxEstimate monthly = taxService.estimate(selected.getId(), now.withDayOfMonth(1), now);
        BigDecimal yearlyTurnover = taxService.getYearlyTurnover(selected.getId(), now.getYear());

        // 1. VAT Threshold Progress
        contentArea.add(createThresholdCard(yearlyTurnover));

        // 2. Statistics Row
        HorizontalLayout row = new HorizontalLayout();
        row.setWidthFull();
        row.add(
                createStatCard("Monthly Income", "€" + monthly.incomeNet(), "primary"),
                createStatCard("VAT to Pay (Field 308)", "€" + monthly.vatDue(), "error"),
                createStatCard("Estimated Tax", "€" + monthly.estIncomeTax(), "warning")
        );
        contentArea.add(row);
    }

    private VerticalLayout createThresholdCard(BigDecimal turnover) {
        VerticalLayout card = new VerticalLayout();
        card.addClassNames(LumoUtility.Background.BASE, LumoUtility.BorderRadius.LARGE, LumoUtility.Padding.MEDIUM, LumoUtility.BoxShadow.SMALL);

        double threshold = 20000.0;
        double percentage = Math.min(turnover.doubleValue() / threshold, 1.0);

        Span label = new Span("2025 VAT Registration Progress (€20,000 Threshold)");
        label.addClassNames(LumoUtility.FontWeight.BOLD, LumoUtility.FontSize.SMALL);

        ProgressBar pb = new ProgressBar();
        pb.setValue(percentage);

        Span status = new Span(String.format("Current: €%.2f (%.1f%%)", turnover.doubleValue(), percentage * 100));
        status.addClassNames(LumoUtility.FontSize.XSMALL, LumoUtility.TextColor.SECONDARY);

        card.add(label, pb, status);
        return card;
    }

    private VerticalLayout createStatCard(String title, String value, String colorType) {
        VerticalLayout card = new VerticalLayout();
        card.addClassNames(LumoUtility.Background.BASE, LumoUtility.BorderRadius.MEDIUM, LumoUtility.Padding.MEDIUM, LumoUtility.BoxShadow.XSMALL);
        card.setSpacing(false);

        Span t = new Span(title);
        t.addClassNames(LumoUtility.FontSize.XSMALL, LumoUtility.TextColor.SECONDARY, LumoUtility.TextTransform.UPPERCASE);

        Span v = new Span(value);
        v.addClassNames(LumoUtility.FontSize.XLARGE, LumoUtility.FontWeight.BOLD);

        if (colorType.equals("error")) v.addClassName(LumoUtility.TextColor.ERROR);
        if (colorType.equals("primary")) v.addClassName(LumoUtility.TextColor.PRIMARY);

        card.add(t, v);
        return card;
    }

    private void loadUserAccounts() {
        authContext.getAuthenticatedUser(UserDetails.class).ifPresent(user -> {
            List<Account> accounts = accountService.listMine(UUID.fromString(user.getUsername()));
            accountSelector.setItems(accounts);
            if (!accounts.isEmpty()) accountSelector.setValue(accounts.get(0));
        });
    }
}