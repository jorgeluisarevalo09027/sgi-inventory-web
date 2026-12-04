package com.sgi.inventory.web.form;

import com.sgi.inventory.exception.ValidationException;
import com.sgi.inventory.model.Supplier;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Values of the supplier form as the user typed them, so the view can show the
 * form again when a value is invalid. The business rules are checked by
 * {@link com.sgi.inventory.service.SupplierService}.
 */
public class SupplierForm {

    private String supplierId = "";
    private String companyName = "";
    private String taxId = "";
    private String phone = "";
    private String email = "";
    private String address = "";

    /**
     * Creates an empty form, used to register a new supplier.
     */
    public SupplierForm() {
    }

    /**
     * Reads the form fields sent by POST.
     *
     * @param request the request with the form parameters
     * @return the form with the received values, trimmed
     */
    public static SupplierForm fromRequest(HttpServletRequest request) {
        SupplierForm form = new SupplierForm();
        form.supplierId = read(request, "id");
        form.companyName = read(request, "companyName");
        form.taxId = read(request, "taxId");
        form.phone = read(request, "phone");
        form.email = read(request, "email");
        form.address = read(request, "address");
        return form;
    }

    /**
     * Fills the form with the values of an existing supplier, to edit it.
     *
     * @param supplier the stored supplier
     * @return the form with the supplier values
     */
    public static SupplierForm fromSupplier(Supplier supplier) {
        SupplierForm form = new SupplierForm();
        form.supplierId = String.valueOf(supplier.getSupplierId());
        form.companyName = supplier.getCompanyName();
        form.taxId = supplier.getTaxId();
        form.phone = nullToEmpty(supplier.getPhone());
        form.email = nullToEmpty(supplier.getEmail());
        form.address = nullToEmpty(supplier.getAddress());
        return form;
    }

    /**
     * Converts the text values to a supplier. Empty optional fields become {@code null}.
     *
     * @return the supplier; its identifier is set when the form edits an existing one
     * @throws ValidationException if the identifier is not a number
     */
    public Supplier toSupplier() {
        Supplier supplier = new Supplier(companyName, taxId, emptyToNull(phone), emptyToNull(email),
                emptyToNull(address));
        if (!isNew()) {
            try {
                supplier.setSupplierId(Integer.parseInt(supplierId));
            } catch (NumberFormatException e) {
                throw new ValidationException("El identificador del proveedor no es válido.");
            }
        }
        return supplier;
    }

    /**
     * Tells whether the form creates a new supplier or edits an existing one.
     *
     * @return {@code true} when there is no supplier identifier
     */
    public boolean isNew() {
        return supplierId.isEmpty();
    }

    private static String read(HttpServletRequest request, String parameter) {
        String value = request.getParameter(parameter);
        return value == null ? "" : value.trim();
    }

    private static String emptyToNull(String value) {
        return value.isEmpty() ? null : value;
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    /**
     * Returns the supplier identifier as text.
     *
     * @return the identifier, empty for a new supplier
     */
    public String getSupplierId() {
        return supplierId;
    }

    /**
     * Returns the company name as typed.
     *
     * @return the company name
     */
    public String getCompanyName() {
        return companyName;
    }

    /**
     * Returns the tax identification number (NIT) as typed.
     *
     * @return the tax id
     */
    public String getTaxId() {
        return taxId;
    }

    /**
     * Returns the phone as typed.
     *
     * @return the phone, possibly empty
     */
    public String getPhone() {
        return phone;
    }

    /**
     * Returns the e-mail as typed.
     *
     * @return the e-mail, possibly empty
     */
    public String getEmail() {
        return email;
    }

    /**
     * Returns the address as typed.
     *
     * @return the address, possibly empty
     */
    public String getAddress() {
        return address;
    }
}
