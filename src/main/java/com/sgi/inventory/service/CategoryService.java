package com.sgi.inventory.service;

import com.sgi.inventory.dao.CategoryDao;
import com.sgi.inventory.exception.DuplicateEntryException;
import com.sgi.inventory.exception.NotFoundException;
import com.sgi.inventory.exception.ValidationException;
import com.sgi.inventory.model.Category;

import java.util.List;
import java.util.Optional;

/**
 * Business rules for categories. It validates the data before it reaches the
 * database and turns missing rows into {@link NotFoundException}.
 */
public class CategoryService {

    private static final int MAX_NAME_LENGTH = 50;
    private static final int MAX_DESCRIPTION_LENGTH = 150;

    private final CategoryDao categoryDao;

    /**
     * Creates the service.
     *
     * @param categoryDao DAO used to access the data
     */
    public CategoryService(CategoryDao categoryDao) {
        this.categoryDao = categoryDao;
    }

    /**
     * Validates and stores a new category.
     *
     * @param category the category to create
     * @return the generated identifier
     * @throws ValidationException     if a field is invalid
     * @throws DuplicateEntryException if the name already exists
     */
    public int create(Category category) {
        validate(category);
        checkNameIsAvailable(category.getName(), null);
        return categoryDao.insert(category);
    }

    /**
     * Returns every category.
     *
     * @return the list of categories, empty if there are none
     */
    public List<Category> findAll() {
        return categoryDao.findAll();
    }

    /**
     * Finds a category by identifier.
     *
     * @param categoryId the identifier
     * @return the category
     * @throws NotFoundException if it does not exist
     */
    public Category findById(int categoryId) {
        return categoryDao.findById(categoryId)
                .orElseThrow(() -> new NotFoundException("No se encontró la categoría con ID " + categoryId + "."));
    }

    /**
     * Validates and updates a category.
     *
     * @param category the category with its new values
     * @throws ValidationException     if a field is invalid
     * @throws DuplicateEntryException if the name belongs to another category
     * @throws NotFoundException       if the category does not exist
     */
    public void update(Category category) {
        validate(category);
        checkNameIsAvailable(category.getName(), category.getCategoryId());
        if (!categoryDao.update(category)) {
            throw new NotFoundException("No se encontró la categoría con ID " + category.getCategoryId() + ".");
        }
    }

    /**
     * Deletes a category.
     *
     * @param categoryId the identifier
     * @throws NotFoundException if it does not exist
     */
    public void delete(int categoryId) {
        if (!categoryDao.deleteById(categoryId)) {
            throw new NotFoundException("No se encontró la categoría con ID " + categoryId + ".");
        }
    }

    private void validate(Category category) {
        String name = category.getName();
        if (name == null || name.isBlank()) {
            throw new ValidationException("El nombre de la categoría es obligatorio.");
        }
        if (name.length() > MAX_NAME_LENGTH) {
            throw new ValidationException("El nombre no puede superar " + MAX_NAME_LENGTH + " caracteres.");
        }
        String description = category.getDescription();
        if (description != null && description.length() > MAX_DESCRIPTION_LENGTH) {
            throw new ValidationException(
                    "La descripción no puede superar " + MAX_DESCRIPTION_LENGTH + " caracteres.");
        }
    }

    /**
     * Rejects a name already used by another category. The unique key of the
     * database remains the final guarantee.
     */
    private void checkNameIsAvailable(String name, Integer ownCategoryId) {
        Optional<Category> existing = categoryDao.findByName(name);
        if (existing.isPresent() && (ownCategoryId == null || existing.get().getCategoryId() != ownCategoryId)) {
            throw new DuplicateEntryException("Ya existe una categoría con el nombre \"" + name + "\".");
        }
    }
}
