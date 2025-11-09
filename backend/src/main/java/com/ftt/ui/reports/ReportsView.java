package com.ftt.ui.reports;

import com.ftt.ui.MainLayout;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

@PageTitle("Reports | Freelancer Tax Tool")
@Route(value = "reports", layout = MainLayout.class)
@PermitAll
public class ReportsView extends VerticalLayout {
    public ReportsView() {
        add(new H2("Reports"));
    }
}
