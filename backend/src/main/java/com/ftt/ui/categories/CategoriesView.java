package com.ftt.ui.categories;

import com.ftt.domain.Category;
import com.ftt.repo.CategoryRepository;
import com.ftt.ui.MainLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.PermitAll;

@PageTitle("Categories | FTT 2025")
@Route(value = "categories", layout = MainLayout.class)
@PermitAll
public class CategoriesView extends VerticalLayout {

    private final CategoryRepository categoryRepo;

    public CategoriesView(CategoryRepository categoryRepo) {
        this.categoryRepo = categoryRepo;
        addClassNames(LumoUtility.Padding.LARGE);

        add(new H2("Expense & Income Categories"));

        Grid<Category> grid = new Grid<>(Category.class, false);
        grid.addColumn(Category::getName).setHeader("Category Name");
        grid.addColumn(Category::getType).setHeader("Type");
        grid.addColumn(new ComponentRenderer<>(cat -> {
            Span s = new Span(cat.getVatRate() + "%");
            s.getElement().getThemeList().add("badge contrast");
            return s;
        })).setHeader("VAT Rate");

        // Note: In production, filter by accountId
        grid.setItems(categoryRepo.findAll());
        add(grid);
    }
}