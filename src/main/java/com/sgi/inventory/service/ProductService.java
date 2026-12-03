package com.sgi.inventory.service;

import com.sgi.inventory.dao.CategoryDao;
import com.sgi.inventory.dao.ProductDao;
import com.sgi.inventory.dao.SupplierDao;
import com.sgi.inventory.exception.DuplicateEntryException;
import com.sgi.inventory.exception.NotFoundException;
import com.sgi.inventory.exception.ReferenceViolationException;
import com.sgi.inventory.exception.ValidationException;
import com.sgi.inventory.model.Product;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Business rules for products. It validates the data, checks that the category
 * and the supplier exist, and turns missing rows into {@link NotFoundException}.
 */
public class ProductService {

    private static final int MAX_SKU_LENGTH = 20;
    private static final int MAX_NAME_LENGTH = 80;
    private static final int MAX_DESCRIPTION_LENGTH = 200;
    /** Largest value accepted by the column {@code precio_unitario DECIMAL(10,2)}. */
    private static final BigDecimal MAX_UNIT_PRICE = new BigDecimal("99999999.99");
    private static final int MAX_PRICE_DECIMALS = 2;

    private final ProductDao productDao;
    private final CategoryDao categoryDao;
    private final SupplierDao supplierDao;

    /**
     * Creates the service.
     *
     * @param productDao  DAO of products
     * @param categoryDao DAO of categories, used to validate the reference
     * @param supplierDao DAO of suppliers, used to validate the reference
     */
    public ProductService(ProductDao productDao, CategoryDao categoryDao, SupplierDao supplierDao) {
        this.productDao = productDao;
        this.categoryDao = categoryDao;
        this.supplierDao = supplierDao;
    }

    /**
     * Validates and stores a new product.
     *
     * @param product the product to create
     * @return the generated identifier
     * @throws ValidationException          if a field is invalid
     * @throws DuplicateEntryException      if the SKU already exists
     * @throws ReferenceViolationException  if the category or the supplier does not exist
     */
    public int create(Product product) {
        validate(product);
        checkReferencesExist(product);
        checkSkuIsAvailable(product.getSku(), null);
        return productDao.insert(product);
    }

    /**
     * Returns every product.
     *
     * @return the list of products, empty if there are none
     */
    public List<Product> findAll() {
        return productDao.findAll();
    }

    /**
     * Finds a product by identifier.
     *
     * @param productId the identifier
     * @return the product
     * @throws NotFoundException if it does not exist
     */
    public Product findById(int productId) {
        return productDao.findById(productId)
                .orElseThrow(() -> new NotFoundException("No se encontró el producto con ID " + productId + "."));
    }

    /**
     * Finds a product by SKU.
     *
     * @param sku the SKU code
     * @return the product
     * @throws NotFoundException if it does not exist
     */
    public Product findBySku(String sku) {
        return productDao.findBySku(sku)
                .orElseThrow(() -> new NotFoundException("No se encontró el producto con SKU \"" + sku + "\"."));
    }

    /**
     * Returns the products of a category.
     *
     * @param categoryId the category identifier
     * @return the products of the category, empty if there are none
     * @throws NotFoundException if the category does not exist
     */
    public List<Product> findByCategory(int categoryId) {
        if (categoryDao.findById(categoryId).isEmpty()) {
            throw new NotFoundException("No se encontró la categoría con ID " + categoryId + ".");
        }
        return productDao.findByCategoryId(categoryId);
    }

    /**
     * Returns the products whose stock is at or below the minimum.
     *
     * @return the products with low stock, empty if there are none
     */
    public List<Product> findLowStock() {
        return productDao.findLowStock();
    }

    /**
     * Validates and updates a product.
     *
     * @param product the product with its new values
     * @throws ValidationException          if a field is invalid
     * @throws DuplicateEntryException      if the SKU belongs to another product
     * @throws ReferenceViolationException  if the category or the supplier does not exist
     * @throws NotFoundException            if the product does not exist
     */
    public void update(Product product) {
        validate(product);
        checkReferencesExist(product);
        checkSkuIsAvailable(product.getSku(), product.getProductId());
        if (!productDao.update(product)) {
            throw new NotFoundException("No se encontró el producto con ID " + product.getProductId() + ".");
        }
    }

    /**
     * Deletes a product.
     *
     * @param productId the identifier
     * @throws NotFoundException            if it does not exist
     * @throws ReferenceViolationException  if movements or orders still use the product
     */
    public void delete(int productId) {
        if (!productDao.deleteById(productId)) {
            throw new NotFoundException("No se encontró el producto con ID " + productId + ".");
        }
    }

    private void validate(Product product) {
        requireText(product.getSku(), "El SKU", MAX_SKU_LENGTH);
        requireText(product.getName(), "El nombre", MAX_NAME_LENGTH);
        String description = product.getDescription();
        if (description != null && description.length() > MAX_DESCRIPTION_LENGTH) {
            throw new ValidationException(
                    "La descripción no puede superar " + MAX_DESCRIPTION_LENGTH + " caracteres.");
        }
        validatePrice(product.getUnitPrice());
        if (product.getCurrentStock() < 0) {
            throw new ValidationException("El stock actual no puede ser negativo.");
        }
        if (product.getMinimumStock() < 0) {
            throw new ValidationException("El stock mínimo no puede ser negativo.");
        }
    }

    private void validatePrice(BigDecimal unitPrice) {
        if (unitPrice == null) {
            throw new ValidationException("El precio unitario es obligatorio.");
        }
        if (unitPrice.signum() < 0) {
            throw new ValidationException("El precio unitario no puede ser negativo.");
        }
        if (unitPrice.scale() > MAX_PRICE_DECIMALS && unitPrice.stripTrailingZeros().scale() > MAX_PRICE_DECIMALS) {
            throw new ValidationException(
                    "El precio unitario admite como máximo " + MAX_PRICE_DECIMALS + " decimales.");
        }
        if (unitPrice.compareTo(MAX_UNIT_PRICE) > 0) {
            throw new ValidationException(
                    "El precio unitario no puede superar " + MAX_UNIT_PRICE.toPlainString() + ".");
        }
    }

    private void requireText(String value, String label, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(label + " es obligatorio.");
        }
        if (value.length() > maxLength) {
            throw new ValidationException(label + " no puede superar " + maxLength + " caracteres.");
        }
    }

    private void checkReferencesExist(Product product) {
        if (categoryDao.findById(product.getCategoryId()).isEmpty()) {
            throw new ReferenceViolationException(
                    "La categoría con ID " + product.getCategoryId() + " no existe.", null);
        }
        if (supplierDao.findById(product.getSupplierId()).isEmpty()) {
            throw new ReferenceViolationException(
                    "El proveedor con ID " + product.getSupplierId() + " no existe.", null);
        }
    }

    /**
     * Rejects a SKU already used by another product. The unique key of the
     * database remains the final guarantee.
     */
    private void checkSkuIsAvailable(String sku, Integer ownProductId) {
        Optional<Product> existing = productDao.findBySku(sku);
        if (existing.isPresent() && (ownProductId == null || existing.get().getProductId() != ownProductId)) {
            throw new DuplicateEntryException("Ya existe un producto con el SKU \"" + sku + "\".");
        }
    }
}
