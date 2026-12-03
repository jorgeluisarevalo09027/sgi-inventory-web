package com.sgi.inventory.dao;

import com.sgi.inventory.model.Product;

import java.util.List;
import java.util.Optional;

/**
 * Data access operations for {@link Product}. Queries return the products with
 * the names of their category and supplier already filled.
 */
public interface ProductDao extends CrudDao<Product> {

    /**
     * Finds a product by its unique SKU.
     *
     * @param sku the SKU code
     * @return the product, or an empty value if it does not exist
     */
    Optional<Product> findBySku(String sku);

    /**
     * Returns the products of a category.
     *
     * @param categoryId the category identifier
     * @return the products, empty if there are none
     */
    List<Product> findByCategoryId(int categoryId);

    /**
     * Returns the products whose current stock is at or below the minimum,
     * starting with the largest shortage.
     *
     * @return the products with low stock, empty if there are none
     */
    List<Product> findLowStock();
}
