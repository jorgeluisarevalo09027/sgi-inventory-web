package com.sgi.inventory.dao;

import com.sgi.inventory.model.Category;

import java.util.Optional;

/**
 * Data access operations for {@link Category}.
 */
public interface CategoryDao extends CrudDao<Category> {

    /**
     * Finds a category by its unique name.
     *
     * @param name the category name
     * @return the category, or an empty value if it does not exist
     */
    Optional<Category> findByName(String name);
}
