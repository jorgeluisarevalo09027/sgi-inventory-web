package com.sgi.inventory.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Common behavior of the servlets of the application:
 * <ul>
 *   <li>logs the servlet life cycle ({@code init} and {@code destroy});</li>
 *   <li>shows the startup configuration error, if any;</li>
 *   <li>makes sure the session has a CSRF token and validates it on every POST;</li>
 *   <li>offers helpers to render views, redirect with a message and read parameters.</li>
 * </ul>
 * Subclasses implement {@link #doGet} and {@link #handlePost}.
 */
public abstract class BaseServlet extends HttpServlet {

    /** Request attribute with an error message for the current view. */
    protected static final String ERROR_MESSAGE = "errorMessage";

    private static final long serialVersionUID = 1L;
    private static final String VIEW_PREFIX = "/WEB-INF/views/";
    private static final String VIEW_SUFFIX = ".jsp";
    private static final String ERROR_VIEW = "error";

    /**
     * Creates the servlet. Called by the subclasses.
     */
    protected BaseServlet() {
        super();
    }

    /**
     * Logs that the container created this servlet. Called once.
     *
     * @throws ServletException never in this implementation
     */
    @Override
    public void init() throws ServletException {
        log(getServletName() + ": init");
    }

    /**
     * Logs that the container is removing this servlet. Called once.
     */
    @Override
    public void destroy() {
        log(getServletName() + ": destroy");
    }

    /**
     * Shows the configuration error, if the application could not start
     * correctly; otherwise prepares the CSRF token and dispatches the request.
     *
     * @param request  the request
     * @param response the response
     * @throws ServletException if the dispatch fails
     * @throws IOException      if the response cannot be written
     */
    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Object startupError = getServletContext().getAttribute(AppContextListener.STARTUP_ERROR);
        if (startupError != null) {
            request.setAttribute(ERROR_MESSAGE, startupError);
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            render(request, response, ERROR_VIEW);
            return;
        }
        CsrfToken.getOrCreate(request.getSession());
        super.service(request, response);
    }

    /**
     * Rejects the POST with 403 if the CSRF token is missing or wrong, and
     * otherwise delegates to {@link #handlePost}.
     *
     * @param request  the request
     * @param response the response
     * @throws ServletException if the dispatch fails
     * @throws IOException      if the response cannot be written
     */
    @Override
    protected final void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!CsrfToken.isValid(request)) {
            log(getServletName() + ": POST rejected, invalid CSRF token");
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        handlePost(request, response);
    }

    /**
     * Processes a POST request whose CSRF token was already validated.
     *
     * @param request  the request
     * @param response the response
     * @throws ServletException if the dispatch fails
     * @throws IOException      if the response cannot be written
     */
    protected abstract void handlePost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException;

    /**
     * Forwards the request to a JSP inside {@code /WEB-INF/views}.
     *
     * @param request  the request
     * @param response the response
     * @param view     view name without extension, for example {@code "products/list"}
     * @throws ServletException if the JSP fails
     * @throws IOException      if the response cannot be written
     */
    protected void render(HttpServletRequest request, HttpServletResponse response, String view)
            throws ServletException, IOException {
        request.getRequestDispatcher(VIEW_PREFIX + view + VIEW_SUFFIX).forward(request, response);
    }

    /**
     * Stores a one-time message in the session and redirects the browser
     * (Post/Redirect/Get).
     *
     * @param request  the request
     * @param response the response
     * @param path     path inside the application, for example {@code "/products"}
     * @param message  message to show after the redirect
     * @throws IOException if the redirect cannot be sent
     */
    protected void redirect(HttpServletRequest request, HttpServletResponse response, String path,
                            FlashMessage message) throws IOException {
        request.getSession().setAttribute(FlashMessage.SESSION_ATTRIBUTE, message);
        response.sendRedirect(request.getContextPath() + path);
    }

    /**
     * Reads a positive integer parameter.
     *
     * @param request the request
     * @param name    parameter name
     * @return the value, or {@code null} if it is missing, not a number or not positive
     */
    protected Integer readId(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            int id = Integer.parseInt(value.trim());
            return id > 0 ? id : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Reads a text parameter, trimmed.
     *
     * @param request the request
     * @param name    parameter name
     * @return the trimmed value, or an empty string if it is missing
     */
    protected String readText(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null ? "" : value.trim();
    }

    /**
     * Returns a shared service created by {@link AppContextListener}.
     *
     * @param attribute context attribute name
     * @param type      service class
     * @param <T>       service type
     * @return the service
     */
    protected <T> T getService(String attribute, Class<T> type) {
        return type.cast(getServletContext().getAttribute(attribute));
    }
}
