package com.sgi.inventory.service;

import com.sgi.inventory.dao.SupplierDao;
import com.sgi.inventory.exception.DuplicateEntryException;
import com.sgi.inventory.exception.NotFoundException;
import com.sgi.inventory.exception.ValidationException;
import com.sgi.inventory.model.Supplier;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Business rules for suppliers. It validates the data before it reaches the
 * database and turns missing rows into {@link NotFoundException}.
 */
public class SupplierService {

    private static final int MAX_COMPANY_NAME_LENGTH = 80;
    private static final int MAX_TAX_ID_LENGTH = 20;
    private static final int MAX_PHONE_LENGTH = 20;
    private static final int MAX_EMAIL_LENGTH = 80;
    private static final int MAX_ADDRESS_LENGTH = 120;

    /** Simple e-mail format: text, "@", domain with at least one dot. */
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private final SupplierDao supplierDao;

    /**
     * Creates the service.
     *
     * @param supplierDao DAO used to access the data
     */
    public SupplierService(SupplierDao supplierDao) {
        this.supplierDao = supplierDao;
    }

    /**
     * Validates and stores a new supplier.
     *
     * @param supplier the supplier to create
     * @return the generated identifier
     * @throws ValidationException     if a field is invalid
     * @throws DuplicateEntryException if the tax id already exists
     */
    public int create(Supplier supplier) {
        validate(supplier);
        checkTaxIdIsAvailable(supplier.getTaxId(), null);
        return supplierDao.insert(supplier);
    }

    /**
     * Returns every supplier.
     *
     * @return the list of suppliers, empty if there are none
     */
    public List<Supplier> findAll() {
        return supplierDao.findAll();
    }

    /**
     * Finds a supplier by identifier.
     *
     * @param supplierId the identifier
     * @return the supplier
     * @throws NotFoundException if it does not exist
     */
    public Supplier findById(int supplierId) {
        return supplierDao.findById(supplierId)
                .orElseThrow(() -> new NotFoundException("No se encontró el proveedor con ID " + supplierId + "."));
    }

    /**
     * Validates and updates a supplier.
     *
     * @param supplier the supplier with its new values
     * @throws ValidationException     if a field is invalid
     * @throws DuplicateEntryException if the tax id belongs to another supplier
     * @throws NotFoundException       if the supplier does not exist
     */
    public void update(Supplier supplier) {
        validate(supplier);
        checkTaxIdIsAvailable(supplier.getTaxId(), supplier.getSupplierId());
        if (!supplierDao.update(supplier)) {
            throw new NotFoundException("No se encontró el proveedor con ID " + supplier.getSupplierId() + ".");
        }
    }

    /**
     * Deletes a supplier.
     *
     * @param supplierId the identifier
     * @throws NotFoundException if it does not exist
     */
    public void delete(int supplierId) {
        if (!supplierDao.deleteById(supplierId)) {
            throw new NotFoundException("No se encontró el proveedor con ID " + supplierId + ".");
        }
    }

    private void validate(Supplier supplier) {
        requireText(supplier.getCompanyName(), "El nombre de la empresa", MAX_COMPANY_NAME_LENGTH);
        requireText(supplier.getTaxId(), "El NIT", MAX_TAX_ID_LENGTH);
        limitLength(supplier.getPhone(), "El teléfono", MAX_PHONE_LENGTH);
        limitLength(supplier.getEmail(), "El correo", MAX_EMAIL_LENGTH);
        limitLength(supplier.getAddress(), "La dirección", MAX_ADDRESS_LENGTH);
        String email = supplier.getEmail();
        if (email != null && !EMAIL_PATTERN.matcher(email).matches()) {
            throw new ValidationException("El correo no tiene un formato válido (ejemplo: ventas@empresa.com).");
        }
    }

    private void requireText(String value, String label, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(label + " es obligatorio.");
        }
        limitLength(value, label, maxLength);
    }

    private void limitLength(String value, String label, int maxLength) {
        if (value != null && value.length() > maxLength) {
            throw new ValidationException(label + " no puede superar " + maxLength + " caracteres.");
        }
    }

    /**
     * Rejects a tax id already used by another supplier. The unique key of the
     * database remains the final guarantee.
     */
    private void checkTaxIdIsAvailable(String taxId, Integer ownSupplierId) {
        Optional<Supplier> existing = supplierDao.findByTaxId(taxId);
        if (existing.isPresent() && (ownSupplierId == null || existing.get().getSupplierId() != ownSupplierId)) {
            throw new DuplicateEntryException("Ya existe un proveedor con el NIT \"" + taxId + "\".");
        }
    }
}
