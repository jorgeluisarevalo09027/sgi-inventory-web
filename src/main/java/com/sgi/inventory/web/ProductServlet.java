package com.sgi.inventory.web;

import com.sgi.inventory.exception.DataAccessException;
import com.sgi.inventory.exception.NotFoundException;
import com.sgi.inventory.model.Product;
import com.sgi.inventory.service.CategoryService;
import com.sgi.inventory.service.ProductService;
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
 *   <li>{@code /products?view=low-stock} lists the products with low stock.</li>
 * </ul>
 */
@WebServlet(name = "ProductServlet", urlPatterns = "/products")
public class ProductServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    private static final String PARAM_QUERY = "q";
    private static final String PARAM_CATEGORY_ID = "categoryId";
    private static final String PARAM_VIEW = "view";
    private static final String VIEW_LOW_STOCK = "low-stock";
    private static final String LIST_VIEW = "products/list";

    private transient ProductService productService;
    private transient CategoryService categoryService;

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
    }

    /**
     * Handles the GET requests: list, search, filter and low stock.
     *
     * @param request  the request
     * @param response the response
     * @throws ServletException if the view fails
     * @throws IOException      if the response cannot be written
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        showList(request, response);
    }

    /**
     * Handles the POST requests (implemented in the next tasks).
     *
     * @param request  the request
     * @param response the response
     * @throws IOException if the response cannot be written
     */
    @Override
    protected void handlePost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.sendError(HttpServletResponse.SC_BAD_REQUEST);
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
}
