package com.sgi.inventory.model;

import java.math.BigDecimal;

/**
 * A product of the inventory. Maps to the table {@code producto}.
 *
 * <p>The fields {@code categoryName} and {@code supplierName} are read-only
 * conveniences filled by queries that join the related tables. They are not
 * stored.</p>
 */
public class Product {

    private int productId;
    private String sku;
    private String name;
    private String description;
    private int categoryId;
    private int supplierId;
    private BigDecimal unitPrice;
    private int currentStock;
    private int minimumStock;
    private String categoryName;
    private String supplierName;

    /**
     * Creates an empty product.
     */
    public Product() {
    }

    /**
     * Creates a product that has not been stored yet.
     *
     * @param sku          unique stock keeping unit code (required)
     * @param name         product name (required)
     * @param description  optional description, may be {@code null}
     * @param categoryId   identifier of an existing category
     * @param supplierId   identifier of an existing supplier
     * @param unitPrice    price per unit, not negative
     * @param currentStock units available, not negative
     * @param minimumStock stock level that triggers a restock alert, not negative
     */
    public Product(String sku, String name, String description, int categoryId, int supplierId,
                   BigDecimal unitPrice, int currentStock, int minimumStock) {
        this.sku = sku;
        this.name = name;
        this.description = description;
        this.categoryId = categoryId;
        this.supplierId = supplierId;
        this.unitPrice = unitPrice;
        this.currentStock = currentStock;
        this.minimumStock = minimumStock;
    }

    /**
     * Returns the identifier of the product.
     *
     * @return the identifier of the product
     */
    public int getProductId() {
        return productId;
    }

    /**
     * Sets the identifier of the product.
     *
     * @param productId the new value
     */
    public void setProductId(int productId) {
        this.productId = productId;
    }

    /**
     * Returns the unique SKU code.
     *
     * @return the unique SKU code
     */
    public String getSku() {
        return sku;
    }

    /**
     * Sets the unique SKU code.
     *
     * @param sku the new value
     */
    public void setSku(String sku) {
        this.sku = sku;
    }

    /**
     * Returns the name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name.
     *
     * @param name the new value
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the optional description, may be {@code null}.
     *
     * @return the optional description, may be {@code null}
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the optional description, may be {@code null}.
     *
     * @param description the new value
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Returns the identifier of the category.
     *
     * @return the identifier of the category
     */
    public int getCategoryId() {
        return categoryId;
    }

    /**
     * Sets the identifier of the category.
     *
     * @param categoryId the new value
     */
    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    /**
     * Returns the identifier of the supplier.
     *
     * @return the identifier of the supplier
     */
    public int getSupplierId() {
        return supplierId;
    }

    /**
     * Sets the identifier of the supplier.
     *
     * @param supplierId the new value
     */
    public void setSupplierId(int supplierId) {
        this.supplierId = supplierId;
    }

    /**
     * Returns the price per unit.
     *
     * @return the price per unit
     */
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    /**
     * Sets the price per unit.
     *
     * @param unitPrice the new value
     */
    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    /**
     * Returns the units currently in stock.
     *
     * @return the units currently in stock
     */
    public int getCurrentStock() {
        return currentStock;
    }

    /**
     * Sets the units currently in stock.
     *
     * @param currentStock the new value
     */
    public void setCurrentStock(int currentStock) {
        this.currentStock = currentStock;
    }

    /**
     * Returns the minimum stock level.
     *
     * @return the minimum stock level
     */
    public int getMinimumStock() {
        return minimumStock;
    }

    /**
     * Sets the minimum stock level.
     *
     * @param minimumStock the new value
     */
    public void setMinimumStock(int minimumStock) {
        this.minimumStock = minimumStock;
    }

    /**
     * Returns the category name when the product was loaded with a join.
     *
     * @return the category name, or {@code null} if it was not loaded
     */
    public String getCategoryName() {
        return categoryName;
    }

    /**
     * Sets the category name loaded by a join.
     *
     * @param categoryName the new value
     */
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    /**
     * Returns the supplier name when the product was loaded with a join.
     *
     * @return the supplier name, or {@code null} if it was not loaded
     */
    public String getSupplierName() {
        return supplierName;
    }

    /**
     * Sets the supplier name loaded by a join.
     *
     * @param supplierName the new value
     */
    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    @Override
    public String toString() {
        return "Product{productId=" + productId + ", sku='" + sku + "', name='" + name + "', categoryId="
                + categoryId + ", supplierId=" + supplierId + ", unitPrice=" + unitPrice
                + ", currentStock=" + currentStock + ", minimumStock=" + minimumStock + "}";
    }
}
