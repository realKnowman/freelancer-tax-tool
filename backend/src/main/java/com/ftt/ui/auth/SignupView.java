package com.ftt.ui.auth;

import com.ftt.domain.User;
import com.ftt.repo.UserRepository;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.data.validator.EmailValidator;
import com.vaadin.flow.data.validator.StringLengthValidator;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;

@Route("signup")
@PageTitle("Sign Up | Freelancer Tax Tool")
@AnonymousAllowed
@RequiredArgsConstructor
public class SignupView extends VerticalLayout {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private final Binder<User> binder = new Binder<>(User.class);
    private final EmailField email = new EmailField("Email");
    private final PasswordField password = new PasswordField("Password");
    private final PasswordField confirmPassword = new PasswordField("Confirm Password");
    private final TextField fullName = new TextField("Full Name");
    private final Button signupButton = new Button("Sign Up");
    private final Span errorMessage = new Span();

    @PostConstruct
    private void init() {
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        createForm();
        setupValidation();
        setupEventHandlers();

        H1 title = new H1("Create Your Account");

        FormLayout formLayout = new FormLayout(email, fullName, password, confirmPassword);
        formLayout.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));
        formLayout.setMaxWidth("400px");

        signupButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        signupButton.setWidthFull();

        RouterLink loginLink = new RouterLink("Already have an account? Log in", LoginView.class);

        errorMessage.getStyle().set("color", "red");
        errorMessage.setVisible(false);

        add(title, formLayout, errorMessage, signupButton, loginLink);
        setMaxWidth("500px");
    }

    private void createForm() {
        email.setRequiredIndicatorVisible(true);
        password.setRequiredIndicatorVisible(true);
        confirmPassword.setRequiredIndicatorVisible(true);
        fullName.setRequiredIndicatorVisible(true);

        email.setHelperText("We'll never share your email");
        password.setHelperText("Minimum 8 characters");
    }

    private void setupValidation() {
        binder.forField(email)
                .withValidator(new EmailValidator("Invalid email format"))
                .bind(User::getEmail, User::setEmail);

        binder.forField(fullName)
                .withValidator(new StringLengthValidator("Name must be at least 2 characters", 2, 100))
                .bind(User::getFullName, User::setFullName);

        binder.forField(password)
                .withValidator(new StringLengthValidator("Password must be at least 8 characters", 8, 100))
                .bind(user -> "", (user, value) -> user.setPasswordHash(passwordEncoder.encode(value)));

        confirmPassword.addValueChangeListener(e -> {
            if (!password.getValue().equals(confirmPassword.getValue())) {
                confirmPassword.setErrorMessage("Passwords don't match");
                confirmPassword.setInvalid(true);
            } else {
                confirmPassword.setInvalid(false);
            }
        });
    }

    private void setupEventHandlers() {
        signupButton.addClickListener(e -> handleSignup());
    }

    private void handleSignup() {
        if (!password.getValue().equals(confirmPassword.getValue())) {
            showError("Passwords don't match");
            return;
        }

        if (userRepository.findByEmail(email.getValue().trim().toLowerCase()).isPresent()) {
            showError("Email already in use");
            return;
        }

        User user = new User();
        try {
            binder.writeBean(user);
            user.setEmail(email.getValue().trim().toLowerCase());
            user.setRole("USER");

            userRepository.save(user);

            Notification.show("Account created successfully! Please log in.", 3000, Notification.Position.TOP_CENTER);
            getUI().ifPresent(ui -> ui.navigate(LoginView.class));

        } catch (ValidationException ex) {
            showError("Please check your input and try again");
        } catch (Exception ex) {
            showError("Failed to create account. Please try again.");
        }
    }

    private void showError(String message) {
        errorMessage.setText(message);
        errorMessage.setVisible(true);
    }
}
