package com.ftt.ui.onboarding;

import com.ftt.domain.Account;
import com.ftt.domain.User;
import com.ftt.repo.UserRepository;
import com.ftt.service.AccountService;
import com.ftt.ui.dashboard.DashboardView;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.PermitAll;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.UUID;

@PageTitle("Setup Business | FTT 2025")
@Route("onboarding")
@PermitAll
public class OnboardingView extends VerticalLayout {

    public OnboardingView(AccountService accountService, AuthenticationContext authContext, UserRepository userRepository) {
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        addClassNames(LumoUtility.Background.CONTRAST_5);

        VerticalLayout card = new VerticalLayout();
        card.setWidth("450px");
        card.addClassNames(LumoUtility.Background.BASE, LumoUtility.Padding.XLARGE,
                LumoUtility.BorderRadius.LARGE, LumoUtility.BoxShadow.MEDIUM);

        H2 title = new H2("Welcome to FTT 2025");
        Paragraph subtitle = new Paragraph("Let's set up your first business account to track your taxes.");
        subtitle.addClassNames(LumoUtility.TextColor.SECONDARY, LumoUtility.FontSize.SMALL);

        TextField businessName = new TextField("Business Name (e.g., Matti Meikäläinen TMI)");
        businessName.setWidthFull();
        businessName.setRequired(true);

        TextField yTunnus = new TextField("Y-tunnus (Finnish Business ID)");
        yTunnus.setPlaceholder("1234567-8");
        yTunnus.setWidthFull();

        Button startBtn = new Button("Launch Dashboard", e -> {
            if (businessName.isEmpty()) {
                Notification.show("Business name is required");
                return;
            }

            authContext.getAuthenticatedUser(UserDetails.class).ifPresent(userDetails -> {
                UUID userId = UUID.fromString(userDetails.getUsername());
                User user = userRepository.findById(userId).orElseThrow();

                accountService.createAccount(user, businessName.getValue(), yTunnus.getValue());

                getUI().ifPresent(ui -> ui.navigate(DashboardView.class));
            });
        });
        startBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        startBtn.setWidthFull();

        card.add(title, subtitle, businessName, yTunnus, startBtn);
        add(card);
    }
}