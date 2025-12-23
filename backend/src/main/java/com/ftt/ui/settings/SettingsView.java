package com.ftt.ui.settings;

import com.ftt.ui.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Section;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.PermitAll;

@PageTitle("Settings | FTT 2025")
@Route(value = "settings", layout = MainLayout.class)
@PermitAll
public class SettingsView extends VerticalLayout {

    public SettingsView() {
        addClassNames(LumoUtility.Padding.LARGE, LumoUtility.MaxWidth.SCREEN_SMALL, LumoUtility.Margin.Horizontal.AUTO);

        add(new H2("Account Settings"));

        Section profileSection = new Section();
        profileSection.addClassNames(LumoUtility.Display.FLEX, LumoUtility.FlexDirection.COLUMN, LumoUtility.Gap.MEDIUM);

        TextField name = new TextField("Full Name");
        EmailField email = new EmailField("Email Address");
        Button save = new Button("Save Changes");
        save.addThemeName("primary");

        profileSection.add(name, email, save);
        add(profileSection);
    }
}