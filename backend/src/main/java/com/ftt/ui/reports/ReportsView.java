package com.ftt.ui.reports;

import com.ftt.domain.Account;
import com.ftt.service.AccountService;
import com.ftt.ui.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.PermitAll;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDate;
import java.util.UUID;

@PageTitle("Reports | 2025 Tax Tool")
@Route(value = "reports", layout = MainLayout.class)
@PermitAll
public class ReportsView extends VerticalLayout {

    private final AccountService accountService;
    private final AuthenticationContext authContext;

    private final ComboBox<Account> accountSelector = new ComboBox<>("Business Account");
    private final DatePicker fromDate = new DatePicker("Start Date", LocalDate.now().withDayOfYear(1));
    private final DatePicker toDate = new DatePicker("End Date", LocalDate.now());

    private final Anchor downloadPdf = new Anchor();
    private final Anchor downloadCsv = new Anchor();

    public ReportsView(AccountService accountService, AuthenticationContext authContext) {
        this.accountService = accountService;
        this.authContext = authContext;

        addClassNames(LumoUtility.Padding.LARGE, LumoUtility.MaxWidth.SCREEN_MEDIUM, LumoUtility.Margin.Horizontal.AUTO);

        setupUI();
        loadAccounts();
    }

    private void setupUI() {
        H2 title = new H2("Financial Reports");
        title.addClassNames(LumoUtility.TextColor.PRIMARY, LumoUtility.Margin.Bottom.MEDIUM);

        Paragraph desc = new Paragraph("Generate and download your 2025 Finnish tax reports formatted for OmaVero (MyTax).");
        desc.addClassNames(LumoUtility.TextColor.SECONDARY, LumoUtility.FontSize.SMALL);

        // Filter Section
        HorizontalLayout filters = new HorizontalLayout(accountSelector, fromDate, toDate);
        filters.setAlignItems(Alignment.BASELINE);
        filters.setSpacing(true);

        // Download Section
        HorizontalLayout actions = new HorizontalLayout();
        actions.setPadding(true);
        actions.addClassNames(LumoUtility.Margin.Top.LARGE, LumoUtility.Background.CONTRAST_5, LumoUtility.BorderRadius.MEDIUM);

        // PDF Button
        Button pdfBtn = new Button("Download PDF Summary", VaadinIcon.FILE_TEXT.create());
        pdfBtn.addThemeName("primary");
        downloadPdf.add(pdfBtn);
        downloadPdf.getElement().setAttribute("download", true);

        // CSV Button
        Button csvBtn = new Button("Export CSV (Data)", VaadinIcon.TABLE.create());
        downloadCsv.add(csvBtn);
        downloadCsv.getElement().setAttribute("download", true);

        actions.add(downloadPdf, downloadCsv);

        // Refresh links whenever filters change
        accountSelector.addValueChangeListener(e -> updateDownloadLinks());
        fromDate.addValueChangeListener(e -> updateDownloadLinks());
        toDate.addValueChangeListener(e -> updateDownloadLinks());

        add(title, desc, filters, actions);
    }

    private void updateDownloadLinks() {
        if (accountSelector.getValue() == null) return;

        UUID id = accountSelector.getValue().getId();
        String from = fromDate.getValue().toString();
        String to = toDate.getValue().toString();

        // Points to your ReportController endpoints
        downloadPdf.setHref(String.format("/reports/transactions.pdf?accountId=%s&from=%s&to=%s", id, from, to));
        downloadCsv.setHref(String.format("/reports/transactions.csv?accountId=%s&from=%s&to=%s", id, from, to));
    }

    private void loadAccounts() {
        authContext.getAuthenticatedUser(UserDetails.class).ifPresent(user -> {
            var accounts = accountService.listMine(UUID.fromString(user.getUsername()));
            accountSelector.setItems(accounts);
            accountSelector.setItemLabelGenerator(Account::getBusinessName);
            if (!accounts.isEmpty()) {
                accountSelector.setValue(accounts.get(0));
                updateDownloadLinks();
            }
        });
    }
}