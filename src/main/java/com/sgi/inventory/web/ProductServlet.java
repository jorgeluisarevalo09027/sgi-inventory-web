package com.sgi.inventory.web;

import com.sgi.inventory.exception.DataAccessException;
import com.sgi.inventory.exception.NotFoundException;
import com.sgi.inventory.exception.ValidationException;
import com.sgi.inventory.model.Product;
import com.sgi.inventory.service.CategoryService;
import com.sgi.inventory.service.ProductService;
import com.sgi.inventory.service.SupplierService;
import com.sgi.inventory.web.form.ProductForm;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * Controller of the product module.
 *
 * <p>GET (never changes data):</p>
 * <ul>
 *   <li>{@code /products} lists every product;</li>
 *   <li>{@code /products?q=SKU} searches by SKU;</li>
 *   <li>{@code /products?categoryId=N} filters by category;</li>
 *   <li>{@code /products?view=low-stock} lists the products with low stock;</li>
 *   <li>{@code /products?action=new} shows the empty form;</li>
 *   <li>{@code /products?action=edit&id=N} shows the form with the current values.</li>
 * </ul>
 * <p>POST (form parameters plus the CSRF token):</p>
 * <ul>
 *   <li>{@code action=create} registers a product;</li>
 *   <li>{@code action=update} updates a product;</li>
 *   <li>{@code action=delete} deletes a product.</li>
 * </ul>
 */
@WebServlet(name = "ProductServlet", urlPatterns = "/products")
public class ProductServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    private static final String PATH = "/products";
    private static final String PARAM_ACTION = "action";
    private static final String PARAM_ID = "id";
    private static final String PARAM_QUERY = "q";
    private static final String PARAM_CATEGORY_ID = "categoryId";
    private static final String PARAM_VIEW = "view";
    private static final String ACTION_NEW = "new";
    private static final String ACTION_EDIT = "edit";
    private static final String ACTION_CREATE = "create";
    private static final String ACTION_UPDATE = "update";
    private static final String ACTION_DELETE = "delete";
    private static final String VIEW_LOW_STOCK = "low-stock";
    private static final String LIST_VIEW = "products/list";
    private static final String FORM_VIEW = "products/form";

    private transient ProductService productService;
    private transient CategoryService categoryService;
    private transient SupplierService supplierService;

    /**
     * Creates the servlet. Tomcat instantiates it once.
     */
    public ProductServlet() {
        super();
    }

    /**
     * Gets the shared services once, when the container creates the servlet.
     *
     * @throws ServletException never in this implementation
     */
    @Override
    public void init() throws ServletException {
        super.init();
        productService = getService(AppContextListener.PRODUCT_SERVICE, ProductService.class);
        categoryService = getService(AppContextListener.CATEGORY_SERVICE, CategoryService.class);
        supplierService = getService(AppContextListener.SUPPLIER_SERVICE, SupplierService.class);
    }

    /**
     * Handles the GET requests: list, search, filters and the forms.
     *
     * @param request  the request
     * @param response the response
     * @throws ServletException if the view fails
     * @throws IOException      if the response cannot be written
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        switch (readText(request, PARAM_ACTION)) {
            case ACTION_NEW -> showForm(request, response, new ProductForm());
            case ACTION_EDIT -> showEditForm(request, response);
            default -> showList(request, response);
        }
    }

    /**
     * Handles the POST requests sent by the product forms.
     *
     * @param request  the request
     * @param response the response
     * @throws ServletException if the view fails
     * @throws IOException      if the response cannot be written
     */
    @Override
    protected void handlePost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        switch (readText(request, PARAM_ACTION)) {
            case ACTION_CREATE -> create(request, response);
            case ACTION_UPDATE -> update(request, response);
            case ACTION_DELETE -> delete(request, response);
            default -> response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String query = readText(request, PARAM_QUERY);
        Integer categoryId = readId(request, PARAM_CATEGORY_ID);
        boolean isLowStockView = VIEW_LOW_STOCK.equals(readText(request, PARAM_VIEW));

        List<Product> products = List.of();
        try {
            if (isLowStockView) {
                products = productService.findLowStock();
            } else if (!query.isEmpty()) {
                products = List.of(productService.findBySku(query));
            } else if (categoryId != null) {
                products = productService.findByCategory(categoryId);
            } else {
                products = productService.findAll();
            }
        } catch (NotFoundException e) {
            request.setAttribute(ERROR_MESSAGE, e.getMessage());
        } catch (DataAccessException e) {
            log("Product query failed", e);
            request.setAttribute(ERROR_MESSAGE, e.getMessage());
        }

        request.setAttribute("products", products);
        request.setAttribute("categories", categoryService.findAll());
        request.setAttribute("query", query);
        request.setAttribute("selectedCategoryId", categoryId);
        request.setAttribute("lowStockView", isLowStockView);
        render(request, response, LIST_VIEW);
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer productId = readId(request, PARAM_ID);
        try {
            if (productId == null) {
                throw new NotFoundException("No se encontró el producto solicitado.");
            }
            showForm(request, response, ProductForm.fromProduct(productService.findById(productId)));
        } catch (NotFoundException e) {
            redirect(request, response, PATH, FlashMessage.error(e.getMessage()));
        }
    }

    /**
     * Shows the product form with the category and supplier lists for the selects.
     */
    private void showForm(HttpServletRequest request, HttpServletResponse response, ProductForm form)
            throws ServletException, IOException {
        request.setAttribute("form", form);
        request.setAttribute("categories", categoryService.findAll());
        request.setAttribute("suppliers", supplierService.findAll());
        render(request, response, FORM_VIEW);
    }

    private void create(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ProductForm form = ProductForm.fromRequest(request);
        try {
            int productId = productService.create(form.toProduct());
            redirect(request, response, PATH, FlashMessage.success("Producto registrado con ID " + productId + "."));
        } catch (ValidationException | DataAccessException e) {
            showFormWithError(request, response, form, e);
        }
    }

    private void update(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ProductForm form = ProductForm.fromRequest(request);
        if (form.isNew()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        try {
            productService.update(form.toProduct());
            redirect(request, response, PATH, FlashMessage.success("Producto actualizado."));
        } catch (NotFoundException e) {
            redirect(request, response, PATH, FlashMessage.error(e.getMessage()));
        } catch (ValidationException | DataAccessException e) {
            showFormWithError(request, response, form, e);
        }
    }

    private void delete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Integer productId = readId(request, PARAM_ID);
        if (productId == null) {
            redirect(request, response, PATH, FlashMessage.error("No se encontró el producto solicitado."));
            return;
        }
        try {
            productService.delete(productId);
            redirect(request, response, PATH, FlashMessage.success("Producto eliminado."));
        } catch (NotFoundException | DataAccessException e) {
            if (e.getClass() == DataAccessException.class) {
                log("Product delete failed", e);
            }
            redirect(request, response, PATH, FlashMessage.error(e.getMessage()));
        }
    }

    /**
     * Shows the form again with what the user typed and the reason of the error.
     */
    private void showFormWithError(HttpServletRequest request, HttpServletResponse response, ProductForm form,
                                   RuntimeException error) throws ServletException, IOException {
        if (error.getClass() == DataAccessException.class) {
            log("Product save failed", error);
        }
        request.setAttribute(ERROR_MESSAGE, error.getMessage());
        showForm(request, response, form);
    }
}
