package com.ftt.ui.settings;

import com.ftt.domain.User;
import com.ftt.repo.UserRepository;
import com.ftt.ui.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.security.PermitAll;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.UUID;

@PageTitle("Settings")
@Route(value = "settings", layout = MainLayout.class)
@PermitAll
@RequiredArgsConstructor
public class SettingsView extends VerticalLayout {

    private final UserRepository userRepository;
    private final AuthenticationContext authContext;

    private User currentUser;
    private final EmailField emailField = new EmailField("Email");
    private final TextField fullNameField = new TextField("Full Name");

    @PostConstruct
    private void init() {
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        loadCurrentUser();
        createProfileSection();
        createPreferencesSection();
    }

    private void loadCurrentUser() {
        authContext.getAuthenticatedUser(UserDetails.class).ifPresent(user -> {
            try {
                UUID userId = UUID.fromString(user.getUsername());
                currentUser = userRepository.findById(userId).orElse(null);

                if (currentUser != null) {
                    populateForm();
                }
            } catch (Exception e) {
                Notification.show("Error loading user data: " + e.getMessage());
            }
        });
    }

    private void populateForm() {
        if (currentUser != null) {
            emailField.setValue(currentUser.getEmail() != null ? currentUser.getEmail() : "");
            fullNameField.setValue(currentUser.getFullName() != null ? currentUser.getFullName() : "");
        }
    }

    private void createProfileSection() {
        H2 title = new H2("Settings");
        H3 profileTitle = new H3("Profile Information");

        emailField.setReadOnly(true); // Email shouldn't be editable in MVP
        emailField.setHelperText("Email cannot be changed");

        fullNameField.setRequiredIndicatorVisible(true);

        Button saveButton = new Button("Save Profile", e -> saveProfile());
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        FormLayout profileForm = new FormLayout(emailField, fullNameField);
        profileForm.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));
        profileForm.setMaxWidth("400px");

        add(title, profileTitle, profileForm, saveButton);
    }

    private void createPreferencesSection() {
        H3 preferencesTitle = new H3("Preferences");

        // For MVP, just show placeholder for future settings
        VerticalLayout placeholder = new VerticalLayout();
        placeholder.add(new Span("Currency: EUR (default)"));
        placeholder.add(new Span("Country: Finland (default)"));
        placeholder.add(new Span("Default VAT Rate: 24%"));
        placeholder.setPadding(false);
        placeholder.getStyle()
                .set("border", "1px dashed #ccc")
                .set("border-radius", "8px")
                .set("padding", "16px")
                .set("background", "#f9f9f9");

        Span note = new Span("Additional preferences will be available in future updates");
        note.getStyle().set("font-style", "italic").set("color", "#666");

        add(preferencesTitle, placeholder, note);
    }

    private void saveProfile() {
        if (currentUser == null) {
            Notification.show("User data not loaded");
            return;
        }

        if (fullNameField.isEmpty()) {
            Notification.show("Full name is required");
            return;
        }

        try {
            currentUser.setFullName(fullNameField.getValue().trim());
            userRepository.save(currentUser);
            Notification.show("Profile updated successfully!", 3000, Notification.Position.TOP_CENTER);
        } catch (Exception e) {
            Notification.show("Error saving profile: " + e.getMessage());
        }
    }
}
