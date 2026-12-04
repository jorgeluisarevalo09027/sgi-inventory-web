package com.sgi.inventory.web.form;

import com.sgi.inventory.exception.ValidationException;
import com.sgi.inventory.model.Category;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Values of the category form as the user typed them, so the view can show the
 * form again when a value is invalid. The business rules are checked by
 * {@link com.sgi.inventory.service.CategoryService}.
 */
public class CategoryForm {

    private String categoryId = "";
    private String name = "";
    private String description = "";

    /**
     * Creates an empty form, used to register a new category.
     */
    public CategoryForm() {
    }

    /**
     * Reads the form fields sent by POST.
     *
     * @param request the request with the form parameters
     * @return the form with the received values, trimmed
     */
    public static CategoryForm fromRequest(HttpServletRequest request) {
        CategoryForm form = new CategoryForm();
        form.categoryId = read(request, "id");
        form.name = read(request, "name");
        form.description = read(request, "description");
        return form;
    }

    /**
     * Fills the form with the values of an existing category, to edit it.
     *
     * @param category the stored category
     * @return the form with the category values
     */
    public static CategoryForm fromCategory(Category category) {
        CategoryForm form = new CategoryForm();
        form.categoryId = String.valueOf(category.getCategoryId());
        form.name = category.getName();
        form.description = category.getDescription() == null ? "" : category.getDescription();
        return form;
    }

    /**
     * Converts the text values to a category.
     *
     * @return the category; its identifier is set when the form edits an existing one
     * @throws ValidationException if the identifier is not a number
     */
    public Category toCategory() {
        Category category = new Category(name, description.isEmpty() ? null : description);
        if (!isNew()) {
            try {
                category.setCategoryId(Integer.parseInt(categoryId));
            } catch (NumberFormatException e) {
                throw new ValidationException("El identificador de la categoría no es válido.");
            }
        }
        return category;
    }

    /**
     * Tells whether the form creates a new category or edits an existing one.
     *
     * @return {@code true} when there is no category identifier
     */
    public boolean isNew() {
        return categoryId.isEmpty();
    }

    private static String read(HttpServletRequest request, String parameter) {
        String value = request.getParameter(parameter);
        return value == null ? "" : value.trim();
    }

    /**
     * Returns the category identifier as text.
     *
     * @return the identifier, empty for a new category
     */
    public String getCategoryId() {
        return categoryId;
    }

    /**
     * Returns the name as typed.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the description as typed.
     *
     * @return the description, possibly empty
     */
    public String getDescription() {
        return description;
    }
}
