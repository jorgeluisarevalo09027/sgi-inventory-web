package com.sgi.inventory.web;

import com.sgi.inventory.exception.DataAccessException;
import com.sgi.inventory.exception.NotFoundException;
import com.sgi.inventory.exception.ValidationException;
import com.sgi.inventory.model.Supplier;
import com.sgi.inventory.service.SupplierService;
import com.sgi.inventory.web.form.SupplierForm;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * Controller of the supplier module.
 *
 * <p>GET: {@code /suppliers} lists, {@code ?action=new} shows the empty form and
 * {@code ?action=edit&id=N} shows the form with the current values.</p>
 * <p>POST: {@code action=create}, {@code action=update} or {@code action=delete}.</p>
 */
@WebServlet(name = "SupplierServlet", urlPatterns = "/suppliers")
public class SupplierServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    private static final String PATH = "/suppliers";
    private static final String PARAM_ACTION = "action";
    private static final String PARAM_ID = "id";
    private static final String ACTION_NEW = "new";
    private static final String ACTION_EDIT = "edit";
    private static final String ACTION_CREATE = "create";
    private static final String ACTION_UPDATE = "update";
    private static final String ACTION_DELETE = "delete";
    private static final String LIST_VIEW = "suppliers/list";
    private static final String FORM_VIEW = "suppliers/form";
    private static final String NOT_FOUND = "No se encontró el proveedor solicitado.";

    private transient SupplierService supplierService;

    /**
     * Creates the servlet. Tomcat instantiates it once.
     */
    public SupplierServlet() {
        super();
    }

    /**
     * Gets the shared service once, when the container creates the servlet.
     *
     * @throws ServletException never in this implementation
     */
    @Override
    public void init() throws ServletException {
        super.init();
        supplierService = getService(AppContextListener.SUPPLIER_SERVICE, SupplierService.class);
    }

    /**
     * Handles the GET requests: list and forms.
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
            case ACTION_NEW -> showForm(request, response, new SupplierForm());
            case ACTION_EDIT -> showEditForm(request, response);
            default -> showList(request, response);
        }
    }

    /**
     * Handles the POST requests sent by the supplier forms.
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
        List<Supplier> suppliers = List.of();
        try {
            suppliers = supplierService.findAll();
        } catch (DataAccessException e) {
            log("Supplier query failed", e);
            request.setAttribute(ERROR_MESSAGE, e.getMessage());
        }
        request.setAttribute("suppliers", suppliers);
        render(request, response, LIST_VIEW);
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer supplierId = readId(request, PARAM_ID);
        try {
            if (supplierId == null) {
                throw new NotFoundException(NOT_FOUND);
            }
            showForm(request, response, SupplierForm.fromSupplier(supplierService.findById(supplierId)));
        } catch (NotFoundException e) {
            redirect(request, response, PATH, FlashMessage.error(e.getMessage()));
        }
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response, SupplierForm form)
            throws ServletException, IOException {
        request.setAttribute("form", form);
        render(request, response, FORM_VIEW);
    }

    private void create(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        SupplierForm form = SupplierForm.fromRequest(request);
        try {
            int supplierId = supplierService.create(form.toSupplier());
            redirect(request, response, PATH, FlashMessage.success("Proveedor registrado con ID " + supplierId + "."));
        } catch (ValidationException | DataAccessException e) {
            showFormWithError(request, response, form, e);
        }
    }

    private void update(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        SupplierForm form = SupplierForm.fromRequest(request);
        if (form.isNew()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        try {
            supplierService.update(form.toSupplier());
            redirect(request, response, PATH, FlashMessage.success("Proveedor actualizado."));
        } catch (NotFoundException e) {
            redirect(request, response, PATH, FlashMessage.error(e.getMessage()));
        } catch (ValidationException | DataAccessException e) {
            showFormWithError(request, response, form, e);
        }
    }

    private void delete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Integer supplierId = readId(request, PARAM_ID);
        if (supplierId == null) {
            redirect(request, response, PATH, FlashMessage.error(NOT_FOUND));
            return;
        }
        try {
            supplierService.delete(supplierId);
            redirect(request, response, PATH, FlashMessage.success("Proveedor eliminado."));
        } catch (NotFoundException | DataAccessException e) {
            if (e.getClass() == DataAccessException.class) {
                log("Supplier delete failed", e);
            }
            redirect(request, response, PATH, FlashMessage.error(e.getMessage()));
        }
    }

    private void showFormWithError(HttpServletRequest request, HttpServletResponse response, SupplierForm form,
                                   RuntimeException error) throws ServletException, IOException {
        if (error.getClass() == DataAccessException.class) {
            log("Supplier save failed", error);
        }
        request.setAttribute(ERROR_MESSAGE, error.getMessage());
        showForm(request, response, form);
    }
}
