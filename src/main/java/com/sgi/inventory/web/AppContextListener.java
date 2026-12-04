package com.sgi.inventory.web;

import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;
import com.sgi.inventory.config.DatabaseConnection;
import com.sgi.inventory.dao.CategoryDao;
import com.sgi.inventory.dao.SupplierDao;
import com.sgi.inventory.dao.jdbc.JdbcCategoryDao;
import com.sgi.inventory.dao.jdbc.JdbcProductDao;
import com.sgi.inventory.dao.jdbc.JdbcSupplierDao;
import com.sgi.inventory.exception.DataAccessException;
import com.sgi.inventory.service.CategoryService;
import com.sgi.inventory.service.ProductService;
import com.sgi.inventory.service.SupplierService;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Enumeration;

/**
 * Builds the services once when the application starts and shares them through
 * the {@link ServletContext}. When the application stops it releases the JDBC
 * driver, so redeploying the application does not leak memory.
 */
@WebListener
public class AppContextListener implements ServletContextListener {

    /** Context attribute with the {@link ProductService}. */
    public static final String PRODUCT_SERVICE = "productService";
    /** Context attribute with the {@link CategoryService}. */
    public static final String CATEGORY_SERVICE = "categoryService";
    /** Context attribute with the {@link SupplierService}. */
    public static final String SUPPLIER_SERVICE = "supplierService";
    /** Context attribute with the message of a configuration error found at startup. */
    public static final String STARTUP_ERROR = "startupError";

    private static final String MYSQL_DRIVER_CLASS = "com.mysql.cj.jdbc.Driver";

    /**
     * Creates the listener. Tomcat instantiates it when the application starts.
     */
    public AppContextListener() {
    }

    /**
     * Creates the connection factory, the DAOs and the services.
     *
     * @param event event with the servlet context
     */
    @Override
    public void contextInitialized(ServletContextEvent event) {
        ServletContext context = event.getServletContext();
        try {
            registerDriver();
            DatabaseConnection databaseConnection = new DatabaseConnection();
            CategoryDao categoryDao = new JdbcCategoryDao(databaseConnection);
            SupplierDao supplierDao = new JdbcSupplierDao(databaseConnection);
            context.setAttribute(CATEGORY_SERVICE, new CategoryService(categoryDao));
            context.setAttribute(SUPPLIER_SERVICE, new SupplierService(supplierDao));
            context.setAttribute(PRODUCT_SERVICE,
                    new ProductService(new JdbcProductDao(databaseConnection), categoryDao, supplierDao));
            context.log("SGI Inventory Web: services ready");
        } catch (DataAccessException e) {
            context.setAttribute(STARTUP_ERROR, e.getMessage());
            context.log("SGI Inventory Web: configuration error. " + e.getMessage());
        }
    }

    /**
     * Deregisters the JDBC driver loaded by this application and stops the
     * cleanup thread of the MySQL connector.
     *
     * @param event event with the servlet context
     */
    @Override
    public void contextDestroyed(ServletContextEvent event) {
        ServletContext context = event.getServletContext();
        ClassLoader applicationClassLoader = Thread.currentThread().getContextClassLoader();
        Enumeration<Driver> drivers = DriverManager.getDrivers();
        while (drivers.hasMoreElements()) {
            Driver driver = drivers.nextElement();
            if (driver.getClass().getClassLoader() == applicationClassLoader) {
                try {
                    DriverManager.deregisterDriver(driver);
                } catch (SQLException e) {
                    context.log("Could not deregister the JDBC driver", e);
                }
            }
        }
        AbandonedConnectionCleanupThread.checkedShutdown();
        context.log("SGI Inventory Web: stopped");
    }

    /**
     * Loads the MySQL driver explicitly. Tomcat initializes {@link DriverManager}
     * before the application starts, so drivers inside WEB-INF/lib are not
     * registered automatically.
     */
    private void registerDriver() {
        try {
            Class.forName(MYSQL_DRIVER_CLASS);
        } catch (ClassNotFoundException e) {
            throw new DataAccessException("No se encontró el driver de MySQL en la aplicación.", e);
        }
    }
}
