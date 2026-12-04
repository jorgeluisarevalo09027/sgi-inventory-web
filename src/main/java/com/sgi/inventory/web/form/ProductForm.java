package com.sgi.inventory.web.form;

import com.sgi.inventory.exception.ValidationException;
import com.sgi.inventory.model.Product;
import jakarta.servlet.http.HttpServletRequest;

import java.math.BigDecimal;

/**
 * Values of the product form exactly as the user typed them. Keeping them as text
 * lets the view show the form again, with what the user wrote, when a value is invalid.
 * {@link #toProduct()} converts the text to a {@link Product}; the business rules are
 * then checked by {@link com.sgi.inventory.service.ProductService}.
 */
public class ProductForm {

    private String productId = "";
    private String sku = "";
    private String name = "";
    private String description = "";
    private String categoryId = "";
    private String supplierId = "";
    private String unitPrice = "";
    private String currentStock = "0";
    private String minimumStock = "0";

    /**
     * Creates an empty form, used to register a new product.
     */
    public ProductForm() {
    }

    /**
     * Reads the form fields sent by POST.
     *
     * @param request the request with the form parameters
     * @return the form with the received values, trimmed
     */
    public static ProductForm fromRequest(HttpServletRequest request) {
        ProductForm form = new ProductForm();
        form.productId = read(request, "id");
        form.sku = read(request, "sku");
        form.name = read(request, "name");
        form.description = read(request, "description");
        form.categoryId = read(request, "categoryId");
        form.supplierId = read(request, "supplierId");
        form.unitPrice = read(request, "unitPrice");
        form.currentStock = read(request, "currentStock");
        form.minimumStock = read(request, "minimumStock");
        return form;
    }

    /**
     * Fills the form with the values of an existing product, to edit it.
     *
     * @param product the stored product
     * @return the form with the product values
     */
    public static ProductForm fromProduct(Product product) {
        ProductForm form = new ProductForm();
        form.productId = String.valueOf(product.getProductId());
        form.sku = product.getSku();
        form.name = product.getName();
        form.description = product.getDescription() == null ? "" : product.getDescription();
        form.categoryId = String.valueOf(product.getCategoryId());
        form.supplierId = String.valueOf(product.getSupplierId());
        form.unitPrice = product.getUnitPrice().toPlainString();
        form.currentStock = String.valueOf(product.getCurrentStock());
        form.minimumStock = String.valueOf(product.getMinimumStock());
        return form;
    }

    /**
     * Converts the text values to a product.
     *
     * @return the product; its identifier is set when the form edits an existing product
     * @throws ValidationException if a number is missing or badly written
     */
    public Product toProduct() {
        Product product = new Product(
                sku,
                name,
                description.isEmpty() ? null : description,
                parseReference(categoryId, "Seleccione una categoría."),
                parseReference(supplierId, "Seleccione un proveedor."),
                parsePrice(unitPrice),
                parseInteger(currentStock, "El stock actual"),
                parseInteger(minimumStock, "El stock mínimo"));
        if (!isNew()) {
            product.setProductId(parseInteger(productId, "El identificador del producto"));
        }
        return product;
    }

    /**
     * Tells whether the form creates a new product or edits an existing one.
     *
     * @return {@code true} when there is no product identifier
     */
    public boolean isNew() {
        return productId.isEmpty();
    }

    private static String read(HttpServletRequest request, String parameter) {
        String value = request.getParameter(parameter);
        return value == null ? "" : value.trim();
    }

    private static int parseReference(String value, String messageWhenMissing) {
        if (value.isEmpty()) {
            throw new ValidationException(messageWhenMissing);
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new ValidationException(messageWhenMissing);
        }
    }

    private static int parseInteger(String value, String label) {
        if (value.isEmpty()) {
            throw new ValidationException(label + " es obligatorio.");
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new ValidationException(label + " debe ser un número entero.");
        }
    }

    private static BigDecimal parsePrice(String value) {
        if (value.isEmpty()) {
            throw new ValidationException("El precio unitario es obligatorio.");
        }
        try {
            return new BigDecimal(value.replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new ValidationException("El precio unitario debe ser un número, por ejemplo 15000 o 15000.50.");
        }
    }

    /**
     * Returns the product identifier as text.
     *
     * @return the identifier, empty for a new product
     */
    public String getProductId() {
        return productId;
    }

    /**
     * Returns the SKU as typed.
     *
     * @return the SKU
     */
    public String getSku() {
        return sku;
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

    /**
     * Returns the selected category identifier as text.
     *
     * @return the category identifier
     */
    public String getCategoryId() {
        return categoryId;
    }

    /**
     * Returns the selected supplier identifier as text.
     *
     * @return the supplier identifier
     */
    public String getSupplierId() {
        return supplierId;
    }

    /**
     * Returns the unit price as typed.
     *
     * @return the unit price
     */
    public String getUnitPrice() {
        return unitPrice;
    }

    /**
     * Returns the current stock as typed.
     *
     * @return the current stock
     */
    public String getCurrentStock() {
        return currentStock;
    }

    /**
     * Returns the minimum stock as typed.
     *
     * @return the minimum stock
     */
    public String getMinimumStock() {
        return minimumStock;
    }
}
