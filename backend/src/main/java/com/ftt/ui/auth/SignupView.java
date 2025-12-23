package com.ftt.ui.auth;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.theme.lumo.LumoUtility;

@Route("signup")
@AnonymousAllowed
public class SignupView extends VerticalLayout {

    public SignupView() {
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        addClassNames(LumoUtility.Background.CONTRAST_5);

        VerticalLayout card = new VerticalLayout();
        card.setWidth("380px");
        card.addClassNames(LumoUtility.Background.BASE, LumoUtility.Padding.XLARGE,
                LumoUtility.BorderRadius.LARGE, LumoUtility.BoxShadow.MEDIUM);

        H2 title = new H2("Get Started");
        title.addClassNames(LumoUtility.Margin.Top.NONE, LumoUtility.Margin.Bottom.SMALL);

        // 1. Social Login (Modern approach)
        Button googleBtn = new Button("Continue with Google", VaadinIcon.GOOGLE_PLUS.create());
        googleBtn.setWidthFull();
        googleBtn.addThemeVariants(ButtonVariant.LUMO_CONTRAST);
        // This will eventually point to /oauth2/authorization/google
        googleBtn.addClickListener(e -> getUI().ifPresent(ui -> ui.getPage().setLocation("/oauth2/authorization/google")));

        Div divider = new Div(new Span("or"));
        divider.addClassNames(LumoUtility.Display.FLEX, LumoUtility.AlignItems.CENTER, LumoUtility.Width.FULL, "divider-text");
        // Custom CSS for the divider line would go here

        // 2. Form Login
        EmailField email = new EmailField("Email");
        email.setWidthFull();
        PasswordField password = new PasswordField("Password");
        password.setWidthFull();

        Button signupBtn = new Button("Create Account");
        signupBtn.setWidthFull();
        signupBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button loginLink = new Button("Already have an account? Log in", e -> getUI().ifPresent(ui -> ui.navigate("login")));
        loginLink.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        loginLink.addClassNames(LumoUtility.FontSize.SMALL);

        card.add(title, googleBtn, divider, email, password, signupBtn, loginLink);
        add(card);
    }
}