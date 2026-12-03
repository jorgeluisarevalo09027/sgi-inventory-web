package com.sgi.inventory.config;

import com.sgi.inventory.exception.DataAccessException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Creates JDBC connections to the MySQL database.
 *
 * <p>The settings are read from environment variables so that no credential is
 * stored in the source code or in the repository:</p>
 * <ul>
 *   <li>{@code SGI_DB_URL} (optional, defaults to the local MySQL server)</li>
 *   <li>{@code SGI_DB_USER} (optional, defaults to {@code root})</li>
 *   <li>{@code SGI_DB_PASSWORD} (required)</li>
 * </ul>
 */
public class DatabaseConnection {

    private static final String ENV_URL = "SGI_DB_URL";
    private static final String ENV_USER = "SGI_DB_USER";
    private static final String ENV_PASSWORD = "SGI_DB_PASSWORD";

    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/sgi_inventarios"
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DEFAULT_USER = "root";

    private final String url;
    private final String user;
    private final String password;

    /**
     * Reads the connection settings from the environment.
     *
     * @throws DataAccessException if the password variable is not defined
     */
    public DatabaseConnection() {
        this(System.getenv(ENV_URL), System.getenv(ENV_USER), System.getenv(ENV_PASSWORD));
    }

    /**
     * Creates a connection factory with explicit settings.
     *
     * @param url      JDBC url, or {@code null} to use the default
     * @param user     database user, or {@code null} to use the default
     * @param password database password, required
     * @throws DataAccessException if the password is missing
     */
    public DatabaseConnection(String url, String user, String password) {
        if (password == null || password.isEmpty()) {
            throw new DataAccessException("Falta la variable de entorno " + ENV_PASSWORD
                    + ". Defínela antes de ejecutar la aplicación (consulte el README).");
        }
        this.url = isBlank(url) ? DEFAULT_URL : url;
        this.user = isBlank(user) ? DEFAULT_USER : user;
        this.password = password;
    }

    /**
     * Opens a new connection. The caller must close it, preferably with
     * try-with-resources.
     *
     * @return an open connection
     * @throws DataAccessException if the database cannot be reached
     */
    public Connection getConnection() {
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new DataAccessException("No fue posible conectar con la base de datos. "
                    + "Verifique que MySQL esté en ejecución y que las credenciales sean correctas.", e);
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
