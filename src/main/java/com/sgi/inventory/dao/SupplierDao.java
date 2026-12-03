package com.sgi.inventory.dao;

import com.sgi.inventory.model.Supplier;

import java.util.Optional;

/**
 * Data access operations for {@link Supplier}.
 */
public interface SupplierDao extends CrudDao<Supplier> {

    /**
     * Finds a supplier by its unique tax identification number.
     *
     * @param taxId the tax id (NIT)
     * @return the supplier, or an empty value if it does not exist
     */
    Optional<Supplier> findByTaxId(String taxId);
}
